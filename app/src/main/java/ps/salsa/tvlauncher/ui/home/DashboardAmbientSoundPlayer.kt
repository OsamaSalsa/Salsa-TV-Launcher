package ps.salsa.tvlauncher.ui.home

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ps.salsa.tvlauncher.ui.news.NewsVoicePlaybackTracker
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

internal object DashboardAmbientSoundPresets {
    const val OFF = "off"
    const val STUDIO_PULSE = "studio_pulse"
    const val WARM_PIANO = "warm_piano"
    const val SOFT_RAIN = "soft_rain"
    const val NIGHT_HORIZON = "night_horizon"
    const val SOFT_CHIME = "soft_chime"
    const val LOFI_CHILL = "lofi_chill"
    const val NATURE_RAIN = "nature_rain"
    const val AMBIENT_SPACE = "ambient_space"
    const val ORIENTAL_CAFE = "oriental_cafe"
    const val BOSSA_LOUNGE = "bossa_lounge"
    const val SMOOTH_JAZZ = "smooth_jazz"
    const val OCEAN_WAVES = "ocean_waves"
    const val CLASSIC_CHILL = "classic_chill"
    const val CUSTOM_FILE = "custom_file"

    val BUILT_IN_MODES = setOf(
        STUDIO_PULSE,
        WARM_PIANO,
        SOFT_RAIN,
        NIGHT_HORIZON,
        SOFT_CHIME,
        LOFI_CHILL,
        NATURE_RAIN,
        AMBIENT_SPACE,
        ORIENTAL_CAFE,
        BOSSA_LOUNGE,
        SMOOTH_JAZZ,
        OCEAN_WAVES,
        CLASSIC_CHILL
    )
}

/**
 * Pure Kotlin 44.1kHz real-time PCM ambient soundscape synthesizer for Info, Slideshow,
 * Broadcast & Dashboard screensavers.
 *
 * Uses strictly phase-safe oscillators (constant frequency or zero-phase note-local time)
 * with realistic acoustic harmonic decay envelopes so every preset sounds clear, musical,
 * warm, and completely free of FM drift, clicks, or resampling artifacts.
 */
internal object DashboardAmbientSoundEngine {
    const val SAMPLE_RATE = 44100
    private const val TWO_PI = 2.0 * PI

    // Warm Cmaj9 -> Am9 -> Fmaj9 -> G6 piano chord progression (Hz)
    private val PIANO_CHORDS = arrayOf(
        doubleArrayOf(130.81, 196.00, 246.94, 293.66, 329.63), // C3 G3 B3 D4 E4
        doubleArrayOf(110.00, 164.81, 220.00, 246.94, 329.63), // A2 E3 A3 B3 E4
        doubleArrayOf(87.31, 174.61, 220.00, 261.63, 329.63),  // F2 F3 A3 C4 E4
        doubleArrayOf(98.00, 196.00, 246.94, 293.66, 329.63)   // G2 G3 B3 D4 E4
    )

    // Mellow Lo-Fi Rhodes jazz progression: Dm9 -> G13 -> Cmaj9 -> A7 (Hz)
    private val LOFI_CHORDS = arrayOf(
        doubleArrayOf(146.83, 220.00, 261.63, 329.63, 349.23), // D3 A3 C4 E4 F4
        doubleArrayOf(98.00, 196.00, 246.94, 329.63, 349.23),  // G2 G3 B3 E4 F4
        doubleArrayOf(130.81, 196.00, 246.94, 293.66, 329.63), // C3 G3 B3 D4 E4
        doubleArrayOf(110.00, 164.81, 196.00, 261.63, 329.63)  // A2 E3 G3 C4 E4
    )

    // Evolving celestial space chords: Am9 -> Fmaj7 -> Cmaj9 -> Em7 (Hz)
    private val SPACE_CHORDS = arrayOf(
        doubleArrayOf(110.00, 164.81, 246.94, 261.63), // A2 E3 B3 C4
        doubleArrayOf(87.31, 174.61, 220.00, 329.63),  // F2 F3 A3 E4
        doubleArrayOf(130.81, 196.00, 246.94, 293.66), // C3 G3 B3 D4
        doubleArrayOf(82.41, 164.81, 246.94, 293.66)   // E2 E3 B3 D4
    )

