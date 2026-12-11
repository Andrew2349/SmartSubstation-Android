package com.example.smartsubstation.repository

import com.example.smartsubstation.database.EnergyParameter
import com.example.smartsubstation.datasource.LocalEnergyParameterDataSource
import com.example.smartsubstation.datasource.RemoteEnergyParameterDataSource
import kotlinx.coroutines.flow.Flow

// Repository об'єднує локальне та віддалене джерела даних.
class EnergyParameterRepository(
    private val localDataSource: LocalEnergyParameterDataSource,
    private val remoteDataSource: RemoteEnergyParameterDataSource
) {

    val allParameters: Flow<List<EnergyParameter>> =
        localDataSource.allParameters

    suspend fun insert(parameter: EnergyParameter) {
        localDataSource.insert(parameter)
    }

    suspend fun update(parameter: EnergyParameter) {
        localDataSource.update(parameter)
    }

    suspend fun delete(parameter: EnergyParameter) {
        localDataSource.delete(parameter)
    }

    fun getByVoltage(voltage: Double): Flow<List<EnergyParameter>> {
        return localDataSource.getByVoltage(voltage)
    }

    // Отримання списку параметрів із REST API.
    suspend fun getRemoteParameters(): List<EnergyParameter> {
        return remoteDataSource.getParameters()
    }

    // Отримання одного параметра із REST API за ID.
    suspend fun getRemoteParameterById(id: Int): EnergyParameter {
        return remoteDataSource.getParameterById(id)
    }
}