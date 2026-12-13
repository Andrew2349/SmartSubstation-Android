package com.example.smartsubstation.flow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsubstation.database.EnergyParameter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SubstationFlowViewModel : ViewModel() {

    private val dataSource = SubstationFlowDataSource()

    private val _parameters = MutableStateFlow<EnergyParameter?>(null)
    val parameters: StateFlow<EnergyParameter?> = _parameters.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var monitoringJob: Job? = null

    fun startMonitoring() {
        if (monitoringJob?.isActive == true) return

        monitoringJob = viewModelScope.launch {
            dataSource.observeParameters()
                .onEach {
                    _error.value = null
                }
                .catch { exception ->
                    _error.value = exception.message
                        ?: "Помилка отримання даних"
                }
                .collect { parameter ->
                    _parameters.value = parameter
                }
        }
    }
}