    // Broadcast studio warm progression: Cmaj7 -> G6 -> Am7 -> Fmaj7 (Hz)
    private val STUDIO_CHORDS = arrayOf(
        doubleArrayOf(130.81, 196.00, 246.94, 329.63),
        doubleArrayOf(98.00, 196.00, 246.94, 329.63),
        doubleArrayOf(110.00, 164.81, 220.00, 261.63),
        doubleArrayOf(87.31, 174.61, 220.00, 261.63)
    )

    // Pentatonic crystal chime melody (D major pentatonic, Hz)
    private val CHIME_NOTES = doubleArrayOf(
        587.33, 739.99, 880.00, 659.25, 493.88, 739.99, 880.00, 1174.66
    )

    // Expressive Arabic D-Hijaz acoustic oud melody (0.0 = gentle rest)
    private val ORIENTAL_MELODY = doubleArrayOf(
        293.66, // D4
        369.99, // F#4
        392.00, // G4
        440.00, // A4
        392.00, // G4
        369.99, // F#4
        311.13, // Eb4
        293.66, // D4
        0.0,    // breath/rest
        392.00, // G4
        440.00, // A4
        466.16, // Bb4
        440.00, // A4
        392.00, // G4
        369.99, // F#4
        293.66  // D4
    )

    internal class SynthState {
        var sampleIndex: Long = 0L
        var currentGain: Float = 0f
        var lastMode: String = ""
        var rngState: Int = 0x5A17C931

        // Pink noise + band-shaped natural rain filter states
        var b0: Double = 0.0
        var b1: Double = 0.0
        var b2: Double = 0.0
        var rainHp: Double = 0.0
        var rainLp1: Double = 0.0
        var rainLp2: Double = 0.0

        private fun nextWhiteNoise(): Double {
            var x = rngState
            x = x xor (x shl 13)
            x = x xor (x ushr 17)
            x = x xor (x shl 5)
            rngState = if (x == 0) 0x5A17C931 else x
            return rngState.toDouble() / Int.MAX_VALUE.toDouble()
        }

        /**
         * Natural soft rainfall at 44.1kHz:
         * Paul Kellet pink noise -> ~175Hz high-pass (removes muddy rumble)
         * -> 2-pole ~1.7kHz low-pass (warm crisp rainfall texture) + slow natural breeze swell.
         */
        fun nextNaturalRainSample(tSec: Double): Double {
            val white = nextWhiteNoise()
            b0 = 0.99765 * b0 + white * 0.0990460
            b1 = 0.96300 * b1 + white * 0.2965164
            b2 = 0.57000 * b2 + white * 1.0526913
            val pink = (b0 + b1 + b2 + white * 0.1848) * 0.14

            // High-pass to remove muddy low rumble
            rainHp += 0.025 * (pink - rainHp)
            val cleanPink = pink - rainHp

            // Gentle 2-pole low-pass for smooth rainfall sheen
            rainLp1 += 0.28 * (cleanPink - rainLp1)
            rainLp2 += 0.22 * (rainLp1 - rainLp2)

            val breeze = 0.80 + 0.20 * (0.5 + 0.5 * sin(TWO_PI * 0.08 * tSec))
            return rainLp2 * breeze * 1.45
        }
    }

    /**
     * Synthesizes a clean, warm electric/acoustic piano note using note-local time [localT]
     * so phase always starts at 0 (zero attack clicks) and upper harmonics decay naturally.
     */
    private fun renderWarmKeyNote(freq: Double, localT: Double, decayRate: Double): Double {
        if (localT < 0.0) return 0.0
        val attack = (localT / 0.018).coerceIn(0.0, 1.0)
        val envFund = attack * exp(-localT * decayRate)
        val envHarm2 = attack * exp(-localT * (decayRate * 2.1))
        val envHarm3 = attack * exp(-localT * (decayRate * 3.8))
        return sin(TWO_PI * freq * localT) * envFund * 0.72 +
            sin(TWO_PI * freq * 2.0 * localT) * envHarm2 * 0.22 +
            sin(TWO_PI * freq * 3.0 * localT) * envHarm3 * 0.06
    }

