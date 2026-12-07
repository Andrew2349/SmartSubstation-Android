
package com.example.smartsubstation.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAO для виконання операцій з енергетичними параметрами.
@Dao
interface EnergyParameterDao {

    // Додавання нового запису.
    @Insert
    suspend fun insert(parameter: EnergyParameter)

    // Отримання всіх записів із автоматичним оновленням UI.
    @Query("SELECT * FROM energy_parameters ORDER BY timestamp DESC")
    fun getAllParameters(): Flow<List<EnergyParameter>>

    // Оновлення існуючого запису.
    @Update
    suspend fun update(parameter: EnergyParameter)

    // Видалення запису.
    @Delete
    suspend fun delete(parameter: EnergyParameter)

    // Пошук записів за напругою.
    @Query("SELECT * FROM energy_parameters WHERE voltage = :voltage")
    fun getByVoltage(voltage: Double): Flow<List<EnergyParameter>>
}
