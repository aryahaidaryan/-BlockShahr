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

    fun startMusicLoop() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Soothing Persian-inspired modal melody (Dastgah-inspired gentle harp/santur notes)
            val notesHz = doubleArrayOf(
                293.66, 329.63, 349.23, 440.0,
                392.0, 349.23, 329.63, 293.66,
                261.63, 293.66, 349.23, 440.0,
                523.25, 440.0, 392.0, 349.23,
            )
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = notesHz[idx % notesHz.size]
                idx++
                playToneInternal(
                    freqStart = freq,
                    freqEnd = freq * 0.998,
                    durationMs = 460,
                    volume = musicVolume * 0.16f,
                    overtone = 0.25f,
                    decayRate = 5.5,
                )
                delay(560L)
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
            playToneInternal(freqStart = 320.0, freqEnd = 480.0, durationMs = 75, volume = sfxVolume * 0.5f, overtone = 0.15f, decayRate = 18.0)
        }
    }

    fun playLineClear(linesCount: Int) {
        if (!sfxEnabled) return
        scope.launch {
            val base = 440.0 + (linesCount - 1) * 70.0
            playToneInternal(base, base * 1.25, 130, sfxVolume * 0.55f, 0.3f, 8.0)
            delay(55)
            playToneInternal(base * 1.25, base * 1.5, 160, sfxVolume * 0.55f, 0.3f, 7.0)
        }
    }

    fun playCombo(comboLevel: Int) {
        if (!sfxEnabled) return
        scope.launch {
            val freqs = listOf(523.25, 659.25, 783.99, 1046.5)
            val count = minOf(freqs.size, 2 + comboLevel)
            for (i in 0 until count) {
                playToneInternal(freqs[i], freqs[i], 110, sfxVolume * 0.5f, 0.35f, 10.0)
                delay(55)
            }
        }
    }

    fun playCoinEarned() {
        if (!sfxEnabled) return
        scope.launch {
            playToneInternal(987.77, 987.77, 70, sfxVolume * 0.45f, 0.2f, 16.0)
            delay(60)
            playToneInternal(1318.51, 1318.51, 160, sfxVolume * 0.5f, 0.25f, 9.0)
        }
    }

    fun playLetterRevealed() {
        if (!sfxEnabled) return
        scope.launch {
            playToneInternal(587.33, 880.0, 180, sfxVolume * 0.55f, 0.4f, 6.5)
        }
    }

    fun playStageComplete() {
        if (!sfxEnabled) return
        scope.launch {
            val fanfare = listOf(523.25, 659.25, 783.99, 1046.5)
            for ((index, f) in fanfare.withIndex()) {
                val dur = if (index == fanfare.lastIndex) 320 else 120
                playToneInternal(f, f, dur, sfxVolume * 0.6f, 0.3f, 6.0)
                delay(100)
            }
        }
    }

    fun playGameOver() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = listOf(392.0, 349.23, 293.66, 220.0)
            for (f in notes) {
                playToneInternal(f, f * 0.96, 150, sfxVolume * 0.45f, 0.1f, 8.0)
                delay(130)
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