    /**
     * Synthesizes a warm plucked acoustic string (Oud/Qanun) note using note-local time [localT].
     */
    private fun renderAcousticPluck(freq: Double, localT: Double): Double {
        if (localT < 0.0 || freq <= 0.0) return 0.0
        val attack = (localT / 0.012).coerceIn(0.0, 1.0)
        val env1 = attack * exp(-localT * 1.65)
        val env2 = attack * exp(-localT * 3.10)
        val env3 = attack * exp(-localT * 5.20)
        val env4 = attack * exp(-localT * 7.50)
        return sin(TWO_PI * freq * localT) * env1 * 0.62 +
            sin(TWO_PI * freq * 2.0 * localT) * env2 * 0.24 +
            sin(TWO_PI * freq * 3.0 * localT) * env3 * 0.10 +
            sin(TWO_PI * freq * 4.0 * localT) * env4 * 0.04
    }

    /**
     * Renders a smooth cosine-crossfaded harmonic pad chord using constant-frequency
     * chorus pairs (safe at any duration, zero FM drift).
     */
    private fun renderSmoothPadChord(
        chords: Array<DoubleArray>,
        chordDur: Double,
        t: Double,
        detuneHz: Double
    ): Double {
        val rawStep = (t / chordDur).toInt()
        val chordIdx = rawStep % chords.size
        val localT = t - (rawStep * chordDur)
        val fadeIn = (localT / 0.65).coerceIn(0.0, 1.0)
        val fadeOut = ((chordDur - localT) / 0.85).coerceIn(0.0, 1.0)
        val env = 0.5 * (1.0 - cos(PI * fadeIn)) * 0.5 * (1.0 - cos(PI * fadeOut))
        val freqs = chords[chordIdx]
        var sum = 0.0
        for (f in freqs) {
            val voice = 0.55 * sin(TWO_PI * f * localT) +
                0.35 * sin(TWO_PI * (f + detuneHz) * localT) +
                0.10 * sin(TWO_PI * (f * 2.0) * localT)
            sum += voice
        }
        return (sum / freqs.size.coerceAtLeast(1)) * env
    }

