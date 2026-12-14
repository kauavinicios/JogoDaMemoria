package com.kaua.jogodamemoria.core.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

class SoundEffectsPlayer(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val exceptionHandler = CoroutineExceptionHandler { _, _ -> }
    private val scope = CoroutineScope(SupervisorJob() + dispatcher + exceptionHandler)
    private val trackSemaphore = Semaphore(permits = MAX_CONCURRENT_TRACKS)

    private val flipCue: CachedCue by lazy {
        buildCue(listOf(ToneStep(frequencyHz = 520.0, durationMs = 45, volume = 0.22)))
    }
    private val matchCue: CachedCue by lazy {
        buildCue(
            listOf(
                ToneStep(frequencyHz = 587.33, durationMs = 70, volume = 0.25),
                ToneStep(frequencyHz = 783.99, durationMs = 110, volume = 0.28),
            )
        )
    }
    private val mismatchCue: CachedCue by lazy {
        buildCue(
            listOf(
                ToneStep(frequencyHz = 330.0, durationMs = 75, volume = 0.22),
                ToneStep(frequencyHz = 261.63, durationMs = 110, volume = 0.22),
            )
        )
    }
    private val victoryCue: CachedCue by lazy {
        buildCue(
            listOf(
                ToneStep(frequencyHz = 523.25, durationMs = 90, volume = 0.26),
                ToneStep(frequencyHz = 659.25, durationMs = 90, volume = 0.26),
                ToneStep(frequencyHz = 783.99, durationMs = 90, volume = 0.28),
                ToneStep(frequencyHz = 1046.50, durationMs = 180, volume = 0.30),
            )
        )
    }
    private val defeatCue: CachedCue by lazy {
        buildCue(
            listOf(
                ToneStep(frequencyHz = 392.0, durationMs = 110, volume = 0.25),
                ToneStep(frequencyHz = 311.13, durationMs = 110, volume = 0.25),
                ToneStep(frequencyHz = 246.94, durationMs = 200, volume = 0.26),
            )
        )
    }

    @Volatile
    var isEnabled: Boolean = true

    fun playFlip() {
        playCue { flipCue }
    }

    fun playMatch() {
        playCue { matchCue }
    }

    fun playMismatch() {
        playCue { mismatchCue }
    }

    fun playVictory() {
        playCue { victoryCue }
    }

    fun playDefeat() {
        playCue { defeatCue }
    }

    fun release() {
        scope.cancel()
    }

    private fun playCue(cueProvider: () -> CachedCue) {
        if (!isEnabled) return
        if (!trackSemaphore.tryAcquire()) return

        scope.launch {
            var audioTrack: AudioTrack? = null
            try {
                val cue = cueProvider()
                if (cue.samples.isEmpty()) return@launch

                val bufferSizeBytes = cue.samples.size * 2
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
                    .setBufferSizeInBytes(bufferSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack = track
                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    return@launch
                }

                val written = track.write(cue.samples, 0, cue.samples.size)
                if (written <= 0) {
                    return@launch
                }

                track.play()
                delay(cue.durationMs.milliseconds)
            } finally {
                withContext(NonCancellable) {
                    audioTrack?.let { track ->
                        runCatching {
                            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                                track.stop()
                            }
                        }
                        runCatching { track.release() }
                    }
                    trackSemaphore.release()
                }
            }
        }
    }

    private fun buildCue(steps: List<ToneStep>): CachedCue {
        val samples = synthesizePcm(steps)
        val totalDurationMs = steps.sumOf { step -> step.durationMs }.toLong() + TAIL_PADDING_MS
        return CachedCue(samples = samples, durationMs = totalDurationMs)
    }

    private fun synthesizePcm(steps: List<ToneStep>): ShortArray {
        val totalSamples = steps.sumOf { step -> (SAMPLE_RATE * step.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0

        steps.forEach { step ->
            val count = (SAMPLE_RATE * step.durationMs) / 1000
            val fadeSamples = (count / 6).coerceAtLeast(1)
            for (i in 0 until count) {
                val envelope = when {
                    i < fadeSamples -> i.toDouble() / fadeSamples
                    i > (count - fadeSamples) -> (count - i).toDouble() / fadeSamples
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

    private class CachedCue(
        val samples: ShortArray,
        val durationMs: Long,
    )

    private data class ToneStep(
        val frequencyHz: Double,
        val durationMs: Int,
        val volume: Double,
    )

    private companion object {
        const val SAMPLE_RATE = 22050
        const val MAX_CONCURRENT_TRACKS = 2
        const val TAIL_PADDING_MS = 40L
    }
}
