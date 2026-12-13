package com.example.smartsubstation.flow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

class SubstationAdvancedViewModel : ViewModel() {

    private val dataSource = SubstationAdvancedDataSource()

    private val _parameters = MutableStateFlow<Pair<Double, Double>?>(null)
    val parameters: StateFlow<Pair<Double, Double>?> =
        _parameters.asStateFlow()

    // Гарячий потік стану моніторингу.
    private val _hotStatus = MutableStateFlow("Моніторинг не запущено")
    val hotStatus: StateFlow<String> = _hotStatus.asStateFlow()

    private var monitoringJob: Job? = null
    private var hotStatusJob: Job? = null

    fun startMonitoring() {
        if (monitoringJob?.isActive == true) return

        monitoringJob = viewModelScope.launch {
            combine(
                dataSource.observeVoltage(),
                dataSource.observeCurrent()
            ) { voltage, current ->
                Pair(voltage, current)
            }
                .retryWhen { _, attempt ->
                    if (attempt < 3) {
                        _hotStatus.value = "Помилка датчика. Повторне підключення..."
                        delay(2000)
                        true
                    } else {
                        _hotStatus.value = "Не вдалося відновити з'єднання"
                        false
                    }
                }
                .collect { values ->
                    _parameters.value = values
                    _hotStatus.value = "Моніторинг активний"
                }
        }

        if (hotStatusJob?.isActive != true) {
            hotStatusJob = viewModelScope.launch {
                while (true) {
                    delay(5000)
                    if (monitoringJob?.isActive == true) {
                        _hotStatus.value = "Дані оновлюються в реальному часі"
                    }
                }
            }
        }
    }
}