    fun renderBlock(
        mode: String,
        targetAmplitude: Float,
        output: ShortArray,
        state: SynthState,
        offset: Int = 0,
        length: Int = output.size
    ) {
        if (mode !in DashboardAmbientSoundPresets.BUILT_IN_MODES) {
            for (i in offset until (offset + length)) {
                output[i] = 0
            }
            return
        }

        if (state.lastMode != mode) {
            state.lastMode = mode
            state.currentGain = 0f
        }

        val sr = SAMPLE_RATE.toDouble()
        for (i in offset until (offset + length)) {
            val idx = state.sampleIndex++
            val t = idx / sr

            // Smooth ~60ms exponential gain ramp prevents clicks or zipper noise
            state.currentGain += (targetAmplitude - state.currentGain) * 0.0007f

            val rawSample: Double = when (mode) {
                DashboardAmbientSoundPresets.STUDIO_PULSE -> {
                    // Clean warm newsroom studio chords with gentle 72 BPM pulse
                    val pad = renderSmoothPadChord(STUDIO_CHORDS, chordDur = 4.0, t = t, detuneHz = 0.25)
                    val beatPhase = 0.5 + 0.5 * sin(TWO_PI * 1.2 * t - PI * 0.5)
                    val pulse = 0.82 + 0.18 * beatPhase * beatPhase
                    pad * pulse * 1.45
                }

                DashboardAmbientSoundPresets.WARM_PIANO,
                DashboardAmbientSoundPresets.CLASSIC_CHILL -> {
                    // Expressive rolled warm piano chords (4.4s per chord)
                    val chordDur = 4.4
                    val step = (t / chordDur).toInt()
                    val chordIdx = step % PIANO_CHORDS.size
                    val localT = t - (step * chordDur)
                    val freqs = PIANO_CHORDS[chordIdx]
                    var chordSum = 0.0
                    for (n in freqs.indices) {
                        val noteStart = n * 0.042 // soft natural pianist roll
                        val noteT = localT - noteStart
                        chordSum += renderWarmKeyNote(freqs[n], noteT, decayRate = 0.55)
                    }
                    val tailFade = ((chordDur - localT) / 0.25).coerceIn(0.0, 1.0)
                    (chordSum / freqs.size) * tailFade * 1.75
                }

                DashboardAmbientSoundPresets.LOFI_CHILL,
                DashboardAmbientSoundPresets.BOSSA_LOUNGE,
                DashboardAmbientSoundPresets.SMOOTH_JAZZ -> {
                    // Crisp, warm Lo-Fi Rhodes electric piano chords + gentle rhythmic bass
                    val chordDur = 3.2
                    val step = (t / chordDur).toInt()
                    val chordIdx = step % LOFI_CHORDS.size
                    val localT = t - (step * chordDur)
                    val freqs = LOFI_CHORDS[chordIdx]

                    var keys = 0.0
                    for (n in freqs.indices) {
                        val noteT = localT - (n * 0.035)
                        keys += renderWarmKeyNote(freqs[n], noteT, decayRate = 0.68)
                    }
                    keys /= freqs.size

                    // Soft warm root bass pulsing cleanly on beats 1 and 3
                    val beatDur = chordDur / 2.0
                    val beatT = localT - ((localT / beatDur).toInt() * beatDur)
                    val bassFreq = freqs[0] * 0.5
                    val bassAttack = (beatT / 0.025).coerceIn(0.0, 1.0)
                    val bass = sin(TWO_PI * bassFreq * beatT) * bassAttack * exp(-beatT * 2.0) * 0.32

                    val tailFade = ((chordDur - localT) / 0.18).coerceIn(0.0, 1.0)
                    (keys * 1.65 + bass) * tailFade
                }

                DashboardAmbientSoundPresets.SOFT_RAIN,
                DashboardAmbientSoundPresets.NATURE_RAIN,
                DashboardAmbientSoundPresets.OCEAN_WAVES -> {
                    state.nextNaturalRainSample(t) * 1.35
                }

                DashboardAmbientSoundPresets.NIGHT_HORIZON,
                DashboardAmbientSoundPresets.AMBIENT_SPACE -> {
                    // Lush, slowly evolving celestial harmonic pad
                    val pad = renderSmoothPadChord(SPACE_CHORDS, chordDur = 6.5, t = t, detuneHz = 0.35)
                    val breathe = 0.86 + 0.14 * sin(TWO_PI * 0.07 * t)
                    pad * breathe * 1.55
                }

                DashboardAmbientSoundPresets.SOFT_CHIME -> {
                    // Airy warm pad + crisp crystal pentatonic bell chimes
                    val warmPad = renderSmoothPadChord(STUDIO_CHORDS, chordDur = 6.0, t = t, detuneHz = 0.22) * 0.65
                    val noteDur = 2.8
                    val step = (t / noteDur).toInt()
                    val noteIdx = step % CHIME_NOTES.size
                    val noteT = t - (step * noteDur)
                    val chimeFreq = CHIME_NOTES[noteIdx]
                    val chimeAttack = (noteT / 0.015).coerceIn(0.0, 1.0)
                    val chime = (
                        sin(TWO_PI * chimeFreq * noteT) * exp(-noteT * 1.40) * 0.72 +
                            sin(TWO_PI * chimeFreq * 2.0 * noteT) * exp(-noteT * 2.80) * 0.22 +
                            sin(TWO_PI * chimeFreq * 3.0 * noteT) * exp(-noteT * 4.50) * 0.06
                        ) * chimeAttack * 0.75
                    warmPad + chime
                }

                DashboardAmbientSoundPresets.ORIENTAL_CAFE -> {
                    // Warm melodic Arabic D-Hijaz acoustic oud phrase over a soft D-A drone bed
                    val drone = (
                        0.45 * sin(TWO_PI * 146.83 * t) +
                            0.25 * sin(TWO_PI * 220.00 * t) +
                            0.12 * sin(TWO_PI * 293.66 * t)
                        ) * (0.84 + 0.16 * sin(TWO_PI * 0.11 * t)) * 0.32

                    val noteDur = 1.45
                    val step = (t / noteDur).toInt()
                    val noteIdx = step % ORIENTAL_MELODY.size
                    val noteT = t - (step * noteDur)
                    val oudFreq = ORIENTAL_MELODY[noteIdx]
                    val melody = renderAcousticPluck(oudFreq, noteT) * 1.15

                    // Subtle echoing fifth pluck on the second half of longer notes for cafe warmth
                    val echoT = noteT - 0.72
                    val echo = if (oudFreq > 0.0 && echoT > 0.0) {
                        renderAcousticPluck(oudFreq * 0.5, echoT) * 0.28
                    } else {
                        0.0
                    }

                    drone + melody + echo
                }

                else -> 0.0
            }

            // Soft saturation ensures warm analog headroom and zero digital clipping
            val scaled = tanh(rawSample * state.currentGain.toDouble()) * Short.MAX_VALUE
            val clamped = scaled.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            output[i] = clamped.toShort()
        }
    }
}

