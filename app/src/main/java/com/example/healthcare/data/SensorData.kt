package com.example.healthcare.data

data class SensorData(
    val SpO2: Int? = 0,
    val heart_rate: Int? = 0,
    val steps: Int? = 0,
    val timestamp: String? = ""
)
