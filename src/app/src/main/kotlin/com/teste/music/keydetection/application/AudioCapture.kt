package com.teste.music.keydetection.application

/** App-facing foreground microphone session contract. */
interface AudioCapture {
    fun start(listener: Listener)
    fun stop()

    interface Listener {
        fun onSamples(samples: FloatArray, sampleRateHz: Int)
        fun onInterrupted(message: String)
    }
}
