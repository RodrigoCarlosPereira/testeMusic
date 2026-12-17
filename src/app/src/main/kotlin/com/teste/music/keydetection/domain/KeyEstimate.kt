package com.teste.music.keydetection.domain

data class KeyEstimate(
    val tonic: String,
    val mode: String,
    val profileStrength: Float,
    val consensus: Float?,
    val stable: Boolean,
)
