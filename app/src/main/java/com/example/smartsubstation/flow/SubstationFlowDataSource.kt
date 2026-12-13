
package com.example.smartsubstation.flow

import com.example.smartsubstation.database.EnergyParameter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SubstationFlowDataSource {

    // Потік імітує надходження показників підстанції від датчика.
    fun observeParameters(): Flow<EnergyParameter> = flow {
        var voltage = 220.0
        var current = 10.0

        while (true) {
            emit(
                EnergyParameter(
                    voltage = voltage,
                    current = current,
                    status = "Обладнання працює нормально"
                )
            )

            voltage += 5.0
            current += 1.0

            if (voltage > 330.0) voltage = 220.0
            if (current > 30.0) current = 10.0

            delay(2000)
        }
    }
}
