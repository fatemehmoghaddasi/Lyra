package com.example.lyra.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

@UnstableApi
class AudioAmplitudeProcessor(
    private val onAmplitudeChanged: (Float) -> Unit
) : AudioProcessor {
    private var outputBuffer: ByteBuffer = AudioProcessor.EMPTY_BUFFER

    private var inputEnded = false

    private var audioFormat = AudioProcessor.AudioFormat.NOT_SET

    override fun configure(
        inputAudioFormat: AudioProcessor.AudioFormat
    ): AudioProcessor.AudioFormat {

        audioFormat = when (inputAudioFormat.encoding) {
            C.ENCODING_PCM_16BIT,
            C.ENCODING_PCM_FLOAT -> inputAudioFormat

            else -> AudioProcessor.AudioFormat.NOT_SET
        }

        return audioFormat
    }

    override fun isActive(): Boolean {
        return audioFormat != AudioProcessor.AudioFormat.NOT_SET
    }

    override fun queueInput(inputBuffer: ByteBuffer) {

        if (!inputBuffer.hasRemaining()) return

        val buffer = inputBuffer.duplicate()
            .order(ByteOrder.nativeOrder())

        var sum = 0.0
        var sampleCount = 0

        when (audioFormat.encoding) {

            C.ENCODING_PCM_16BIT -> {
                val samples = buffer.asShortBuffer()

                while (samples.hasRemaining()) {
                    val sample = samples.get() / 32768.0
                    sum += sample * sample
                    sampleCount++
                }
            }

            C.ENCODING_PCM_FLOAT -> {
                val samples = buffer.asFloatBuffer()

                while (samples.hasRemaining()) {
                    val sample = samples.get().toDouble()
                    sum += sample * sample
                    sampleCount++
                }
            }
        }

        val amplitude = if (sampleCount > 0) {
            sqrt(sum / sampleCount).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }

        onAmplitudeChanged(amplitude)


        val inputSize = inputBuffer.remaining()

        if (outputBuffer.capacity() < inputSize) {
            outputBuffer = ByteBuffer.allocateDirect(inputSize)
        }

        outputBuffer.clear()
        outputBuffer.put(inputBuffer)
        outputBuffer.flip()
    }

    override fun getOutput(): ByteBuffer {
        val output = outputBuffer
        outputBuffer = AudioProcessor.EMPTY_BUFFER
        return output
    }

    override fun queueEndOfStream() {
        inputEnded = true
    }

    override fun isEnded(): Boolean {
        return inputEnded &&
                outputBuffer === AudioProcessor.EMPTY_BUFFER
    }

    @OptIn(UnstableApi::class)
    override fun flush() {
        outputBuffer = AudioProcessor.EMPTY_BUFFER
        inputEnded = false
    }

    @OptIn(UnstableApi::class)
    override fun reset() {
        flush()
        audioFormat = AudioProcessor.AudioFormat.NOT_SET
    }
}


