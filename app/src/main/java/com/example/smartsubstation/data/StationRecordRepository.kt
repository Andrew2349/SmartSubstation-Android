
package com.example.smartsubstation.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class StationRecordRepository(context: Context) {

    private val file = File(context.filesDir, "station_history.json")

    // Збереження історії показників у JSON-файл.
    suspend fun saveRecords(records: List<StationRecord>) {
        withContext(Dispatchers.IO) {
            val jsonArray = JSONArray()

            records.forEach { record ->
                val jsonObject = JSONObject().apply {
                    put("timestamp", record.timestamp)
                    put("vibration", record.vibration.toDouble())
                    put("light", record.light.toDouble())
                    put("power", record.power.toDouble())
                    put("status", record.status)
                }

                jsonArray.put(jsonObject)
            }

            file.writeText(jsonArray.toString(4))
        }
    }

    // Завантаження та перетворення JSON у список записів.
    suspend fun loadRecords(): List<StationRecord> {
        return withContext(Dispatchers.IO) {
            try {
                if (!file.exists()) {
                    return@withContext emptyList()
                }

                val jsonArray = JSONArray(file.readText())
                val records = mutableListOf<StationRecord>()

                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)

                    records.add(
                        StationRecord(
                            timestamp = item.getString("timestamp"),
                            vibration = item.getDouble("vibration").toFloat(),
                            light = item.getDouble("light").toFloat(),
                            power = item.getDouble("power").toFloat(),
                            status = item.getString("status")
                        )
                    )
                }

                records.sortedByDescending { it.timestamp }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    // Додавання нового запису до історії.
    suspend fun addRecord(record: StationRecord) {
        val currentRecords = loadRecords()
        saveRecords(currentRecords + record)
    }
}
