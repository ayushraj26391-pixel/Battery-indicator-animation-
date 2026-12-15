package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.roundToInt

class BatteryMonitor(private val context: Context) {

    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    private val _telemetry = MutableStateFlow(readInitialTelemetry())
    val telemetry: StateFlow<BatteryTelemetry> = _telemetry.asStateFlow()

    private val _history = MutableStateFlow<List<TelemetrySample>>(emptyList())
    val history: StateFlow<List<TelemetrySample>> = _history.asStateFlow()

    private val _powerConnectedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val powerConnectedEvents: SharedFlow<Unit> = _powerConnectedEvents.asSharedFlow()

    private var isRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_BATTERY_CHANGED -> {
                    val updated = parseIntent(intent)
                    _telemetry.value = updated
                    recordSample(updated)
                }
                Intent.ACTION_POWER_CONNECTED -> {
                    refresh()
                    _powerConnectedEvents.tryEmit(Unit)
                }
                Intent.ACTION_POWER_DISCONNECTED,
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    refresh()
                }
            }
        }
    }

    fun start() {
        if (isRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        val stickyIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, filter)
        }
        isRegistered = true
        stickyIntent?.let {
            val snapshot = parseIntent(it)
            _telemetry.value = snapshot
            recordSample(snapshot)
        }
    }

    fun stop() {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
    }

    fun refresh() {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (sticky != null) {
            val updated = parseIntent(sticky)
            _telemetry.value = updated
            recordSample(updated)
        }
    }

    private fun readInitialTelemetry(): BatteryTelemetry {
        val sticky = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        return if (sticky != null) parseIntent(sticky) else BatteryTelemetry()
    }

    private fun parseIntent(intent: Intent): BatteryTelemetry {
        val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val level = if (rawLevel >= 0) ((rawLevel * 100f) / scale).roundToInt().coerceIn(0, 100) else 80

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL

        val statusLabel = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Fully Charged"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "On Battery"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Standby"
            else -> "Monitoring"
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val chargeSource = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Pad"
            else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                plugged == BatteryManager.BATTERY_PLUGGED_DOCK
            ) {
                "Dock Charger"
            } else {
                "Unplugged"
            }
        }

        val healthInt = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
        val (healthLabel, healthScore) = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good" to 96
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat" to 62
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded" to 25
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage" to 58
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold" to 78
            else -> "Fair" to 82
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310)
        val temperatureC = (tempTenths / 10f).coerceIn(-10f, 80f)

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4100).let {
            if (it in 1..20) it * 1000 else it
        }

        val rawCurrentNow = runCatching {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        }.getOrDefault(0)
        val rawCurrentAvg = runCatching {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE)
        }.getOrDefault(0)

        val currentNowMa = normalizeCurrentToMa(rawCurrentNow)
        val currentAvgMa = normalizeCurrentToMa(rawCurrentAvg)

        val effectiveMa = when {
            currentNowMa > 0 -> currentNowMa
            isCharging && plugged == BatteryManager.BATTERY_PLUGGED_AC -> 2400
            isCharging && plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS -> 1500
            isCharging && plugged == BatteryManager.BATTERY_PLUGGED_USB -> 850
            else -> currentAvgMa
        }
        val watts = ((voltageMv / 1000f) * (effectiveMa / 1000f))

        val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() } ?: "Li-ion"
        val rawCounter = runCatching {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        }.getOrDefault(0)
        val chargeCounterMah = if (rawCounter > 10_000) rawCounter / 1000 else rawCounter.coerceAtLeast(0)

        return BatteryTelemetry(
            level = level,
            isCharging = isCharging,
            isFull = isFull,
            chargeSource = chargeSource,
            statusLabel = statusLabel,
            healthLabel = healthLabel,
            healthScore = healthScore,
            temperatureC = temperatureC,
            voltageMv = voltageMv,
            currentNowMa = effectiveMa,
            currentAvgMa = currentAvgMa,
            estimatedWatts = watts,
            technology = tech,
            chargeCounterMah = chargeCounterMah,
            isPowerSaveMode = powerManager.isPowerSaveMode,
            timestampMs = System.currentTimeMillis()
        )
    }

    private fun normalizeCurrentToMa(raw: Int): Int {
        if (raw == Int.MIN_VALUE || raw == 0) return 0
        val magnitude = abs(raw)
        return if (magnitude > 15_000) magnitude / 1000 else magnitude
    }

    private fun recordSample(t: BatteryTelemetry) {
        val current = _history.value
        val last = current.lastOrNull()
        if (last == null ||
            t.timestampMs - last.timestampMs >= 2000L ||
            last.level != t.level
        ) {
            val next = (current + TelemetrySample(t.timestampMs, t.level, t.estimatedWatts, t.temperatureC)).takeLast(24)
            _history.value = next
        }
    }
}
