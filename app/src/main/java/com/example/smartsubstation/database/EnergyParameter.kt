package com.example.smartsubstation.database

import androidx.room.Entity
import androidx.room.PrimaryKey

// Сутність для збереження енергетичних параметрів підстанції.
@Entity(tableName = "energy_parameters")
data class EnergyParameter(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val voltage: Double,
    val current: Double,
    val status: String,
    val timestamp: Long = System.currentTimeMillis()
)
