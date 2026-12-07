
package com.example.smartsubstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smartsubstation.repository.EnergyParameterRepository

// Фабрика для створення ViewModel із передаванням Repository.
class EnergyParameterViewModelFactory(
    private val repository: EnergyParameterRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EnergyParameterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EnergyParameterViewModel(repository) as T
        }

        throw IllegalArgumentException("Невідомий клас ViewModel")
    }
}
