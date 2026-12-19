package com.rahat.clovergrid.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Tactile micro-acoustic sound cues synthesized at runtime with pure 16-bit PCM.
 *
 * Zero audio asset files are bundled inside the APK.
 */
enum class SoundEffect {
    /** Warm woody marimba pop tuned for Player X placement. */
    TAP_CELL_X,

    /** Rounded slightly softer marimba/kalimba tone tuned for Player O placement. */
    TAP_CELL_O,

    /** Crisp Pixel-style tactile click for buttons and navigation pills. */
    BUTTON_CLICK,

    /** Bright ascending micro-tick when enabling a setting or chip. */
    TOGGLE_ON,

    /** Soft descending micro-tick when disabling a setting or chip. */
    TOGGLE_OFF,

    /** Joyful major-9th ascending marimba arpeggio played on victory. */
    WIN_ARPEGGIO,

    /** Gentle descending warm bell chime played on defeat against AI. */
    LOSE_CHIME,

    /** Balanced suspended two-note chime played when a match ends in a draw. */
    DRAW_CHIME,

    /** Short downward pitch-swept whoosh played when undoing a move. */
    UNDO_WHOOSH,

    /** Light double-pop played when clearing/resetting the board. */
    RESET_POP,

    /** Muted low wooden thud when tapping an occupied or locked cell. */
    INVALID_THUD,
}

/**
 * Tactile haptic cues safe across Android API 26–37.
 */
enum class HapticPattern {
    CELL_PLACE_X,
    CELL_PLACE_O,
    BUTTON_TAP,
    TOGGLE,
    WIN,
    DRAW,
    LOSE,
    UNDO,
    INVALID,
}

/**
 * Zero-asset pure PCM [AudioTrack] synthesizer and API 26–37 safe haptic feedback manager
 * for **Clover Grid**.
 *
 * All PCM buffers are synthesized mathematically and cached on demand, then streamed on a
 * single daemon worker thread so UI taps remain ultra-responsive and never block composition.
 */
class FeedbackManager(context: Context? = null) {

    @Volatile
    var soundEnabled: Boolean = true

    /** Normalized master audio volume in `[0f, 1f]`. */
    @Volatile
    var soundVolume: Float = 0.72f
        set(value) {
            field = if (value.isFinite()) value.coerceIn(0f, 1f) else 0.72f
        }

    @Volatile
    var hapticsEnabled: Boolean = true

    /** Normalized haptic intensity scalar in `[0f, 1f]`. */
    @Volatile
    var hapticsIntensity: Float = 0.75f
        set(value) {
            field = if (value.isFinite()) value.coerceIn(0f, 1f) else 0.75f
        }

    @Volatile
    private var released: Boolean = false

    private val appContext: Context? = context?.applicationContext
    private val pcmCache = ConcurrentHashMap<SoundEffect, ShortArray>()
    private val executor: ExecutorService = ThreadPoolExecutor(
        1,
        1,
        0L,
        TimeUnit.MILLISECONDS,
        LinkedBlockingQueue<Runnable>(4),
        { runnable ->
            Thread(runnable, "CloverGrid-Audio").apply {
                isDaemon = true
                priority = Thread.NORM_PRIORITY + 1
            }
        },
        ThreadPoolExecutor.DiscardOldestPolicy(),
    )

    private val vibrator: Vibrator? by lazy { resolveVibrator(appContext) }

    /**
     * Triggers a synthesized PCM sound effect asynchronously.
     *
     * Safely no-ops if sound is disabled, volume is zero, or [release] has been called.
     */
    fun playSound(effect: SoundEffect) {
        if (released || !soundEnabled || soundVolume <= 0.005f) return
        val volumeSnapshot = soundVolume
        try {
            executor.execute {
                if (released || Thread.currentThread().isInterrupted) return@execute
                try {
                    val samples = pcmCache.getOrPut(effect) { synthesize(effect) }
                    playPcm(samples, volumeSnapshot)
                } catch (_: Throwable) {
                    // Gracefully ignore audio hardware/focus issues on constrained devices or tests.
                }
            }
        } catch (_: RejectedExecutionException) {
            // Safely ignore sounds queued concurrently with release().
        } catch (_: Throwable) {
            // Never allow audio scheduling to crash the app.
        }
    }

