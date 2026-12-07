package com.example.smartsubstation.database

import android.content.Context
import androidx.room.Room

// Забезпечує створення єдиного екземпляра локальної бази даних.
object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "smart_substation_database"
            ).build()

            INSTANCE = instance
            instance
        }
    }
}
