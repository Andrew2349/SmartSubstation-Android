
package com.example.smartsubstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel керує станом моніторингу підстанції.
class SubstationViewModel : ViewModel() {

    private val _voltage = MutableStateFlow(110.0)
    val voltage: StateFlow<Double> = _voltage.asStateFlow()

    private val _current = MutableStateFlow(0.0)
    val current: StateFlow<Double> = _current.asStateFlow()

    private val _status = MutableStateFlow("Очікування даних")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Оновлення параметрів підстанції з асинхронною обробкою.
    fun updateParameters(newVoltage: Double, newCurrent: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                delay(1000)

                require(newVoltage > 0) {
                    "Напруга повинна бути більшою за нуль"
                }

                require(newCurrent >= 0) {
                    "Струм не може бути від'ємним"
                }

                _voltage.value = newVoltage
                _current.value = newCurrent
                _status.value = "Параметри успішно оновлено"
            } catch (exception: IllegalArgumentException) {
                _error.value = exception.message
                _status.value = "Помилка оновлення"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
