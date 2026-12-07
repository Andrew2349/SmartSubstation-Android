
package com.example.smartsubstation.database

import androidx.room.Database
import androidx.room.RoomDatabase

// Головна база даних застосунку.
@Database(
    entities = [EnergyParameter::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun energyParameterDao(): EnergyParameterDao
}
