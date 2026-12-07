
package com.example.smartsubstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsubstation.database.EnergyParameter
import com.example.smartsubstation.repository.EnergyParameterRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ViewModel керує даними, отриманими з локальної бази Room.
class EnergyParameterViewModel(
    private val repository: EnergyParameterRepository
) : ViewModel() {

    // Реактивний список параметрів для відображення в UI.
    val allParameters = repository.allParameters.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Збереження нових параметрів.
    fun insertParameter(
        voltage: Double,
        current: Double,
        status: String
    ) {
        viewModelScope.launch {
            repository.insert(
                EnergyParameter(
                    voltage = voltage,
                    current = current,
                    status = status
                )
            )
        }
    }

    // Видалення параметра.
    fun deleteParameter(parameter: EnergyParameter) {
        viewModelScope.launch {
            repository.delete(parameter)
        }
    }

    // Оновлення параметра.
    fun updateParameter(parameter: EnergyParameter) {
        viewModelScope.launch {
            repository.update(parameter)
        }
    }
}
