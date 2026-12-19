package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-asset synthesizer for authentic Indonesian truck/bus
 * air-horn "Om Telolet Om" melodies and crisp game cues.
 */
object TeloletSoundPlayer {
    private const val SAMPLE_RATE = 22_050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isMuted: Boolean = false

    private val teloletPatterns: List<List<Pair<Double, Int>>> = listOf(
        // Pattern 1: Classic "Te-lo-let! Te-lo-let!"
        listOf(
            392.0 to 130, 0.0 to 35,
            493.88 to 130, 0.0 to 35,
            587.33 to 240, 0.0 to 80,
            392.0 to 120, 0.0 to 35,
            523.25 to 120, 0.0 to 35,
            659.25 to 280,
        ),
        // Pattern 2: Upbeat Pantura riff
        listOf(
            440.0 to 110, 0.0 to 25,
            554.37 to 110, 0.0 to 25,
            659.25 to 180, 0.0 to 50,
            554.37 to 100, 0.0 to 25,
            659.25 to 110, 0.0 to 25,
            783.99 to 260,
        ),
        // Pattern 3: Fast "Basuri" style triad
        listOf(
            523.25 to 95, 0.0 to 20,
            659.25 to 95, 0.0 to 20,
            783.99 to 110, 0.0 to 25,
            659.25 to 95, 0.0 to 20,
            783.99 to 110, 0.0 to 25,
            1046.5 to 240,
        ),
    )

    fun playTelolet() {
        if (isMuted) return
        val pattern = teloletPatterns[Random.nextInt(teloletPatterns.size)]
        scope.launch {
            playSequence(pattern, brassy = true, masterVolume = 0.55)
        }
    }

    fun playArrivalChime() {
        if (isMuted) return
        val notes = listOf(
            523.25 to 110, 0.0 to 25,
            659.25 to 110, 0.0 to 25,
            783.99 to 180, 0.0 to 40,
            1046.5 to 300,
        )
        scope.launch {
            playSequence(notes, brassy = false, masterVolume = 0.35)
        }
    }

    fun playAlertBeep() {
        if (isMuted) return
        val notes = listOf(
            620.0 to 100, 0.0 to 55,
            520.0 to 140,
        )
        scope.launch {
            playSequence(notes, brassy = false, masterVolume = 0.32)
        }
    }

    private fun playSequence(
        notes: List<Pair<Double, Int>>,
        brassy: Boolean,
        masterVolume: Double,
    ) {
        try {
            val totalSamples = notes.sumOf { (it.second * SAMPLE_RATE) / 1000 }
            if (totalSamples <= 0) return

            val pcm = ShortArray(totalSamples)
            var cursor = 0
            for ((freq, durationMs) in notes) {
                val count = (durationMs * SAMPLE_RATE) / 1000
                if (freq <= 0.0) {
                    cursor += count
                    continue
                }
                val attackSamples = (0.012 * SAMPLE_RATE).toInt().coerceAtLeast(1)
                val releaseSamples = (0.025 * SAMPLE_RATE).toInt().coerceAtLeast(1)
                for (i in 0 until count) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val env = when {
                        i < attackSamples -> i.toDouble() / attackSamples
                        i > count - releaseSamples -> ((count - i).toDouble() / releaseSamples).coerceAtLeast(0.0)
                        else -> 1.0
                    }
                    val sample = if (brassy) {
                        // Dual slightly detuned air-horn harmonics for rich brassy telolet tone
                        val w1 = sin(2.0 * PI * freq * t)
                        val w2 = sin(2.0 * PI * (freq * 1.006) * t)
                        val h2 = 0.42 * sin(2.0 * PI * (freq * 2.0) * t)
                        val h3 = 0.24 * sin(2.0 * PI * (freq * 3.0) * t)
                        ((w1 + w2) * 0.45 + h2 + h3).coerceIn(-1.0, 1.0)
                    } else {
                        val w1 = sin(2.0 * PI * freq * t)
                        val h2 = 0.2 * sin(2.0 * PI * (freq * 2.0) * t)
                        (w1 * 0.8 + h2).coerceIn(-1.0, 1.0)
                    }
                    pcm[cursor + i] = (sample * env * masterVolume * Short.MAX_VALUE).toInt().toShort()
                }
                cursor += count
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (totalSamples * 1000L / SAMPLE_RATE) + 120L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless or muted devices
        }
    }
}
