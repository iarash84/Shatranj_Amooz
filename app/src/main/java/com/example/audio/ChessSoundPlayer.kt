package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency offline procedural sound engine synthesizing warm wooden chess knocks
 * and gentle chime tones. Uses a single daemon executor and reusable MODE_STATIC
 * AudioTrack instances so piece moves never spawn OS threads or stall frame pacing.
 */
object ChessSoundPlayer {
    private const val SAMPLE_RATE = 22050

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "chess-audio").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
        }
    }

    private enum class SoundType {
        SELECT, MOVE, CAPTURE, CHECK, WIN, DRAW_OR_LOSS, WRONG
    }

    private val pcmCache = HashMap<SoundType, ShortArray>(SoundType.entries.size)
    private val trackCache = HashMap<SoundType, AudioTrack>(SoundType.entries.size)

    @Volatile
    private var prewarmed = false

    fun prewarm(enabled: Boolean) {
        if (!enabled || prewarmed) return
        prewarmed = true
        executor.execute {
            try {
                // Pre-synthesize and initialize the most frequent gameplay sounds off the main thread
                ensureTrack(SoundType.SELECT)
                ensureTrack(SoundType.MOVE)
                ensureTrack(SoundType.CAPTURE)
                ensureTrack(SoundType.CHECK)
            } catch (_: Throwable) {
                // Safe ignore on headless/muted devices
            }
        }
    }

    fun playSelect(enabled: Boolean) {
        if (enabled) play(SoundType.SELECT)
    }

    fun playMove(enabled: Boolean) {
        if (enabled) play(SoundType.MOVE)
    }

    fun playCapture(enabled: Boolean) {
        if (enabled) play(SoundType.CAPTURE)
    }

    fun playCheck(enabled: Boolean) {
        if (enabled) play(SoundType.CHECK)
    }

    fun playWin(enabled: Boolean) {
        if (enabled) play(SoundType.WIN)
    }

    fun playDrawOrLoss(enabled: Boolean) {
        if (enabled) play(SoundType.DRAW_OR_LOSS)
    }

    fun playWrong(enabled: Boolean) {
        if (enabled) play(SoundType.WRONG)
    }

    private fun play(type: SoundType) {
        executor.execute {
            try {
                val track = ensureTrack(type) ?: return@execute
                if (track.state != AudioTrack.STATE_INITIALIZED) return@execute
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.reloadStaticData()
                track.play()
            } catch (_: Throwable) {
                // Drop broken track and silently ignore on headless/muted environments
                val old = trackCache.remove(type)
                try {
                    old?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun ensureTrack(type: SoundType): AudioTrack? {
        val existing = trackCache[type]
        if (existing != null && existing.state == AudioTrack.STATE_INITIALIZED) {
            return existing
        }
        existing?.let {
            try {
                it.release()
            } catch (_: Throwable) {
            }
        }
        val samples = pcmCache.getOrPut(type) { synthesize(type) }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            return null
        }
        val written = track.write(samples, 0, samples.size)
        if (written <= 0) {
            track.release()
            return null
        }
        trackCache[type] = track
        return track
    }

    private fun synthesize(type: SoundType): ShortArray = when (type) {
        SoundType.SELECT -> synthesizeWoodTick(durationMs = 28, freq = 620.0, amp = 0.25)
        SoundType.MOVE -> synthesizeWoodKnock(durationMs = 70, f1 = 230.0, f2 = 410.0, amp = 0.55)
        SoundType.CAPTURE -> synthesizeCaptureKnock()
        SoundType.CHECK -> synthesizeCheckSound()
        SoundType.WIN -> synthesizeChord(doubleArrayOf(523.25, 659.25, 783.99), 360)
        SoundType.DRAW_OR_LOSS -> synthesizeChord(doubleArrayOf(392.0, 349.23, 329.63), 340)
        SoundType.WRONG -> synthesizeWrongTap()
    }

    private fun synthesizeWoodTick(durationMs: Int, freq: Double, amp: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 140.0)
            val s = sin(2.0 * PI * freq * t) * env * amp
            out[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeWoodKnock(durationMs: Int, f1: Double, f2: Double, amp: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(42)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val body = (0.65 * sin(2.0 * PI * f1 * t) + 0.35 * sin(2.0 * PI * f2 * t)) * exp(-t * 72.0)
            val click = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 380.0) * 0.25
            val s = (body + click) * amp
            out[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeCaptureKnock(): ShortArray {
        val first = synthesizeWoodKnock(durationMs = 45, f1 = 290.0, f2 = 540.0, amp = 0.55)
        val second = synthesizeWoodKnock(durationMs = 80, f1 = 175.0, f2 = 340.0, amp = 0.72)
        val gap = (SAMPLE_RATE * 18) / 1000
        val out = ShortArray(first.size + gap + second.size)
        first.copyInto(out, 0)
        second.copyInto(out, first.size + gap)
        return out
    }

    private fun synthesizeCheckSound(): ShortArray {
        val knock = synthesizeWoodKnock(durationMs = 65, f1 = 240.0, f2 = 430.0, amp = 0.52)
        val chimeCount = (SAMPLE_RATE * 170) / 1000
        val out = ShortArray(maxOf(knock.size, chimeCount))
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val k = if (i < knock.size) knock[i].toDouble() / Short.MAX_VALUE else 0.0
            val c = (0.7 * sin(2.0 * PI * 740.0 * t) + 0.3 * sin(2.0 * PI * 1110.0 * t)) * exp(-t * 16.0) * 0.28
            val s = (k + c).coerceIn(-0.98, 0.98)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeWrongTap(): ShortArray {
        val a = synthesizeWoodKnock(durationMs = 55, f1 = 160.0, f2 = 210.0, amp = 0.48)
        val b = synthesizeWoodKnock(durationMs = 75, f1 = 128.0, f2 = 172.0, amp = 0.52)
        val gap = (SAMPLE_RATE * 35) / 1000
        val out = ShortArray(a.size + gap + b.size)
        a.copyInto(out, 0)
        b.copyInto(out, a.size + gap)
        return out
    }

    private fun synthesizeChord(freqs: DoubleArray, durationMs: Int): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            freqs.forEachIndexed { idx, f ->
                val delay = idx * 0.065
                if (t >= delay) {
                    val lt = t - delay
                    sum += sin(2.0 * PI * f * lt) * exp(-lt * 8.0)
                }
            }
            val s = (sum / freqs.size * 0.55).coerceIn(-0.95, 0.95)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
