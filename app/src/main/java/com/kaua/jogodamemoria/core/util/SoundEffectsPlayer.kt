package com.kaua.jogodamemoria.core.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundEffectsPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    fun playFlip() {
        playSequence(listOf(ToneStep(frequencyHz = 520.0, durationMs = 45, volume = 0.22)))
    }

    fun playMatch() {
        playSequence(
            listOf(
                ToneStep(frequencyHz = 587.33, durationMs = 70, volume = 0.25),
                ToneStep(frequencyHz = 783.99, durationMs = 110, volume = 0.28)
            )
        )
    }

    fun playMismatch() {
        playSequence(
            listOf(
                ToneStep(frequencyHz = 330.0, durationMs = 75, volume = 0.22),
                ToneStep(frequencyHz = 261.63, durationMs = 110, volume = 0.22)
            )
        )
    }

    fun playVictory() {
        playSequence(
            listOf(
                ToneStep(frequencyHz = 523.25, durationMs = 90, volume = 0.26),
                ToneStep(frequencyHz = 659.25, durationMs = 90, volume = 0.26),
                ToneStep(frequencyHz = 783.99, durationMs = 90, volume = 0.28),
                ToneStep(frequencyHz = 1046.50, durationMs = 180, volume = 0.30)
            )
        )
    }

    fun playDefeat() {
        playSequence(
            listOf(
                ToneStep(frequencyHz = 392.0, durationMs = 110, volume = 0.25),
                ToneStep(frequencyHz = 311.13, durationMs = 110, volume = 0.25),
                ToneStep(frequencyHz = 246.94, durationMs = 200, volume = 0.26)
            )
        )
    }

    fun release() {
        scope.cancel()
    }

    private fun playSequence(steps: List<ToneStep>) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val samples = synthesizePcm(steps)
                if (samples.isEmpty()) return@runCatching

                val bufferSizeBytes = samples.size * 2
                val audioTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufferSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                try {
                    audioTrack.write(samples, 0, samples.size)
                    audioTrack.play()
                    val totalDurationMs = steps.sumOf { it.durationMs }.toLong() + 40L
                    Thread.sleep(totalDurationMs)
                } finally {
                    runCatching { audioTrack.stop() }
                    audioTrack.release()
                }
            }
        }
    }

    private fun synthesizePcm(steps: List<ToneStep>): ShortArray {
        val totalSamples = steps.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0

        steps.forEach { step ->
            val count = (SAMPLE_RATE * step.durationMs) / 1000
            val fadeSamples = (count / 6).coerceAtLeast(1)
            for (i in 0 until count) {
                val envelope = when {
                    i < fadeSamples -> i.toDouble() / fadeSamples
                    i > count - fadeSamples -> (count - i).toDouble() / fadeSamples
                    else -> 1.0
                }
                val angle = 2.0 * PI * step.frequencyHz * i / SAMPLE_RATE
                val sampleValue = sin(angle) * step.volume * envelope * Short.MAX_VALUE
                buffer[offset + i] = sampleValue.toInt().toShort()
            }
            offset += count
        }
        return buffer
    }

    private data class ToneStep(
        val frequencyHz: Double,
        val durationMs: Int,
        val volume: Double
    )

    private companion object {
        const val SAMPLE_RATE = 22050
    }
}
