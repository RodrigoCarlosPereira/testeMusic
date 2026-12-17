package com.teste.music.keydetection.infrastructure.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.teste.music.keydetection.application.AudioCapture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Captures mono PCM16 from the microphone only while explicitly started. */
class AndroidAudioCapture : AudioCapture {
    companion object {
        const val SAMPLE_RATE_HZ = 44_100
        private const val FRAME_SAMPLES = 4_410 // 100 ms per callback
    }

    private val running = AtomicBoolean(false)
    @Volatile private var recorder: AudioRecord? = null
    @Volatile private var worker: ExecutorService? = null

    override fun start(listener: AudioCapture.Listener) {
        if (!running.compareAndSet(false, true)) return
        val minimum = AudioRecord.getMinBufferSize(
            SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minimum <= 0) {
            running.set(false)
            listener.onInterrupted("Este aparelho não disponibilizou entrada de áudio.")
            return
        }

        val audioRecord = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minimum, FRAME_SAMPLES * 2 * 2),
            )
        } catch (error: SecurityException) {
            running.set(false)
            listener.onInterrupted("A permissão do microfone não foi concedida.")
            return
        } catch (error: IllegalArgumentException) {
            running.set(false)
            listener.onInterrupted("Não foi possível iniciar o microfone.")
            return
        }

        if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
            audioRecord.release()
            running.set(false)
            listener.onInterrupted("O microfone não pôde ser inicializado.")
            return
        }

        recorder = audioRecord
        worker = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "live-key-audio").apply { isDaemon = true }
        }.also { executor ->
            executor.execute {
                try {
                    audioRecord.startRecording()
                    val pcm = ShortArray(FRAME_SAMPLES)
                    while (running.get()) {
                        val count = audioRecord.read(pcm, 0, pcm.size, AudioRecord.READ_BLOCKING)
                        if (count < 0) {
                            if (running.get()) listener.onInterrupted("A entrada de áudio foi interrompida.")
                            break
                        }
                        if (count > 0) {
                            listener.onSamples(FloatArray(count) { pcm[it] / 32768f }, SAMPLE_RATE_HZ)
                        }
                    }
                } catch (error: SecurityException) {
                    if (running.get()) listener.onInterrupted("O acesso ao microfone foi interrompido.")
                } catch (error: IllegalStateException) {
                    if (running.get()) listener.onInterrupted("A sessão do microfone foi interrompida.")
                } finally {
                    release()
                }
            }
        }
    }

    override fun stop() {
        if (running.getAndSet(false)) {
            runCatching { recorder?.stop() }
        }
        worker?.shutdownNow()
        worker = null
        release()
    }

    private fun release() {
        val current = recorder
        recorder = null
        if (current != null) {
            runCatching { current.release() }
        }
        running.set(false)
    }
}
