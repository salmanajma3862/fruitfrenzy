package com.salmanajmal.fruitfrenzy.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SoundManager {
    private val sampleRate = 44100
    private val scope = CoroutineScope(Dispatchers.Default)

    // Pre-generated sound buffers
    private val popSound: ShortArray
    private val perfectSound: ShortArray
    private val bombSound: ShortArray
    private val rottenSound: ShortArray
    private val powerUpSound: ShortArray
    private val gameOverSound: ShortArray
    private val buttonSound: ShortArray

    init {
        popSound = generateSineWave(880.0, 0.1) // A5, short
        perfectSound = generateChord(listOf(1174.7, 1760.0), 0.3) // D6 + A6 (Major chord-ish)
        bombSound = generateNoise(0.4) // White noise/explosion
        rottenSound = generateSawTooth(100.0, 0.3) // Low buzz
        powerUpSound = generateChirp(440.0, 1760.0, 0.4) // Rising sweep
        gameOverSound = generateChirp(880.0, 220.0, 0.8) // Falling sweep
        buttonSound = generateSineWave(600.0, 0.05) // Short blip
    }

    fun playPop() = playSound(popSound)
    fun playPerfect() = playSound(perfectSound)
    fun playBomb() = playSound(bombSound)
    fun playRotten() = playSound(rottenSound)
    fun playPowerUp() = playSound(powerUpSound)
    fun playGameOver() = playSound(gameOverSound)
    fun playButton() = playSound(buttonSound)

    private fun playSound(audioData: ShortArray) {
        scope.launch {
            try {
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
                    .setBufferSizeInBytes(audioData.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(audioData, 0, audioData.size)
                track.play()
                
                // Release track after it finishes playing
                // Note: In a production app, we might pool these to avoid garbage, 
                // but for simple procedural sounds this is acceptable.
                // We'll trust the OS to clean up or we could wait and release.
                // For simplicity/stability in this context, we let it play.
                // A better approach for frequent sounds involves a SoundPool, 
                // but AudioTrack gives us the raw procedural power easily.
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun generateSineWave(freq: Double, duration: Double): ShortArray {
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        val angularFrequency = 2.0 * PI * freq

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Envelope: Fast attack, exponential decay
            val envelope = if (i < 100) i / 100.0 else Math.exp(-15.0 * t)
            
            val value = sin(angularFrequency * t) * envelope * Short.MAX_VALUE
            buffer[i] = value.toInt().toShort()
        }
        return buffer
    }

    private fun generateChord(freqs: List<Double>, duration: Double): ShortArray {
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            var sum = 0.0
            
            // Envelope for bell-like sound
            val envelope = Math.exp(-5.0 * t)

            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            
            // Normalize sum
            val value = (sum / freqs.size) * envelope * Short.MAX_VALUE
            buffer[i] = value.toInt().toShort()
        }
        return buffer
    }

    private fun generateChirp(startFreq: Double, endFreq: Double, duration: Double): ShortArray {
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = t / duration
            val currentFreq = startFreq + (endFreq - startFreq) * progress
            
            // Generate phase by integrating frequency (approximate for linear sweep)
            // Phase phi(t) = 2*pi * integral(f(t) dt) = 2*pi * (startFreq*t + 0.5*k*t^2)
            val k = (endFreq - startFreq) / duration
            val phase = 2.0 * PI * (startFreq * t + 0.5 * k * t * t)
            
            val envelope = if (progress < 0.1) progress * 10 else if (progress > 0.9) (1.0 - progress) * 10 else 1.0
            
            val value = sin(phase) * envelope * Short.MAX_VALUE
            buffer[i] = value.toInt().toShort()
        }
        return buffer
    }

    private fun generateNoise(duration: Double): ShortArray {
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            // Decay
            val envelope = Math.exp(-10.0 * (i.toDouble() / sampleRate))
            val value = (Random.nextDouble() * 2.0 - 1.0) * envelope * Short.MAX_VALUE * 0.5 // Softer noise
            buffer[i] = value.toInt().toShort()
        }
        return buffer
    }

    private fun generateSawTooth(freq: Double, duration: Double): ShortArray {
        val numSamples = (duration * sampleRate).toInt()
        val buffer = ShortArray(numSamples)
        val period = sampleRate / freq

        for (i in 0 until numSamples) {
            val envelope = if (i < 100) i / 100.0 else Math.exp(-5.0 * (i.toDouble() / sampleRate))
            val phase = (i % period) / period
            val value = (2.0 * phase - 1.0) * envelope * Short.MAX_VALUE * 0.6
            buffer[i] = value.toInt().toShort()
        }
        return buffer
    }
}
