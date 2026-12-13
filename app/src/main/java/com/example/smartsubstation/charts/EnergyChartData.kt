package com.example.smartsubstation.charts

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EnergyData(
    val time: String,
    val consumption: Float
)

data class EnergyZone(
    val name: String,
    val consumption: Float
)

class EnergyChartData {

    private val _lineData = MutableStateFlow(
        listOf(
            EnergyData("08:00", 120f),
            EnergyData("10:00", 145f),
            EnergyData("12:00", 180f),
            EnergyData("14:00", 160f),
            EnergyData("16:00", 210f),
            EnergyData("18:00", 190f)
        )
    )

    val lineData: StateFlow<List<EnergyData>> =
        _lineData.asStateFlow()

    private val _zoneData = MutableStateFlow(
        listOf(
            EnergyZone("Зона 1", 120f),
            EnergyZone("Зона 2", 180f),
            EnergyZone("Зона 3", 95f),
            EnergyZone("Зона 4", 150f)
        )
    )

    val zoneData: StateFlow<List<EnergyZone>> =
        _zoneData.asStateFlow()

    fun updateData() {
        _lineData.value = _lineData.value.map {
            it.copy(
                consumption = (80..250).random().toFloat()
            )
        }

        _zoneData.value = _zoneData.value.map {
            it.copy(
                consumption = (50..220).random().toFloat()
            )
        }
    }
}