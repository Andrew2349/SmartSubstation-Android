package com.example.smartsubstation.objects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class EnergyObjectsViewModel : ViewModel() {

    private val allObjects = EnergyObjectRepository.objects

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedType = MutableStateFlow("Усі типи")
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    private val _sortOrder = MutableStateFlow("За назвою")
    val sortOrder: StateFlow<String> = _sortOrder.asStateFlow()

    // Фільтрація та сортування списку при зміні параметрів.
    val filteredObjects = combine(
        searchQuery,
        selectedType,
        sortOrder
    ) { query, type, sort ->
        var result = allObjects

        if (query.isNotBlank()) {
            result = result.filter {
                it.name.contains(query.trim(), ignoreCase = true) ||
                        it.type.contains(query.trim(), ignoreCase = true)
            }
        }

        if (type != "Усі типи") {
            result = result.filter {
                it.type == type
            }
        }

        when (sort) {
            "За назвою" -> result.sortedBy { it.name }
            "За типом" -> result.sortedBy { it.type }
            "За потужністю" -> result.sortedBy { it.power }
            "За датою" -> result.sortedByDescending { it.lastUpdated }
            else -> result
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = allObjects
    )

    fun updateSearch(query: String) {
        _searchQuery.value = query.trimStart()
    }
    fun updateType(type: String) {
        _selectedType.value = type
    }

    fun updateSortOrder(sort: String) {
        _sortOrder.value = sort
    }
}