package com.example.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Available real MP3 telolet horn tracks bundled in res/raw/.
 */
enum class TeloletTrack(
    val label: String,
    @RawRes val resId: Int,
) {
    BASURI_V3("Basuri V3", R.raw.telolet_basuri_v3),
    BASURI_2023("Basuri 2023", R.raw.telolet_basuri_2023),
    BUKIT_BERBUNGA("Bukit Berbunga", R.raw.telolet_bukit_berbunga),
}

/**
 * Audio player for Indonesian truck/bus air-horn "Om Telolet Om" MP3 tracks
 * plus lightweight synthesized arrival chimes and road alert beeps.
 */
object TeloletSoundPlayer {
    private const val SAMPLE_RATE = 22_050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val playerLock = Any()

    @Volatile
    private var appContext: Context? = null

    private var activePlayer: MediaPlayer? = null

    @Volatile
    var isMuted: Boolean = false

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /**
     * Plays either the chosen [TeloletTrack] or a random one from the 3 uploaded MP3s.
     * Returns the track that was selected so the UI can show its name.
     */
    fun playTelolet(preferredIndex: Int = -1): TeloletTrack {
        val tracks = TeloletTrack.entries
        val chosen = if (preferredIndex in tracks.indices) {
            tracks[preferredIndex]
        } else {
            tracks[Random.nextInt(tracks.size)]
        }
        if (isMuted) return chosen

        val context = appContext
        if (context == null) {
            scope.launch { playFallbackSynth() }
            return chosen
        }

        try {
            stopTelolet()
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                val afd = context.resources.openRawResourceFd(chosen.resId)
                    ?: throw IllegalStateException("Resource not found: ${chosen.resId}")
                afd.use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                setVolume(0.95f, 0.95f)
                setOnCompletionListener { mp ->
                    releaseIfActive(mp)
                }
                setOnErrorListener { mp, _, _ ->
                    releaseIfActive(mp)
                    true
                }
                prepare()
                start()
            }
            synchronized(playerLock) {
                activePlayer = player
            }
        } catch (_: Throwable) {
            stopTelolet()
            scope.launch { playFallbackSynth() }
        }
        return chosen
    }

    fun stopTelolet() {
        synchronized(playerLock) {
            val mp = activePlayer
            activePlayer = null
            if (mp != null) {
                try {
                    if (mp.isPlaying) mp.stop()
                } catch (_: Throwable) {
                }
                try {
                    mp.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun releaseIfActive(mp: MediaPlayer) {
        synchronized(playerLock) {
            if (activePlayer === mp) {
                activePlayer = null
            }
        }
        try {
            mp.release()
        } catch (_: Throwable) {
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

    private fun playFallbackSynth() {
        val pattern = listOf(
            392.0 to 130, 0.0 to 35,
            493.88 to 130, 0.0 to 35,
            587.33 to 240, 0.0 to 80,
            392.0 to 120, 0.0 to 35,
            523.25 to 120, 0.0 to 35,
            659.25 to 280,
        )
        playSequence(pattern, brassy = true, masterVolume = 0.50)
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
