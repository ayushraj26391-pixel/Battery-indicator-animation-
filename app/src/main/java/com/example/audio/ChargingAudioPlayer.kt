package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.ChargingSoundOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ChargingAudioPlayer(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null
    private var alarmJob: Job? = null

    fun playChargingChime(option: ChargingSoundOption, customUriString: String?, vibrate: Boolean) {
        if (vibrate) pulseHaptic(short = true)
        when (option) {
            ChargingSoundOption.SILENT -> Unit
            ChargingSoundOption.IOS_MAGSAFE -> playNotes(listOf(587.33 to 120, 880.0 to 260))
            ChargingSoundOption.NEON_SURGE -> playNotes(listOf(440.0 to 90, 659.25 to 90, 987.77 to 240))
            ChargingSoundOption.CRYSTAL_DING -> playNotes(listOf(1046.5 to 320))
            ChargingSoundOption.WARP_PULSE -> playNotes(listOf(392.0 to 100, 783.99 to 100, 1174.66 to 220))
            ChargingSoundOption.CUSTOM_AUDIO -> {
                if (!customUriString.isNullOrBlank()) {
                    playUri(customUriString)
                } else {
                    playNotes(listOf(587.33 to 120, 880.0 to 260))
                }
            }
        }
    }

    fun startAlarmLoop(vibrate: Boolean) {
        stopAlarm()
        alarmJob = scope.launch {
            while (isActive) {
                if (vibrate) pulseHaptic(short = false)
                playSynthesizedNotesBlocking(listOf(880.0 to 160, 1174.66 to 180, 880.0 to 160))
                delay(700)
            }
        }
    }

    fun stopAlarm() {
        alarmJob?.cancel()
        alarmJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        scope.launch {
            playSynthesizedNotesBlocking(notes)
        }
    }

    private fun playUri(uriString: String) {
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, Uri.parse(uriString))
                setOnCompletionListener {
                    it.release()
                    if (mediaPlayer === it) mediaPlayer = null
                }
                prepare()
                start()
            }
        }.onFailure {
            playNotes(listOf(587.33 to 120, 880.0 to 260))
        }
    }

    private fun playSynthesizedNotesBlocking(notes: List<Pair<Double, Int>>) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (i / (sampleRate * 0.012)).coerceAtMost(1.0)
                val decay = exp(-4.5 * i.toDouble() / count)
                val wave = (sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 2.0 * t) * 0.22)
                val sample = (wave * attack * decay * Short.MAX_VALUE * 0.45).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[offset + i] = sample.toShort()
            }
            offset += count
        }

        runCatching {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val totalMs = notes.sumOf { it.second }.toLong() + 60L
            Thread.sleep(totalMs)
            track.stop()
            track.release()
        }
    }

    private fun pulseHaptic(short: Boolean) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val duration = if (short) 45L else 240L
                val amplitude = if (short) 160 else VibrationEffect.DEFAULT_AMPLITUDE
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (short) 45L else 240L)
            }
        }
    }
}
