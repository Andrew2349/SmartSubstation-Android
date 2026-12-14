
package com.example.smartsubstation.data

data class StationRecord(
    val timestamp: String,
    val vibration: Float,
    val light: Float,
    val power: Float,
    val status: String
)
