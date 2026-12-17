package com.teste.music.keydetection.infrastructure.audio

/** Small JNI boundary for the local Essentia analysis engine. */
class EssentiaEngine {
    init {
        System.loadLibrary("livekey_native")
    }

    external fun nativeVersion(): String

    val version: String = nativeVersion()

    external fun nativeEstimateKey(samples: FloatArray, sampleRateHz: Float): String
}
