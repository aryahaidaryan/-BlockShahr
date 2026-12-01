package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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
import kotlin.math.tanh

class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var sfxVolume: Float = 0.85f
    @Volatile var musicVolume: Float = 0.45f

    fun updateSettings(
        sfxEnabled: Boolean,
        musicEnabled: Boolean,
        sfxVolume: Float,
        musicVolume: Float,
    ) {
        this.sfxEnabled = sfxEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)
        this.musicVolume = musicVolume.coerceIn(0f, 1f)
        if (this.musicEnabled != musicEnabled) {
            this.musicEnabled = musicEnabled
            if (musicEnabled) {
                startMusicLoop()
            } else {
                stopMusicLoop()
            }
        }
    }

    /**
     * Continuous zero-gap MODE_STREAM polyphonic puzzle soundtrack (~122 BPM):
     * combines a warm bouncy bass, soft kick/hi-hat groove, mellow electric-piano chords,
     * and an upbeat uplifting pluck melody across a 64-step (4-bar) A/B progression.
     */
    fun startMusicLoop() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val stepDurationSec = 60.0 / 122.0 / 2.0 // Eighth-note step (~245.9 ms)
                val samplesPerStep = (sampleRate * stepDurationSec).toInt()
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(samplesPerStep * 4)

                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                // 32-step (4 bars of 8 eighth-notes): Am -> F -> C -> G, then Am -> F -> Dm7 -> E7/G
                val bassNotes = doubleArrayOf(
                    // Bar 1 (Am)
                    110.0, 0.0, 110.0, 220.0, 110.0, 0.0, 164.81, 196.0,
                    // Bar 2 (F)
                    87.31, 0.0, 87.31, 174.61, 87.31, 0.0, 130.81, 164.81,
                    // Bar 3 (C)
                    130.81, 0.0, 130.81, 261.63, 130.81, 0.0, 196.0, 220.0,
                    // Bar 4 (G)
                    98.0, 0.0, 98.0, 196.0, 98.0, 146.83, 196.0, 146.83,
                )

                // Upbeat catchy lead melody (section A & section B alternate every 32 steps)
                val leadA = doubleArrayOf(
                    440.0, 0.0, 523.25, 587.33, 659.25, 0.0, 523.25, 440.0,
                    349.23, 0.0, 440.0, 523.25, 587.33, 523.25, 440.0, 0.0,
                    523.25, 0.0, 659.25, 783.99, 659.25, 587.33, 523.25, 0.0,
                    587.33, 0.0, 493.88, 392.0, 440.0, 493.88, 523.25, 392.0,
                )
                val leadB = doubleArrayOf(
                    659.25, 0.0, 783.99, 659.25, 587.33, 523.25, 440.0, 523.25,
                    587.33, 0.0, 659.25, 587.33, 523.25, 440.0, 349.23, 0.0,
                    523.25, 587.33, 659.25, 0.0, 783.99, 659.25, 587.33, 523.25,
                    493.88, 587.33, 659.25, 587.33, 493.88, 0.0, 392.0, 0.0,
                )

                // Warm chord triads per bar (4 bars)
                val chords = arrayOf(
                    doubleArrayOf(220.0, 261.63, 329.63),   // Am
                    doubleArrayOf(174.61, 220.0, 261.63),   // F
                    doubleArrayOf(261.63, 329.63, 392.0),   // C
                    doubleArrayOf(196.0, 246.94, 293.66),   // G
                )

                val pcmBuffer = ShortArray(samplesPerStep)
                var globalStep = 0
                var bassPhase = 0.0
                var leadPhase = 0.0
                val chordPhases = DoubleArray(3)
                var noiseSeed = 1337

                while (isActive && musicEnabled) {
                    val step = globalStep % 32
                    val bar = step / 8
                    val useSectionB = ((globalStep / 32) % 2) == 1

                    val bassFreq = bassNotes[step]
                    val leadFreq = if (useSectionB) leadB[step] else leadA[step]
                    val chord = chords[bar]
                    val triggerChord = (step % 4 == 0)
                    val triggerKick = (step % 4 == 0)
                    val triggerHat = (step % 2 == 1)

                    val vol = musicVolume.coerceIn(0f, 1f)

                    for (i in 0 until samplesPerStep) {
                        val t = i.toDouble() / samplesPerStep
                        val sec = i.toDouble() / sampleRate

                        // 1. Warm bouncy bass
                        var bassSample = 0.0
                        if (bassFreq > 0.0) {
                            bassPhase += 2.0 * PI * bassFreq / sampleRate
                            if (bassPhase > 2.0 * PI) bassPhase -= 2.0 * PI
                            val bassEnv = (1.0 - exp(-65.0 * sec)) * exp(-5.2 * t)
                            bassSample = (sin(bassPhase) * 0.78 + sin(bassPhase * 2.0) * 0.22) * bassEnv
                        }

                        // 2. Soft groovy marimba/pluck lead
                        var leadSample = 0.0
                        if (leadFreq > 0.0) {
                            leadPhase += 2.0 * PI * leadFreq / sampleRate
                            if (leadPhase > 2.0 * PI) leadPhase -= 2.0 * PI
                            val attack = (1.0 - exp(-90.0 * sec))
                            val decay = exp(-6.5 * t)
                            val harm = 0.22 * exp(-14.0 * t) * sin(leadPhase * 2.0)
                            leadSample = (sin(leadPhase) + harm) * attack * decay
                        }

                        // 3. Mellow warm electric piano chord pad
                        var chordSample = 0.0
                        val chordEnv = if (triggerChord) {
                            (1.0 - exp(-28.0 * sec)) * exp(-2.4 * t)
                        } else {
                            0.18 * (1.0 - t * 0.4)
                        }
                        for (c in 0 until 3) {
                            chordPhases[c] += 2.0 * PI * chord[c] / sampleRate
                            if (chordPhases[c] > 2.0 * PI) chordPhases[c] -= 2.0 * PI
                            chordSample += sin(chordPhases[c]) * 0.33
                        }
                        chordSample *= chordEnv

                        // 4. Tight soft kick on beats 1 & 3
                        var kickSample = 0.0
                        if (triggerKick && sec < 0.14) {
                            val kickFreq = 135.0 * exp(-24.0 * sec) + 46.0
                            val kickPhase = 2.0 * PI * kickFreq * sec
                            kickSample = sin(kickPhase) * exp(-22.0 * sec) * 0.9
                        }

                        // 5. Crisp soft off-beat shaker/hi-hat
                        var hatSample = 0.0
                        if (triggerHat && sec < 0.045) {
                            noiseSeed = (noiseSeed * 1103515245 + 12345) and 0x7fffffff
                            val white = (noiseSeed / 1073741824.0) - 1.0
                            hatSample = white * exp(-95.0 * sec) * 0.22
                        }

                        val mixed = (
                            bassSample * 0.34 +
                                leadSample * 0.28 +
                                chordSample * 0.18 +
                                kickSample * 0.32 +
                                hatSample * 0.12
                            ) * vol * 0.72

                        val limited = tanh(mixed)
                        pcmBuffer[i] = (limited * Short.MAX_VALUE * 0.82).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }

                    track.write(pcmBuffer, 0, pcmBuffer.size)
                    globalStep++
                }
            } catch (_: Throwable) {
                // Safe no-op in headless/JVM test environments
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playBlockPlace() {
        if (!sfxEnabled) return
        scope.launch {
            playToneInternal(freqStart = 290.0, freqEnd = 460.0, durationMs = 65, volume = sfxVolume * 0.55f, overtone = 0.18f, decayRate = 20.0)
        }
    }

    fun playLineClear(linesCount: Int) {
        if (!sfxEnabled) return
        scope.launch {
            val base = 440.0 + (linesCount - 1) * 75.0
            playToneInternal(base, base * 1.25, 110, sfxVolume * 0.55f, 0.28f, 9.0)
            delay(45)
            playToneInternal(base * 1.25, base * 1.5, 150, sfxVolume * 0.55f, 0.28f, 7.5)
        }
    }

    fun playCombo(comboLevel: Int) {
        if (!sfxEnabled) return
        scope.launch {
            val freqs = listOf(523.25, 659.25, 783.99, 1046.5)
            val count = minOf(freqs.size, 2 + comboLevel)
            for (i in 0 until count) {
                playToneInternal(freqs[i], freqs[i], 95, sfxVolume * 0.5f, 0.3f, 11.0)
                delay(50)
            }
        }
    }

    fun playCoinEarned() {
        if (!sfxEnabled) return
        scope.launch {
            playToneInternal(987.77, 987.77, 65, sfxVolume * 0.45f, 0.2f, 18.0)
            delay(50)
            playToneInternal(1318.51, 1318.51, 145, sfxVolume * 0.5f, 0.25f, 10.0)
        }
    }

    fun playLetterRevealed() {
        if (!sfxEnabled) return
        scope.launch {
            playToneInternal(587.33, 880.0, 165, sfxVolume * 0.55f, 0.35f, 7.0)
        }
    }

    fun playStageComplete() {
        if (!sfxEnabled) return
        scope.launch {
            val fanfare = listOf(523.25, 659.25, 783.99, 1046.5)
            for ((index, f) in fanfare.withIndex()) {
                val dur = if (index == fanfare.lastIndex) 280 else 110
                playToneInternal(f, f, dur, sfxVolume * 0.6f, 0.28f, 6.5)
                delay(90)
            }
        }
    }

    fun playGameOver() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = listOf(392.0, 349.23, 293.66, 220.0)
            for (f in notes) {
                playToneInternal(f, f * 0.96, 135, sfxVolume * 0.45f, 0.1f, 8.5)
                delay(120)
            }
        }
    }

    private fun playToneInternal(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        volume: Float,
        overtone: Float,
        decayRate: Double,
    ) {
        if (volume <= 0.01f) return
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(1)
            val buffer = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / numSamples
                val freq = freqStart + (freqEnd - freqStart) * t
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-decayRate * t) * (1.0 - t * 0.2)
                val wave = sin(phase) + overtone * sin(2.0 * phase)
                val sample = (wave * env * volume * Short.MAX_VALUE * 0.65).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = sample.toShort()
            }

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(numSamples * 2)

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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, numSamples)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe no-op in headless/JVM test environments
        }
    }
}
