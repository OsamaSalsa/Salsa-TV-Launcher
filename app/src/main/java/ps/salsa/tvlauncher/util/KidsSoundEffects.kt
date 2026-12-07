package ps.salsa.tvlauncher.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Playful, clearly audible synthesized navigation (move) and selection (click) sounds for Kids Mode.
 * Uses USAGE_MEDIA (STREAM_MUSIC) and a persistent MODE_STREAM AudioTrack with trailing flush frames
 * so sounds play reliably on Android TV (HDMI DACs) and mobile speakers even when system touch sounds are off.
 */
object KidsSoundEffects {

    private const val SAMPLE_RATE = 44100
    private const val FOCUS_COOLDOWN_MS = 50L
    private const val CLICK_COOLDOWN_MS = 60L

    // Bounded 2-slot queue drops stale pending ticks during rapid scrolling while never dropping a click
    private val audioExecutor = ThreadPoolExecutor(
        1,
        1,
        60L,
        TimeUnit.SECONDS,
        ArrayBlockingQueue(2),
        { runnable -> Thread(runnable, "kids-ui-sound").apply { isDaemon = true } },
        ThreadPoolExecutor.DiscardOldestPolicy()
    ).apply { allowCoreThreadTimeOut(true) }

    @Volatile
    private var lastFocusMs = 0L

    @Volatile
    private var lastClickMs = 0L

    private var persistentTrack: AudioTrack? = null

    // Playful wooden marimba / bubble tick (~65 ms, peak ~0.72 amplitude) + 85ms trailing flush
    private val focusTickPcm: ShortArray by lazy {
        val tone = synthesizeTone(
            durationMs = 65,
            startFreqHz = 520.0,
            endFreqHz = 860.0,
            amplitude = 0.72,
            decayRate = 4.2,
            harmonicGain = 0.28
        )
        padWithFlushSilence(tone, flushMs = 85)
    }

    // Cheerful two-note cartoon pop-chime (~115 ms, peak ~0.85 amplitude) + 95ms trailing flush
    private val clickPopPcm: ShortArray by lazy {
        val note1 = synthesizeTone(
            durationMs = 50,
            startFreqHz = 587.33, // D5
            endFreqHz = 783.99,   // G5
            amplitude = 0.82,
            decayRate = 3.6,
            harmonicGain = 0.30
        )
        val note2 = synthesizeTone(
            durationMs = 65,
            startFreqHz = 880.0,  // A5
            endFreqHz = 1174.66,  // D6
            amplitude = 0.86,
            decayRate = 3.4,
            harmonicGain = 0.32
        )
        val combined = ShortArray(note1.size + note2.size)
        System.arraycopy(note1, 0, combined, 0, note1.size)
        System.arraycopy(note2, 0, combined, note1.size, note2.size)
        padWithFlushSilence(combined, flushMs = 95)
    }

    fun playFocusTick() {
        val now = System.currentTimeMillis()
        if (now - lastFocusMs < FOCUS_COOLDOWN_MS) return
        lastFocusMs = now
        playBufferAsync(focusTickPcm)
    }

    fun playClickPop() {
        val now = System.currentTimeMillis()
        if (now - lastClickMs < CLICK_COOLDOWN_MS) return
        lastClickMs = now
        playBufferAsync(clickPopPcm)
    }

    private fun playBufferAsync(samples: ShortArray) {
        try {
            audioExecutor.execute {
                playSamplesStreaming(samples)
            }
        } catch (_: Throwable) {
            // Safe no-op in headless/test environments
        }
    }

    private fun getOrCreateStreamingTrack(minRequiredBytes: Int): AudioTrack? {
        val existing = persistentTrack
        if (existing != null && existing.state == AudioTrack.STATE_INITIALIZED) {
            return existing
        }
        try {
            existing?.release()
        } catch (_: Throwable) {}
        persistentTrack = null

        val minBuffer = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) return null

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val format = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val bufferBytes = maxOf(minBuffer * 2, minRequiredBytes)
        val track = AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(bufferBytes)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            try {
                track.release()
            } catch (_: Throwable) {}
            return null
        }
        try {
            track.setVolume(1.0f)
            track.play()
        } catch (_: Throwable) {}
        persistentTrack = track
        return track
    }

    private fun playSamplesStreaming(samples: ShortArray) {
        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuffer <= 0) return

            // Ensure sample count is at least minBuffer bytes so MODE_STREAM flushes immediately
            val minSamples = (minBuffer / 2) + 256
            val payload = if (samples.size >= minSamples) {
                samples
            } else {
                ShortArray(minSamples).also { padded ->
                    System.arraycopy(samples, 0, padded, 0, samples.size)
                }
            }

            val track = getOrCreateStreamingTrack(payload.size * 2) ?: return
            if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                track.play()
            }
            val written = track.write(payload, 0, payload.size, AudioTrack.WRITE_BLOCKING)
            if (written < 0) {
                // Track became invalid; recreate once
                try {
                    track.release()
                } catch (_: Throwable) {}
                persistentTrack = null
                val retryTrack = getOrCreateStreamingTrack(payload.size * 2) ?: return
                retryTrack.write(payload, 0, payload.size, AudioTrack.WRITE_BLOCKING)
            }
        } catch (_: Throwable) {
            // Ignore audio unavailability in Robolectric / silent hardware
        }
    }

    private fun padWithFlushSilence(tone: ShortArray, flushMs: Int): ShortArray {
        val flushSamples = (SAMPLE_RATE * flushMs) / 1000
        val out = ShortArray(tone.size + flushSamples)
        System.arraycopy(tone, 0, out, 0, tone.size)
        return out
    }

    private fun synthesizeTone(
        durationMs: Int,
        startFreqHz: Double,
        endFreqHz: Double,
        amplitude: Double,
        decayRate: Double,
        harmonicGain: Double
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(totalSamples)
        var phase = 0.0
        var harmonicPhase = 0.0
        val attackSamples = (SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)

        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples.toDouble()
            val freq = startFreqHz + (endFreqHz - startFreqHz) * progress
            val phaseStep = 2.0 * PI * freq / SAMPLE_RATE
            phase += phaseStep
            harmonicPhase += phaseStep * 2.0

            val attackEnv = if (i < attackSamples) {
                i.toDouble() / attackSamples.toDouble()
            } else {
                1.0
            }
            val decayEnv = exp(-decayRate * progress)
            val tailFade = if (progress > 0.82) (1.0 - progress) / 0.18 else 1.0
            val env = attackEnv * decayEnv * tailFade

            val wave = sin(phase) + harmonicGain * sin(harmonicPhase)
            val scaled = (wave / (1.0 + harmonicGain)) * amplitude * env
            val pcm = (scaled * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = pcm.toShort()
        }
        return out
    }
}
