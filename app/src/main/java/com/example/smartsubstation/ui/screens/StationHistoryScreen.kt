
package com.example.smartsubstation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.example.smartsubstation.data.StationRecord
import com.example.smartsubstation.data.StationRecordRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationHistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember {
        StationRecordRepository(context)
    }
    val scope = rememberCoroutineScope()

    val records = remember { mutableStateListOf<StationRecord>() }

    var vibration by remember { mutableStateOf("0.0") }
    var light by remember { mutableStateOf("0.0") }
    var power by remember { mutableStateOf("0.0") }
    var status by remember { mutableStateOf("Нормальний") }
    var message by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf("Час") }

    LaunchedEffect(Unit) {
        records.clear()
        records.addAll(repository.loadRecords())
    }

    val sortedRecords = when (sortBy) {
        "Вібрація" -> records.sortedBy { it.vibration }
        "Потужність" -> records.sortedBy { it.power }
        else -> records.sortedByDescending {
            try {
                SimpleDateFormat(
                    "dd.MM.yyyy HH:mm:ss",
                    Locale.getDefault()
                ).parse(it.timestamp)?.time ?: 0L
            } catch (e: Exception) {
                0L
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Історія показників підстанції") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = vibration,
                onValueChange = { vibration = it },
                label = { Text("Вібрація (м/с²)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = light,
                onValueChange = { light = it },
                label = { Text("Освітленість (люкс)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = power,
                onValueChange = { power = it },
                label = { Text("Потужність (кВт)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Стан підстанції") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val vibrationValue = vibration.toFloatOrNull()
                    val lightValue = light.toFloatOrNull()
                    val powerValue = power.toFloatOrNull()

                    if (vibrationValue == null ||
                        lightValue == null ||
                        powerValue == null ||
                        status.isBlank()
                    ) {
                        message = "Перевірте правильність введених даних"
                    } else {
                        val record = StationRecord(
                            timestamp = SimpleDateFormat(
                                "dd.MM.yyyy HH:mm:ss",
                                Locale.getDefault()
                            ).format(Date()),
                            vibration = vibrationValue,
                            light = lightValue,
                            power = powerValue,
                            status = status
                        )

                        scope.launch {
                            try {
                                repository.addRecord(record)
                                records.clear()
                                records.addAll(repository.loadRecords())
                                message = "Запис успішно збережено у JSON"
                            } catch (e: Exception) {
                                message = "Помилка збереження даних"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Зберегти запис")
            }

            if (message.isNotBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Сортування записів:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Час", "Вібрація", "Потужність").forEach { option ->
                    if (sortBy == option) {
                        Button(
                            onClick = { sortBy = option },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(option)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { sortBy = option },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(option)
                        }
                    }
                }
            }

            Text(
                text = "Збережені записи: ${records.size}",
                style = MaterialTheme.typography.titleMedium
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sortedRecords) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = record.timestamp,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text("Вібрація: ${record.vibration} м/с²")
                            Text("Освітленість: ${record.light} люкс")
                            Text("Потужність: ${record.power} кВт")
                            Text("Стан: ${record.status}")
                        }
                    }
                }
            }
        }
    }
}
