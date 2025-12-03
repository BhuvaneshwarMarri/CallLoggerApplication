package com.example.callloggerapplication.model

data class VibrationConfig(
    val MIN_VIBRATION_MS: Long = 1L,
    val MAX_VIBRATION_MS: Long = 5000L // 5 seconds
)