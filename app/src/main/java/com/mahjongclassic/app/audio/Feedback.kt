package com.mahjongclassic.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Sound and vibration. Sounds are short synthesized tones, so the app needs
 * no audio files.
 */
class Feedback(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= 31) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    private var musicJob: Job? = null

    var soundOn = true
    var vibrationOn = true

    fun tap() = tone(520.0, 50, 0.25f)
    fun match() {
        tone(880.0, 110, 0.3f)
        scope.launch { delay(70); tone(1320.0, 140, 0.25f) }
        vibrate(25)
    }
    fun blocked() {
        tone(180.0, 90, 0.2f)
        vibrate(10)
    }
    fun win() = scope.launch {
        for (f in listOf(660.0, 880.0, 990.0, 1320.0)) { tone(f, 160, 0.3f); delay(120) }
    }

    /** Quiet pentatonic notes, one every second or so, while [on]. */
    fun music(on: Boolean) {
        if (on == (musicJob?.isActive == true)) return
        musicJob?.cancel()
        musicJob = if (!on) null else scope.launch {
            val notes = listOf(392.0, 440.0, 523.25, 587.33, 659.25, 783.99)
            while (isActive) {
                play(notes[Random.nextInt(notes.size)], 700, 0.07f)
                delay(900L + Random.nextLong(600))
            }
        }
    }

    private fun tone(freq: Double, ms: Int, volume: Float) {
        if (soundOn) scope.launch { play(freq, ms, volume) }
    }

    private suspend fun play(freq: Double, ms: Int, volume: Float) {
        val rate = 22050
        val n = rate * ms / 1000
        val pcm = ShortArray(n) { i ->
            val env = (1.0 - i.toDouble() / n).pow(2)
            (sin(2 * PI * freq * i / rate) * env * volume * Short.MAX_VALUE).toInt().toShort()
        }
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(rate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(n * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return
        try {
            track.write(pcm, 0, n)
            track.play()
            delay(ms + 60L)
        } finally {
            track.release()
        }
    }

    private fun vibrate(ms: Long) {
        if (!vibrationOn) return
        vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun release() {
        musicJob?.cancel()
    }
}
