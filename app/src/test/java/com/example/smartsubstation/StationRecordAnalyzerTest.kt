
package com.example.smartsubstation

import com.example.smartsubstation.data.StationRecord
import com.example.smartsubstation.data.StationRecordAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Test

class StationRecordAnalyzerTest {

    private val testRecords = listOf(
        StationRecord("2026-12-14 10:00", 1.5f, 300f, 120f, "Норма"),
        StationRecord("2026-12-14 11:00", 2.5f, 400f, 180f, "Попередження"),
        StationRecord("2026-12-14 12:00", 1.0f, 350f, 150f, "Норма")
    )

    @Test
    fun calculateAveragePower_returnsCorrectValue() {
        val result = StationRecordAnalyzer.calculateAveragePower(testRecords)
        assertEquals(150f, result, 0.01f)
    }

    @Test
    fun findMaximumPower_returnsCorrectValue() {
        val result = StationRecordAnalyzer.findMaximumPower(testRecords)
        assertEquals(180f, result, 0.01f)
    }

    @Test
    fun countRecords_returnsCorrectValue() {
        val result = StationRecordAnalyzer.countRecords(testRecords)
        assertEquals(3, result)
    }

    @Test
    fun emptyRecords_returnZeroValues() {
        assertEquals(0f, StationRecordAnalyzer.calculateAveragePower(emptyList()), 0.01f)
        assertEquals(0f, StationRecordAnalyzer.findMaximumPower(emptyList()), 0.01f)
        assertEquals(0, StationRecordAnalyzer.countRecords(emptyList()))
    }
}
