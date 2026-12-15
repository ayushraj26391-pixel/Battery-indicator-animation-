package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.ChargingAudioPlayer
import com.example.data.BatteryMonitor
import com.example.data.BatteryTelemetry
import com.example.data.PreferencesRepository
import com.example.data.StatusBarBatteryStyle
import com.example.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Locale

class BatteryIndicatorService : Service() {

    companion object {
        const val CHANNEL_INDICATOR = "battery_indicator_channel"
        const val CHANNEL_ALARM = "battery_alarm_channel"
        const val NOTIF_ID_INDICATOR = 1001
        const val NOTIF_ID_ALARM = 1002
        const val ACTION_STOP_ALARM = "com.example.action.STOP_ALARM"

        fun syncServiceState(context: Context, prefs: UserPreferences) {
            val shouldRun = prefs.liveStatusBarNotification
            val intent = Intent(context, BatteryIndicatorService::class.java)
            if (shouldRun) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                context.stopService(intent)
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var batteryMonitor: BatteryMonitor
    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var audioPlayer: ChargingAudioPlayer
    private var lastFullAlarmFired = false
    private var lastLowAlarmFired = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        batteryMonitor = BatteryMonitor(applicationContext)
        preferencesRepository = PreferencesRepository(applicationContext)
        audioPlayer = ChargingAudioPlayer(applicationContext)
        batteryMonitor.start()

        val initialNotif = buildIndicatorNotification(
            batteryMonitor.telemetry.value,
            UserPreferences()
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_ID_INDICATOR,
                initialNotif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID_INDICATOR, initialNotif)
        }

        serviceScope.launch {
            combine(batteryMonitor.telemetry, preferencesRepository.preferencesFlow) { telemetry, prefs ->
                telemetry to prefs
            }.collect { (telemetry, prefs) ->
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIF_ID_INDICATOR, buildIndicatorNotification(telemetry, prefs))
                evaluateAlarms(telemetry, prefs)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            audioPlayer.stopAlarm()
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIF_ID_ALARM)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        audioPlayer.stopAlarm()
        batteryMonitor.stop()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun evaluateAlarms(telemetry: BatteryTelemetry, prefs: UserPreferences) {
        if (prefs.fullAlarmEnabled && telemetry.isCharging && telemetry.level >= prefs.fullAlarmThreshold) {
            if (!lastFullAlarmFired) {
                lastFullAlarmFired = true
                triggerAlarmNotification(
                    title = "Battery Reached ${telemetry.level}%",
                    body = "Target charge (${prefs.fullAlarmThreshold}%) complete. Unplug to protect battery health."
                )
                audioPlayer.startAlarmLoop(prefs.alarmVibrate)
            }
        } else if (telemetry.level < prefs.fullAlarmThreshold - 2 || !telemetry.isCharging) {
            lastFullAlarmFired = false
        }

        if (prefs.lowAlarmEnabled && !telemetry.isCharging && telemetry.level <= prefs.lowAlarmThreshold) {
            if (!lastLowAlarmFired) {
                lastLowAlarmFired = true
                triggerAlarmNotification(
                    title = "Low Battery (${telemetry.level}%)",
                    body = "Battery dropped to your ${prefs.lowAlarmThreshold}% alert threshold."
                )
                audioPlayer.startAlarmLoop(prefs.alarmVibrate)
            }
        } else if (telemetry.level > prefs.lowAlarmThreshold + 3 || telemetry.isCharging) {
            lastLowAlarmFired = false
        }
    }

    private fun triggerAlarmNotification(title: String, body: String) {
        val stopIntent = Intent(this, BatteryIndicatorService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPending = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openAppIntent = PendingIntent.getActivity(
            this,
            3,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ALARM)
            .setSmallIcon(IconCompat.createWithBitmap(renderBatteryStatusBitmap(100, true, StatusBarBatteryStyle.IOS_PILL_PERCENT)))
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.action_stop_alarm), stopPending)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID_ALARM, notification)
    }

    private fun buildIndicatorNotification(
        telemetry: BatteryTelemetry,
        prefs: UserPreferences
    ): Notification {
        val openPending = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconBitmap = renderBatteryStatusBitmap(
            level = telemetry.level,
            isCharging = telemetry.isCharging,
            batteryStyle = prefs.statusBarBatteryStyle
        )

        val wattsText = String.format(Locale.US, "%.1fW", telemetry.estimatedWatts)
        val tempText = String.format(Locale.US, "%.1f°C", telemetry.temperatureC)
        val subtitle = "${telemetry.statusLabel} • $wattsText • $tempText • ${telemetry.healthLabel}"

        return NotificationCompat.Builder(this, CHANNEL_INDICATOR)
            .setSmallIcon(IconCompat.createWithBitmap(iconBitmap))
            .setContentTitle("${telemetry.level}% Battery (${prefs.statusBarBatteryStyle.title})")
            .setContentText(subtitle)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(openPending)
            .build()
    }

    private fun renderBatteryStatusBitmap(
        level: Int,
        isCharging: Boolean,
        batteryStyle: StatusBarBatteryStyle
    ): Bitmap {
        val size = 64
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = if (level == 100) 24f else 28f
        }

        when (batteryStyle) {
            StatusBarBatteryStyle.NEON_RING -> {
                val rect = RectF(8f, 8f, 56f, 56f)
                strokePaint.alpha = 90
                canvas.drawArc(rect, 0f, 360f, false, strokePaint)
                strokePaint.alpha = 255
                canvas.drawArc(rect, -90f, 360f * (level / 100f), false, strokePaint)
                val yOffset = (canvas.height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
                canvas.drawText("$level", canvas.width / 2f, yOffset, textPaint)
            }
            StatusBarBatteryStyle.IOS_VERTICAL_CAPSULE -> {
                val body = RectF(18f, 10f, 46f, 58f)
                canvas.drawRoundRect(body, 7f, 7f, strokePaint)
                canvas.drawRect(26f, 4f, 38f, 10f, fillPaint)
                val fillTop = 54f - (40f * (level.coerceIn(10, 100) / 100f))
                canvas.drawRoundRect(RectF(22f, fillTop, 42f, 54f), 4f, 4f, fillPaint)
            }
            else -> {
                val body = RectF(6f, 18f, 54f, 46f)
                canvas.drawRoundRect(body, 8f, 8f, strokePaint)
                canvas.drawRoundRect(RectF(55f, 26f, 60f, 38f), 2f, 2f, fillPaint)
                textPaint.textSize = if (level == 100) 18f else 22f
                val yOffset = (canvas.height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
                val label = if (isCharging) "$level+" else "$level"
                canvas.drawText(label, 30f, yOffset, textPaint)
            }
        }
        return bitmap
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val indicatorChannel = NotificationChannel(
                CHANNEL_INDICATOR,
                getString(R.string.notification_channel_indicator),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
                description = "Displays live iOS-style battery percentage in your status bar"
            }
            val alarmChannel = NotificationChannel(
                CHANNEL_ALARM,
                getString(R.string.notification_channel_alarm),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when battery hits your configured full or low charge level"
            }
            nm.createNotificationChannel(indicatorChannel)
            nm.createNotificationChannel(alarmChannel)
        }
    }
}
