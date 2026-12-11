
package com.example.smartsubstation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsubstation.database.EnergyParameter
import com.example.smartsubstation.repository.EnergyParameterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class EnergyParameterViewModel(
    private val repository: EnergyParameterRepository
) : ViewModel() {

    companion object {
        private const val TAG = "SubstationNetwork"
    }

    // Потік усіх локально збережених параметрів.
    val allParameters = repository.allParameters.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _remoteParameter =
        MutableStateFlow<EnergyParameter?>(null)
    val remoteParameter = _remoteParameter.asStateFlow()

    // Стан завантаження.
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // Централізоване повідомлення про мережеву помилку.
    private val _networkError = MutableStateFlow<String?>(null)
    val networkError = _networkError.asStateFlow()

    // Збереження параметрів останнього запиту для повторної спроби.
    private var lastRequestedId: Int? = null
    private var lastRequestWasList = false

    // Додавання нового параметра.
    fun insertParameter(
        voltage: Double,
        current: Double,
        status: String
    ) {
        viewModelScope.launch {
            try {
                repository.insert(
                    EnergyParameter(
                        voltage = voltage,
                        current = current,
                        status = status
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Помилка збереження параметра", e)
            }
        }
    }

    // Видалення параметра.
    fun deleteParameter(parameter: EnergyParameter) {
        viewModelScope.launch {
            try {
                repository.delete(parameter)
            } catch (e: Exception) {
                Log.e(TAG, "Помилка видалення параметра", e)
            }
        }
    }

    // Оновлення параметра.
    fun updateParameter(parameter: EnergyParameter) {
        viewModelScope.launch {
            try {
                repository.update(parameter)
            } catch (e: Exception) {
                Log.e(TAG, "Помилка оновлення параметра", e)
            }
        }
    }

    // Визначення типу мережевої помилки.
    private fun getErrorMessage(error: Exception): String {
        return when (error) {
            is UnknownHostException ->
                "Відсутнє підключення до інтернету. Перевірте мережу."

            is SocketTimeoutException ->
                "Час очікування відповіді сервера вичерпано."

            is HttpException -> {
                when (error.code()) {
                    401 -> "Помилка 401: потрібна авторизація."
                    403 -> "Помилка 403: доступ заборонено."
                    404 -> "Помилка 404: ресурс не знайдено."
                    500 -> "Помилка 500: внутрішня помилка сервера."
                    502 -> "Помилка 502: сервер недоступний."
                    503 -> "Помилка 503: сервіс тимчасово недоступний."
                    else -> "Помилка HTTP ${error.code()}: ${error.message()}"
                }
            }

            is IOException ->
                "Помилка мережевого з'єднання. Спробуйте ще раз."

            else ->
                "Невідома помилка: ${error.localizedMessage ?: "без опису"}"
        }
    }

    // Централізована обробка помилок.
    private fun handleNetworkError(
        operation: String,
        error: Exception
    ) {
        val message = getErrorMessage(error)

        Log.e(TAG, "$operation: $message", error)

        _networkError.value = message
    }

    // Завантаження списку параметрів із сервера.
    fun loadRemoteParameters() {
        lastRequestWasList = true
        lastRequestedId = null

        viewModelScope.launch {
            _isLoading.value = true
            _networkError.value = null

            try {
                val remoteParameters = repository.getRemoteParameters()

                if (remoteParameters.isEmpty()) {
                    _networkError.value = "Сервер не повернув дані"
                } else {
                    remoteParameters.forEach { parameter ->
                        repository.insert(parameter)
                    }

                    Log.d(
                        TAG,
                        "Успішно завантажено ${remoteParameters.size} записів"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleNetworkError("Завантаження списку", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Отримання окремого запису за ID.
    fun loadRemoteParameterById(id: Int) {
        lastRequestWasList = false
        lastRequestedId = id

        viewModelScope.launch {
            _isLoading.value = true
            _networkError.value = null

            try {
                _remoteParameter.value =
                    repository.getRemoteParameterById(id)

                Log.d(TAG, "Запис ID $id успішно отримано")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _remoteParameter.value = null
                handleNetworkError("Отримання запису ID $id", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Повторення останнього невдалого запиту.
    fun retryLastRequest() {
        if (_isLoading.value) return

        if (lastRequestWasList) {
            loadRemoteParameters()
        } else {
            lastRequestedId?.let { id ->
                loadRemoteParameterById(id)
            }
        }
    }

    // Очищення повідомлення про помилку.
    fun clearNetworkError() {
        _networkError.value = null
    }
}
