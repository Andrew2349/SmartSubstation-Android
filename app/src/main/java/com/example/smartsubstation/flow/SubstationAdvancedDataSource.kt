package com.example.smartsubstation.flow

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SubstationAdvancedDataSource {

    private var voltageErrorSent = false

    // Потік даних від датчика напруги.
    fun observeVoltage(): Flow<Double> = flow {
        var voltage = 220.0
        var count = 0

        while (true) {
            count++

            // Імітація одноразового збою датчика.
            if (count == 5 && !voltageErrorSent) {
                voltageErrorSent = true
                throw Exception("Тимчасовий збій датчика напруги")
            }

            emit(voltage)
            voltage += 5.0

            if (voltage > 330.0) {
                voltage = 220.0
            }

            delay(2000)
        }
    }

    // Потік даних від датчика струму.
    fun observeCurrent(): Flow<Double> = flow {
        var current = 10.0

        while (true) {
            emit(current)
            current += 1.0

            if (current > 30.0) {
                current = 10.0
            }

            delay(3000)
        }
    }
}