    /**
     * Triggers a safe haptic feedback pulse using the provided [view] when available,
     * with an automatic fallback to [Vibrator] waveform synthesis on API 26–37.
     */
    fun performHaptic(pattern: HapticPattern, view: View? = null) {
        if (released || !hapticsEnabled || hapticsIntensity <= 0.01f) return
        try {
            if (tryVibrateWaveform(pattern)) {
                return
            }
            if (view != null) {
                val constant = resolveHapticConstant(pattern)
                view.performHapticFeedback(
                    constant,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING,
                )
            }
        } catch (_: Throwable) {
            // Never crash on devices lacking haptic actuators or permission.
        }
    }

    /** Convenience helper to play both a sound cue and matching haptic pattern together. */
    fun playFeedback(
        sound: SoundEffect,
        haptic: HapticPattern,
        view: View? = null,
    ) {
        playSound(sound)
        performHaptic(haptic, view)
    }

    /** Releases the background audio thread and drops cached PCM buffers. */
    fun release() {
        released = true
        runCatching { pcmCache.clear() }
        runCatching { executor.shutdownNow() }
    }

    private fun playPcm(samples: ShortArray, volume: Float) {
        if (released || samples.isEmpty()) return
        val byteSize = samples.size * 2
        if (byteSize <= 0) return

        val minBufferSize = try {
            AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
        } catch (_: Throwable) {
            return
        }
        if (minBufferSize <= 0) return
        val bufferSize = maxOf(byteSize, minBufferSize)

        var track: AudioTrack? = null
        try {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val format = AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) return

            val written = track.write(samples, 0, samples.size)
            if (written <= 0) return

            track.setVolume(volume.coerceIn(0f, 1f))
            track.play()

            val durationMs = ((samples.size.toDouble() / SAMPLE_RATE) * 1000.0)
                .toLong()
                .coerceIn(0L, 900L)
            val waitUntil = System.currentTimeMillis() + durationMs + 30L
            while (!released && !Thread.currentThread().isInterrupted) {
                val remaining = waitUntil - System.currentTimeMillis()
                if (remaining <= 0L) break
                try {
                    Thread.sleep(remaining.coerceAtMost(40L))
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                }
            }
        } catch (_: Throwable) {
            // Gracefully ignore AudioTrack failures on budget devices/emulators.
        } finally {
            track?.let {
                runCatching { it.stop() }
                runCatching { it.release() }
            }
        }
    }

    private fun tryVibrateWaveform(pattern: HapticPattern): Boolean {
        return runCatching {
            val vib = vibrator ?: return@runCatching false
            if (!vib.hasVibrator()) return@runCatching false

            val intensity = hapticsIntensity.coerceIn(0f, 1f)
            val hasAmplitude = runCatching { vib.hasAmplitudeControl() }.getOrDefault(false)

            val effect = when (pattern) {
                HapticPattern.CELL_PLACE_X ->
                    createOneShot(18L, scaleAmplitude(145, intensity), hasAmplitude)
                HapticPattern.CELL_PLACE_O ->
                    createOneShot(22L, scaleAmplitude(120, intensity), hasAmplitude)
                HapticPattern.BUTTON_TAP ->
                    createOneShot(12L, scaleAmplitude(95, intensity), hasAmplitude)
                HapticPattern.TOGGLE ->
                    createOneShot(14L, scaleAmplitude(115, intensity), hasAmplitude)
                HapticPattern.UNDO ->
                    createWaveform(
                        timings = longArrayOf(0, 14, 24, 10),
                        amplitudes = intArrayOf(
                            0,
                            scaleAmplitude(120, intensity),
                            0,
                            scaleAmplitude(65, intensity),
                        ),
                        hasAmplitude = hasAmplitude,
                    )
                HapticPattern.INVALID ->
                    createWaveform(
                        timings = longArrayOf(0, 26, 32, 26),
                        amplitudes = intArrayOf(
                            0,
                            scaleAmplitude(170, intensity),
                            0,
                            scaleAmplitude(120, intensity),
                        ),
                        hasAmplitude = hasAmplitude,
                    )
                HapticPattern.DRAW ->
                    createWaveform(
                        timings = longArrayOf(0, 24, 65, 28),
                        amplitudes = intArrayOf(
                            0,
                            scaleAmplitude(110, intensity),
                            0,
                            scaleAmplitude(110, intensity),
                        ),
                        hasAmplitude = hasAmplitude,
                    )
                HapticPattern.LOSE ->
                    createWaveform(
                        timings = longArrayOf(0, 35, 55, 55),
                        amplitudes = intArrayOf(
                            0,
                            scaleAmplitude(130, intensity),
                            0,
                            scaleAmplitude(85, intensity),
                        ),
                        hasAmplitude = hasAmplitude,
                    )
                HapticPattern.WIN ->
                    createWaveform(
                        timings = longArrayOf(0, 24, 42, 26, 40, 48),
                        amplitudes = intArrayOf(
                            0,
                            scaleAmplitude(140, intensity),
                            0,
                            scaleAmplitude(185, intensity),
                            0,
                            scaleAmplitude(235, intensity),
                        ),
                        hasAmplitude = hasAmplitude,
                    )
            } ?: return@runCatching false

            vib.vibrate(effect)
            true
        }.getOrDefault(false)
    }

    private fun createOneShot(
        durationMs: Long,
        amplitude: Int,
        hasAmplitude: Boolean,
    ): VibrationEffect? = runCatching {
        val safeDuration = durationMs.coerceAtLeast(1L)
        if (hasAmplitude) {
            VibrationEffect.createOneShot(safeDuration, amplitude.coerceIn(1, 255))
        } else {
            VibrationEffect.createOneShot(safeDuration, VibrationEffect.DEFAULT_AMPLITUDE)
        }
    }.getOrNull()

    private fun createWaveform(
        timings: LongArray,
        amplitudes: IntArray,
        hasAmplitude: Boolean,
    ): VibrationEffect? = runCatching {
        if (hasAmplitude && timings.size == amplitudes.size) {
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        } else {
            VibrationEffect.createWaveform(timings, -1)
        }
    }.getOrNull()

    private fun scaleAmplitude(base: Int, intensity: Float): Int =
        (base * intensity).toInt().coerceIn(1, 255)

    private fun resolveHapticConstant(pattern: HapticPattern): Int = when (pattern) {
        HapticPattern.CELL_PLACE_X,
        HapticPattern.CELL_PLACE_O,
        -> HapticFeedbackConstants.KEYBOARD_TAP

        HapticPattern.BUTTON_TAP -> HapticFeedbackConstants.VIRTUAL_KEY
        HapticPattern.TOGGLE -> HapticFeedbackConstants.CLOCK_TICK
        HapticPattern.UNDO -> HapticFeedbackConstants.CLOCK_TICK
        HapticPattern.WIN -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }

        HapticPattern.INVALID -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }

        HapticPattern.DRAW,
        HapticPattern.LOSE,
        -> HapticFeedbackConstants.VIRTUAL_KEY
    }

    private fun resolveVibrator(context: Context?): Vibrator? {
        if (context == null) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    // -------------------------------------------------------------------------
    // Pure PCM Waveform Synthesizer
    // -------------------------------------------------------------------------

    private fun synthesize(effect: SoundEffect): ShortArray = when (effect) {
        SoundEffect.TAP_CELL_X -> synthesizeMarimbaNote(
            frequencyHz = 523.25, // C5
            durationMs = 115,
            overtoneRatio = 3.99, // Classic marimba bar harmonic (~2 octaves)
            overtoneGain = 0.24,
            decayRate = 30.0,
            gain = 0.72,
        )

        SoundEffect.TAP_CELL_O -> synthesizeMarimbaNote(
            frequencyHz = 392.00, // G4
            durationMs = 125,
            overtoneRatio = 3.00, // Warm woody kalimba/hollow pop harmonic
            overtoneGain = 0.18,
            decayRate = 26.0,
            gain = 0.70,
        )

        SoundEffect.BUTTON_CLICK -> synthesizePitchPop(
            startHz = 960.0,
            endHz = 540.0,
            durationMs = 34,
            decayRate = 110.0,
            gain = 0.42,
        )

        SoundEffect.TOGGLE_ON -> synthesizePitchPop(
            startHz = 520.0,
            endHz = 780.0,
            durationMs = 52,
            decayRate = 65.0,
            gain = 0.48,
        )

        SoundEffect.TOGGLE_OFF -> synthesizePitchPop(
            startHz = 700.0,
            endHz = 440.0,
            durationMs = 52,
            decayRate = 65.0,
            gain = 0.44,
        )

        SoundEffect.UNDO_WHOOSH -> synthesizePitchPop(
            startHz = 620.0,
            endHz = 240.0,
            durationMs = 120,
            decayRate = 28.0,
            gain = 0.46,
        )

        SoundEffect.RESET_POP -> mixNotes(
            totalDurationMs = 155,
            notes = listOf(
                ScheduledNote(0, 440.0, 75, 0.20, 48.0, 0.50),
                ScheduledNote(60, 587.33, 90, 0.22, 42.0, 0.56),
            ),
        )

        SoundEffect.INVALID_THUD -> synthesizePitchPop(
            startHz = 185.0,
            endHz = 118.0,
            durationMs = 95,
            decayRate = 38.0,
            gain = 0.58,
        )

        SoundEffect.DRAW_CHIME -> mixNotes(
            totalDurationMs = 460,
            notes = listOf(
                ScheduledNote(0, 523.25, 220, 0.16, 12.0, 0.48),   // C5
                ScheduledNote(120, 392.00, 300, 0.14, 9.5, 0.44),  // G4
            ),
        )

        SoundEffect.LOSE_CHIME -> mixNotes(
            totalDurationMs = 560,
            notes = listOf(
                ScheduledNote(0, 392.00, 220, 0.14, 11.0, 0.46),   // G4
                ScheduledNote(135, 329.63, 240, 0.12, 10.0, 0.44), // E4
                ScheduledNote(270, 261.63, 280, 0.12, 8.5, 0.46),  // C4
            ),
        )

        SoundEffect.WIN_ARPEGGIO -> mixNotes(
            totalDurationMs = 760,
            notes = listOf(
                ScheduledNote(0, 523.25, 220, 0.22, 13.0, 0.52),    // C5
                ScheduledNote(75, 659.25, 240, 0.22, 12.0, 0.54),   // E5
                ScheduledNote(150, 783.99, 280, 0.20, 10.5, 0.56),  // G5
                ScheduledNote(225, 987.77, 320, 0.18, 9.0, 0.50),   // B5
                ScheduledNote(300, 1046.50, 440, 0.16, 7.0, 0.60),  // C6
            ),
        )
    }

    private data class ScheduledNote(
        val offsetMs: Int,
        val frequencyHz: Double,
        val durationMs: Int,
        val overtoneGain: Double,
        val decayRate: Double,
        val gain: Double,
    )

    private fun synthesizeMarimbaNote(
        frequencyHz: Double,
        durationMs: Int,
        overtoneRatio: Double,
        overtoneGain: Double,
        decayRate: Double,
        gain: Double,
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = attack * exp(-decayRate * t)
            val fundamental = sin(2.0 * PI * frequencyHz * t)
            val overtone = sin(2.0 * PI * (frequencyHz * overtoneRatio) * t) * exp(-decayRate * 2.2 * t)
            val sample = (fundamental + overtone * overtoneGain) * env * gain
            out[i] = floatToPcm16(sample)
        }
        return out
    }

    private fun synthesizePitchPop(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        decayRate: Double,
        gain: Double,
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(sampleCount)
        val attackSamples = (SAMPLE_RATE * 0.002).toInt().coerceAtLeast(1)
        var phase = 0.0

        for (i in 0 until sampleCount) {
            val progress = i.toDouble() / sampleCount.coerceAtLeast(1)
            val t = i.toDouble() / SAMPLE_RATE
            // Exponential pitch glide feels crisp and organic like a wooden tap or bubble pop.
            val freq = startHz * (endHz / startHz).pow(progress)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = attack * exp(-decayRate * t)
            val sample = sin(phase) * env * gain
            out[i] = floatToPcm16(sample)
        }
        return out
    }

    private fun mixNotes(
        totalDurationMs: Int,
        notes: List<ScheduledNote>,
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * totalDurationMs) / 1000
        val buffer = DoubleArray(totalSamples)

        for (note in notes) {
            val startIndex = (SAMPLE_RATE * note.offsetMs) / 1000
            val noteSamples = (SAMPLE_RATE * note.durationMs) / 1000
            val attackSamples = (SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)

            for (j in 0 until noteSamples) {
                val targetIndex = startIndex + j
                if (targetIndex >= totalSamples) break
                val t = j.toDouble() / SAMPLE_RATE
                val attack = if (j < attackSamples) j.toDouble() / attackSamples else 1.0
                val env = attack * exp(-note.decayRate * t)
                val body = sin(2.0 * PI * note.frequencyHz * t)
                val shimmer = sin(2.0 * PI * note.frequencyHz * 2.0 * t) * exp(-note.decayRate * 1.8 * t)
                buffer[targetIndex] += (body + shimmer * note.overtoneGain) * env * note.gain
            }
        }

        // Soft normalize only if peak exceeds 0.96 to preserve warmth without clipping.
        var maxPeak = 0.0
        for (value in buffer) {
            val abs = kotlin.math.abs(value)
            if (abs > maxPeak) maxPeak = abs
        }
        val scaler = if (maxPeak > 0.96) 0.96 / maxPeak else 1.0

        return ShortArray(totalSamples) { idx ->
            floatToPcm16(buffer[idx] * scaler)
        }
    }

    private fun floatToPcm16(sample: Double): Short =
        (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()

    companion object {
        private const val SAMPLE_RATE: Int = 44_100
    }
}
