package com.example.smartsubstation.data

object StationRecordAnalyzer {

    fun calculateAveragePower(records: List<StationRecord>): Float {
        if (records.isEmpty()) return 0f
        return records.map { it.power }.average().toFloat()
    }

    fun findMaximumPower(records: List<StationRecord>): Float {
        return records.maxOfOrNull { it.power } ?: 0f
    }

    fun countRecords(records: List<StationRecord>): Int {
        return records.size
    }
}