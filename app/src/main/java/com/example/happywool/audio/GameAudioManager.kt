package com.example.happywool.audio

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
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Offline-synthesized cozy craft-room sound effects & acoustic chord ambience.
 * All tones use soft harmonic envelopes (warm kalimba/marimba feel) guarded safely
 * so headless JVM/Robolectric tests never fail.
 */
class GameAudioManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050
    private var musicJob: Job? = null
    private val activeSfxTracks = AtomicInteger(0)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var spoolClickSoundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopMusic()
        }

    @Volatile
    var hapticsEnabled: Boolean = true

    fun playTap() {
        playTone(freqs = listOf(520.0), durationsMs = listOf(46), volume = 0.16)
        vibrate(durationMs = 12L, amplitude = 50)
    }

    /**
     * Backward-compatible wooden pickup clack for generic slot actions (e.g., shuffle).
     */
    fun playStore() {
        playSlotFill(slotIndex = 0, capacity = 6)
    }

    /**
     * Cozy carved-wood spool settle sound that climbs a warm pentatonic scale
     * as holding-rail slots fill up, plus a gentle warning pulse on the final slot.
     */
    fun playSlotFill(slotIndex: Int, capacity: Int) {
        val safeCap = capacity.coerceAtLeast(1)
        val isLastSlot = slotIndex >= safeCap - 1
        if (soundEnabled && spoolClickSoundEnabled) {
            val scale = listOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)
            val note = scale[slotIndex.coerceIn(0, scale.lastIndex)]
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = note * 0.85, startSec = 0.0, durationSec = 0.055, gain = 0.16),
                    PluckNote(freq = note, startSec = 0.032, durationSec = 0.19, gain = 0.24, overtoneMix = 0.22)
                ),
                totalDurationMs = 260
            )
            if (isLastSlot) {
                playWarmPluckSequence(
                    notes = listOf(
                        PluckNote(freq = 220.0, startSec = 0.08, durationSec = 0.22, gain = 0.18, overtoneMix = 0.10)
                    ),
                    totalDurationMs = 310
                )
            }
        }
        vibrate(
            durationMs = if (isLastSlot) 28L else 18L,
            amplitude = if (isLastSlot) 105 else 65
        )
    }

    fun playSpoolPreviewClack() {
        if (spoolClickSoundEnabled) {
            playToneBypassSfx(freqs = listOf(340.0, 240.0), durationsMs = listOf(42, 52), volume = 0.22)
        }
    }

    /**
     * Warm kalimba chord chime for triple-matching yarn spools, rising gently with combo/progress.
     */
    fun playMatch(stepIndex: Int = 0) {
        if (soundEnabled) {
            val pitchShift = 1.0 + (stepIndex.coerceIn(0, 6) * 0.035)
            val base = listOf(523.25, 659.25, 783.99, 1046.5)
            playWarmPluckSequence(
                notes = base.mapIndexed { idx, freq ->
                    PluckNote(
                        freq = freq * pitchShift,
                        startSec = idx * 0.055,
                        durationSec = 0.34 + idx * 0.05,
                        gain = 0.20,
                        overtoneMix = 0.28
                    )
                },
                totalDurationMs = 640
            )
        }
        vibrate(durationMs = 36L, amplitude = 120)
    }

    /**
     * Soft linen-unwrap rustle & tiny bell sparkle when a mystery spool reveals its color.
     */
    fun playMysteryReveal() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val durationMs = 190
                val totalSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(totalSamples)
                val rng = Random(9187)
                var filtered = 0.0
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val p = i.toDouble() / totalSamples
                    val raw = rng.nextDouble(-1.0, 1.0)
                    filtered = filtered * 0.68 + raw * 0.32
                    val puffEnv = sin(PI * (p * 1.4).coerceAtMost(1.0)).coerceAtLeast(0.0) * exp(-p * 3.5)
                    val bell = sin(2.0 * PI * 987.77 * t) * exp(-p * 7.5) * 0.14 +
                        sin(2.0 * PI * 1318.51 * t) * exp(-p * 9.0) * 0.09
                    val sample = (filtered * puffEnv * 0.16 + bell).coerceIn(-0.9, 0.9)
                    buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmBuffer(buffer, durationMs)
            }
        }
    }

    fun playUnwind() {
        playTone(freqs = listOf(620.0, 740.0, 880.0), durationsMs = listOf(55, 55, 75), volume = 0.14)
    }

    /**
     * Subtle delicate scissor thread-snip when three yarn spools match.
     */
    fun playThreadSnip() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val durationMs = 72
                val totalSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(totalSamples)
                val rng = Random(7331)
                var prevNoise = 0.0
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val progress = i.toDouble() / totalSamples
                    val raw = rng.nextDouble(-1.0, 1.0)
                    val hiPass = (raw - prevNoise) * 0.55
                    prevNoise = raw
                    val noiseEnv = exp(-progress * 11.5) * (progress * 38.0).coerceAtMost(1.0)
                    val blade = (sin(2.0 * PI * 3150.0 * t) * 0.45 + sin(2.0 * PI * 4420.0 * t) * 0.30) *
                        exp(-progress * 26.0)
                    val sample = (hiPass * noiseEnv * 0.24 + blade * 0.14).coerceIn(-0.95, 0.95)
                    buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmBuffer(buffer, durationMs)
            }
        }
    }

    /**
     * Soft rhythmic woolen stitch & fabric pull while thread travels onto the canvas.
     */
    fun playWoolStitch() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val durationMs = 460
                val totalSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(totalSamples)
                val rng = Random(4209)
                var filtered = 0.0
                val stitchTimes = listOf(0.04, 0.14, 0.25, 0.35)
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val raw = rng.nextDouble(-1.0, 1.0)
                    filtered = filtered * 0.78 + raw * 0.22
                    var stitchEnv = 0.0
                    var pluck = 0.0
                    stitchTimes.forEachIndexed { idx, st ->
                        val dt = t - st
                        if (dt in 0.0..0.075) {
                            val localP = dt / 0.075
                            val swell = sin(PI * localP).coerceAtLeast(0.0)
                            stitchEnv += swell * (0.65 + idx * 0.10)
                            val freq = 340.0 + idx * 55.0
                            pluck += sin(2.0 * PI * freq * dt) * exp(-localP * 6.5) * 0.06
                        }
                    }
                    val sample = (filtered * stitchEnv * 0.26 + pluck).coerceIn(-0.9, 0.9)
                    buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmBuffer(buffer, durationMs)
            }
        }
    }

    /**
     * Warm wooden needle-settle fifth chime when a knitted region finishes filling.
     */
    fun playFillComplete() {
        if (!soundEnabled) return
        playWarmPluckSequence(
            notes = listOf(
                PluckNote(freq = 659.25, startSec = 0.0, durationSec = 0.28, gain = 0.16, overtoneMix = 0.25),
                PluckNote(freq = 987.77, startSec = 0.065, durationSec = 0.36, gain = 0.17, overtoneMix = 0.30)
            ),
            totalDurationMs = 460
        )
    }

    /**
     * Lush cozy major-9th harp/kalimba victory fanfare with soft sparkling shimmer tail.
     */
    fun playVictory() {
        if (soundEnabled) {
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = 523.25, startSec = 0.00, durationSec = 0.42, gain = 0.20, overtoneMix = 0.26), // C5
                    PluckNote(freq = 659.25, startSec = 0.09, durationSec = 0.46, gain = 0.20, overtoneMix = 0.26), // E5
                    PluckNote(freq = 783.99, startSec = 0.18, durationSec = 0.50, gain = 0.21, overtoneMix = 0.28), // G5
                    PluckNote(freq = 987.77, startSec = 0.28, durationSec = 0.54, gain = 0.19, overtoneMix = 0.30), // B5
                    PluckNote(freq = 1046.50, startSec = 0.39, durationSec = 0.72, gain = 0.24, overtoneMix = 0.32), // C6
                    PluckNote(freq = 1174.66, startSec = 0.44, durationSec = 0.72, gain = 0.14, overtoneMix = 0.35), // D6
                    PluckNote(freq = 1567.98, startSec = 0.54, durationSec = 0.80, gain = 0.15, overtoneMix = 0.38)  // G6
                ),
                totalDurationMs = 1420
            )
        }
        vibratePattern(longArrayOf(0, 38, 42, 58, 40, 88, 35, 65))
    }

    /**
     * Warm low muffled wooden thud when holding rail is full or move is invalid.
     */
    fun playError() {
        playTone(freqs = listOf(210.0, 165.0), durationsMs = listOf(68, 105), volume = 0.21)
        vibrate(durationMs = 50L, amplitude = 135)
    }

    /**
     * Crisp rounded marimba pop for primary buttons (Play, Daily, Next Level, Levels, Gallery).
     */
    fun playButtonClick() {
        if (soundEnabled) {
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = 392.00, startSec = 0.0, durationSec = 0.11, gain = 0.18, overtoneMix = 0.18),
                    PluckNote(freq = 523.25, startSec = 0.032, durationSec = 0.14, gain = 0.16, overtoneMix = 0.22)
                ),
                totalDurationMs = 190
            )
        }
        vibrate(durationMs = 16L, amplitude = 62)
    }

    /**
     * Soft airy felt-brush chime when navigating between Home, Gallery, and Game screens.
     */
    fun playScreenTransition() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val durationMs = 170
                val totalSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(totalSamples)
                val rng = Random(3105)
                var filtered = 0.0
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    val p = i.toDouble() / totalSamples
                    val raw = rng.nextDouble(-1.0, 1.0)
                    filtered = filtered * 0.72 + raw * 0.28
                    val env = sin(PI * p).coerceAtLeast(0.0)
                    val glide = sin(2.0 * PI * (330.0 + p * 220.0) * t) * 0.06 * env
                    val sample = (filtered * env * 0.12 + glide).coerceIn(-0.9, 0.9)
                    buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmBuffer(buffer, durationMs)
            }
        }
    }

    /**
     * Distinct high/low wooden knit-switch click for Settings and HUD toggles.
     */
    fun playToggle(enabled: Boolean) {
        if (enabled) {
            playToneBypassSfx(freqs = listOf(440.0, 587.33), durationsMs = listOf(38, 56), volume = 0.17)
        } else {
            playToneBypassSfx(freqs = listOf(440.0, 329.63), durationsMs = listOf(38, 56), volume = 0.14)
        }
        vibrate(durationMs = 14L, amplitude = if (enabled) 68 else 45)
    }

    /**
     * Ascending golden harp shimmer scaled by combo streak multiplier (2x..5x).
     */
    fun playComboBonus(multiplier: Int) {
        if (!soundEnabled) return
        val m = multiplier.coerceIn(2, 5)
        val scale = listOf(587.33, 659.25, 783.99, 880.00, 1046.50, 1174.66, 1318.51, 1567.98)
        val notes = (0 until (2 + m).coerceAtMost(scale.size)).map { idx ->
            PluckNote(
                freq = scale[idx],
                startSec = idx * 0.048,
                durationSec = 0.30,
                gain = 0.16 + m * 0.01,
                overtoneMix = 0.34
            )
        }
        playWarmPluckSequence(notes = notes, totalDurationMs = 560)
    }

    /**
     * Tiny cozy bubbly chime that accompanies floating knitted hearts popping on match.
     */
    fun playHeartPop() {
        if (!soundEnabled) return
        playWarmPluckSequence(
            notes = listOf(
                PluckNote(freq = 783.99, startSec = 0.08, durationSec = 0.14, gain = 0.11, overtoneMix = 0.30),
                PluckNote(freq = 1174.66, startSec = 0.14, durationSec = 0.18, gain = 0.09, overtoneMix = 0.36)
            ),
            totalDurationMs = 340
        )
    }

    /**
     * Soft descending reverse wood-flute sound for Undo booster.
     */
    fun playUndo() {
        if (soundEnabled) {
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = 659.25, startSec = 0.00, durationSec = 0.11, gain = 0.16, overtoneMix = 0.14),
                    PluckNote(freq = 523.25, startSec = 0.055, durationSec = 0.12, gain = 0.16, overtoneMix = 0.14),
                    PluckNote(freq = 392.00, startSec = 0.11, durationSec = 0.18, gain = 0.17, overtoneMix = 0.12)
                ),
                totalDurationMs = 310
            )
        }
        vibrate(durationMs = 20L, amplitude = 75)
    }

    /**
     * Sparkling twinkling harp triad for Hint booster.
     */
    fun playHint() {
        if (soundEnabled) {
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = 880.00, startSec = 0.00, durationSec = 0.24, gain = 0.16, overtoneMix = 0.36),
                    PluckNote(freq = 1108.73, startSec = 0.055, durationSec = 0.28, gain = 0.15, overtoneMix = 0.38),
                    PluckNote(freq = 1318.51, startSec = 0.11, durationSec = 0.36, gain = 0.17, overtoneMix = 0.42)
                ),
                totalDurationMs = 500
            )
        }
        vibrate(durationMs = 22L, amplitude = 80)
    }

    /**
     * Playful cascading bamboo/wood-bead rattle for Shuffle booster.
     */
    fun playShuffle() {
        if (soundEnabled) {
            val beadFreqs = listOf(349.23, 493.88, 392.00, 587.33, 440.00, 659.25)
            playWarmPluckSequence(
                notes = beadFreqs.mapIndexed { idx, freq ->
                    PluckNote(
                        freq = freq,
                        startSec = idx * 0.036,
                        durationSec = 0.09,
                        gain = 0.17,
                        overtoneMix = 0.26
                    )
                },
                totalDurationMs = 340
            )
        }
        vibratePattern(longArrayOf(0, 14, 22, 16, 22, 18))
    }

    /**
     * Fresh ascending woody reset chime when restarting a level.
     */
    fun playRestart() {
        if (soundEnabled) {
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = 329.63, startSec = 0.00, durationSec = 0.10, gain = 0.17, overtoneMix = 0.18),
                    PluckNote(freq = 440.00, startSec = 0.05, durationSec = 0.11, gain = 0.17, overtoneMix = 0.22),
                    PluckNote(freq = 587.33, startSec = 0.10, durationSec = 0.20, gain = 0.19, overtoneMix = 0.25)
                ),
                totalDurationMs = 320
            )
        }
        vibrate(durationMs = 18L, amplitude = 75)
    }

    /**
     * Bright brass-kalimba coin cascade for bonus coin claims and daily rewards.
     */
    fun playCoinReward() {
        if (soundEnabled) {
            val coins = listOf(987.77, 1318.51, 1567.98, 1975.53)
            playWarmPluckSequence(
                notes = coins.mapIndexed { idx, freq ->
                    PluckNote(
                        freq = freq,
                        startSec = idx * 0.06,
                        durationSec = 0.26,
                        gain = 0.15,
                        overtoneMix = 0.40
                    )
                },
                totalDurationMs = 520
            )
        }
        vibratePattern(longArrayOf(0, 20, 35, 28))
    }

    /**
     * Subtle soft pocket-watch wood tick for the final 10 seconds of a timed level.
     */
    fun playTimerTick() {
        if (!soundEnabled) return
        playTone(freqs = listOf(720.0), durationsMs = listOf(28), volume = 0.09)
    }

    /**
     * Gentle warm descending minor lullaby pluck when all slots fill or time runs out.
     */
    fun playLevelFail() {
        if (soundEnabled) {
            playWarmPluckSequence(
                notes = listOf(
                    PluckNote(freq = 392.00, startSec = 0.00, durationSec = 0.22, gain = 0.19, overtoneMix = 0.14),
                    PluckNote(freq = 349.23, startSec = 0.13, durationSec = 0.24, gain = 0.19, overtoneMix = 0.12),
                    PluckNote(freq = 293.66, startSec = 0.26, durationSec = 0.30, gain = 0.20, overtoneMix = 0.10),
                    PluckNote(freq = 220.00, startSec = 0.40, durationSec = 0.46, gain = 0.22, overtoneMix = 0.08)
                ),
                totalDurationMs = 900
            )
        }
        vibratePattern(longArrayOf(0, 45, 50, 75))
    }

    fun startMusicLoop() {
        if (!musicEnabled || musicJob?.isActive == true) return
        // Soft acoustic warm chord progression (Cmaj7 -> Am7 -> Fmaj7 -> G6)
        val chords = listOf(
            listOf(261.63, 329.63, 392.00, 493.88),
            listOf(220.00, 261.63, 329.63, 392.00),
            listOf(174.61, 220.00, 261.63, 329.63),
            listOf(196.00, 246.94, 293.66, 329.63),
        )
        musicJob = scope.launch {
            runCatching {
                val chordDurationSec = 2.6
                val samplesPerChord = (sampleRate * chordDurationSec).toInt()
                var chordIdx = 0
                while (isActive && musicEnabled) {
                    val notes = chords[chordIdx % chords.size]
                    val buffer = ShortArray(samplesPerChord)
                    for (i in 0 until samplesPerChord) {
                        val t = i.toDouble() / sampleRate
                        val env = sin(PI * i.toDouble() / samplesPerChord).coerceAtLeast(0.0)
                        var sum = 0.0
                        notes.forEachIndexed { nIdx, freq ->
                            val offset = nIdx * 0.14
                            if (t >= offset) {
                                val nt = t - offset
                                sum += sin(2.0 * PI * freq * nt) * exp(-nt * 0.55)
                            }
                        }
                        val sample = (sum / notes.size) * env * 0.055
                        buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(buffer.size * 2)
                        .build()
                    try {
                        track.write(buffer, 0, buffer.size)
                        track.play()
                        delay((chordDurationSec * 1000).toLong())
                    } finally {
                        runCatching { track.stop() }
                        runCatching { track.release() }
                    }
                    chordIdx++
                }
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private data class PluckNote(
        val freq: Double,
        val startSec: Double,
        val durationSec: Double,
        val gain: Double,
        val overtoneMix: Double = 0.20
    )

    private fun playWarmPluckSequence(notes: List<PluckNote>, totalDurationMs: Int) {
        scope.launch {
            runCatching {
                val totalSamples = (sampleRate * totalDurationMs) / 1000
                if (totalSamples <= 0) return@runCatching
                val mix = DoubleArray(totalSamples)
                for (note in notes) {
                    val startIdx = (note.startSec * sampleRate).toInt().coerceAtLeast(0)
                    val len = (note.durationSec * sampleRate).toInt().coerceAtLeast(1)
                    val endIdx = (startIdx + len).coerceAtMost(totalSamples)
                    for (i in startIdx until endIdx) {
                        val dt = (i - startIdx).toDouble() / sampleRate
                        val p = (i - startIdx).toDouble() / len
                        val attack = (dt / 0.008).coerceAtMost(1.0)
                        val decay = exp(-p * 4.4)
                        val fundamental = sin(2.0 * PI * note.freq * dt)
                        val harmonic = sin(2.0 * PI * note.freq * 2.0 * dt) * exp(-p * 7.0) * note.overtoneMix
                        val shimmer = sin(2.0 * PI * note.freq * 3.0 * dt) * exp(-p * 11.0) * (note.overtoneMix * 0.28)
                        mix[i] += (fundamental + harmonic + shimmer) * attack * decay * note.gain
                    }
                }
                val buffer = ShortArray(totalSamples) { idx ->
                    (mix[idx].coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmBuffer(buffer, totalDurationMs)
            }
        }
    }

    private fun playTone(freqs: List<Double>, durationsMs: List<Int>, volume: Double) {
        if (!soundEnabled) return
        playToneBypassSfx(freqs, durationsMs, volume)
    }

    private fun playToneBypassSfx(freqs: List<Double>, durationsMs: List<Int>, volume: Double) {
        scope.launch {
            runCatching {
                val totalSamples = durationsMs.sumOf { (sampleRate * it) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0
                freqs.forEachIndexed { idx, freq ->
                    val len = (sampleRate * durationsMs.getOrElse(idx) { 60 }) / 1000
                    for (i in 0 until len) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / len.coerceAtLeast(1)
                        val env = exp(-progress * 3.8) * (progress * 18.0).coerceAtMost(1.0)
                        val sample = sin(2.0 * PI * freq * t) * env * volume
                        buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += len
                }
                playPcmBuffer(buffer, durationsMs.sum())
            }
        }
    }

    private fun playPcmBuffer(buffer: ShortArray, durationMs: Int) {
        if (activeSfxTracks.incrementAndGet() > 6) {
            activeSfxTracks.decrementAndGet()
            return
        }
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(buffer.size * 2)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 120L)
        } finally {
            runCatching { track?.stop() }
            runCatching { track?.release() }
            activeSfxTracks.decrementAndGet()
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrator(): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!hapticsEnabled) return
        runCatching {
            val v = vibrator() ?: return@runCatching
            if (!v.hasVibrator()) return@runCatching
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    private fun vibratePattern(pattern: LongArray) {
        if (!hapticsEnabled) return
        runCatching {
            val v = vibrator() ?: return@runCatching
            if (!v.hasVibrator()) return@runCatching
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(pattern, -1)
            }
        }
    }
}
