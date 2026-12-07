package com.example.smartsubstation.repository

import com.example.smartsubstation.database.EnergyParameter
import com.example.smartsubstation.database.EnergyParameterDao
import kotlinx.coroutines.flow.Flow

// Репозиторій забезпечує взаємодію між ViewModel та базою даних.
class EnergyParameterRepository(
    private val dao: EnergyParameterDao
) {

    // Отримання всіх енергетичних параметрів.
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

    // Пошук записів за напругою.
    fun getByVoltage(voltage: Double): Flow<List<EnergyParameter>> {
        return dao.getByVoltage(voltage)
    }
}
