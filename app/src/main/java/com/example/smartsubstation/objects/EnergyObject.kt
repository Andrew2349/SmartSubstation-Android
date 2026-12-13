package com.example.smartsubstation.objects

data class EnergyObject(
    val id: Int,
    val name: String,
    val type: String,
    val status: String,
    val description: String,
    val power: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)