/**
 * Plays soft background soundscapes tailored for News, Slideshow, Broadcast & Dashboard screensavers.
 * - Uses a 44.1kHz stereo offline procedural AudioTrack synth for built-in studio/ambient options.
 * - Delegates "custom_file" to ExoPlayer via [ScreensaverAmbientAudioEffect].
 * - Automatically ducks volume smoothly whenever [NewsVoicePlaybackTracker] is actively reading news aloud.
 */
@Composable
internal fun DashboardAmbientSoundEffect(
    soundMode: String,
    customSoundUri: String,
    volumePercent: Int,
    duckDuringSpeech: Boolean = true
) {
    if (soundMode == DashboardAmbientSoundPresets.OFF) return

    val isVoiceSpeaking by NewsVoicePlaybackTracker.isSpeakingFlow.collectAsStateWithLifecycle()

    if (soundMode == DashboardAmbientSoundPresets.CUSTOM_FILE) {
        val effectiveCustomVolume = remember(volumePercent, isVoiceSpeaking, duckDuringSpeech) {
            val base = volumePercent.coerceIn(5, 100)
            if (duckDuringSpeech && isVoiceSpeaking) (base * 0.15f).toInt().coerceAtLeast(2) else base
        }
        ScreensaverAmbientAudioEffect(
            musicMode = "custom_file",
            customMusicUri = customSoundUri,
            volumePercent = effectiveCustomVolume,
            duckDuringSpeech = false
        )
        return
    }

    if (soundMode !in DashboardAmbientSoundPresets.BUILT_IN_MODES) return

    val modeRef = remember { AtomicReference(soundMode) }
    val gainRef = remember { AtomicReference(0f) }
    val pausedByLifecycle = remember { AtomicBoolean(false) }

    LaunchedEffect(soundMode) {
        modeRef.set(soundMode)
    }

    LaunchedEffect(volumePercent, isVoiceSpeaking, duckDuringSpeech) {
        val base = (volumePercent.coerceIn(0, 100) / 100f) * 0.85f
        val duck = if (duckDuringSpeech && isVoiceSpeaking) 0.15f else 1.0f
        gainRef.set(base * duck)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val stopSignal = AtomicBoolean(false)
        val monoFrames = 4096

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> pausedByLifecycle.set(true)
                Lifecycle.Event.ON_START -> pausedByLifecycle.set(false)
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        val audioThread = thread(
            start = true,
            isDaemon = true,
            name = "salsa-dashboard-ambient-audio"
        ) {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            } catch (_: Exception) {}

            val minBufBytes = AudioTrack.getMinBufferSize(
                DashboardAmbientSoundEngine.SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(monoFrames * 4)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(DashboardAmbientSoundEngine.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes * 3)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val monoBuffer = ShortArray(monoFrames)
                val stereoBuffer = ShortArray(monoFrames * 2)
                val synthState = DashboardAmbientSoundEngine.SynthState()
                var wasPaused = false

                while (!stopSignal.get()) {
                    if (pausedByLifecycle.get()) {
                        if (!wasPaused) {
                            wasPaused = true
                            try { track.pause() } catch (_: Exception) {}
                        }
                        try { Thread.sleep(120) } catch (_: InterruptedException) { break }
                        continue
                    } else if (wasPaused) {
                        wasPaused = false
                        synthState.currentGain = 0f
                        try { track.play() } catch (_: Exception) {}
                    }

                    val targetGain = gainRef.get()
                    DashboardAmbientSoundEngine.renderBlock(
                        mode = modeRef.get(),
                        targetAmplitude = targetGain,
                        output = monoBuffer,
                        state = synthState
                    )
                    for (f in 0 until monoFrames) {
                        val s = monoBuffer[f]
                        val idx = f shl 1
                        stereoBuffer[idx] = s
                        stereoBuffer[idx + 1] = s
                    }
                    val written = track.write(stereoBuffer, 0, stereoBuffer.size)
                    if (written < 0) {
                        break
                    }
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                } catch (_: Exception) {}
                try {
                    track?.release()
                } catch (_: Exception) {}
            }
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopSignal.set(true)
            audioThread.interrupt()
        }
    }
}
