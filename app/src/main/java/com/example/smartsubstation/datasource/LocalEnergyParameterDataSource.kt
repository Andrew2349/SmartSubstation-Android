package com.example.smartsubstation.datasource

import com.example.smartsubstation.database.EnergyParameter
import com.example.smartsubstation.database.EnergyParameterDao
import kotlinx.coroutines.flow.Flow

// Локальне джерело даних відповідає за взаємодію з Room Database.
class LocalEnergyParameterDataSource(
    private val dao: EnergyParameterDao
) {

    // Отримання всіх записів із локальної бази даних.
    val allParameters: Flow<List<EnergyParameter>> =
        dao.getAllParameters()

    // Додавання нового запису.
    suspend fun insert(parameter: EnergyParameter) {
        dao.insert(parameter)
    }

    // Оновлення запису.
    suspend fun update(parameter: EnergyParameter) {
        dao.update(parameter)
    }

    // Видалення запису.
    suspend fun delete(parameter: EnergyParameter) {
        dao.delete(parameter)
    }

    // Пошук записів за значенням напруги.
    fun getByVoltage(voltage: Double): Flow<List<EnergyParameter>> {
        return dao.getByVoltage(voltage)
    }
}
