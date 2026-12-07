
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartsubstation.database.DatabaseProvider
import com.example.smartsubstation.repository.EnergyParameterRepository
import com.example.smartsubstation.viewmodel.EnergyParameterViewModel
import com.example.smartsubstation.viewmodel.EnergyParameterViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Екран історії енергетичних параметрів підстанції.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnergyHistoryScreen(onBack: () -> Unit) {

    val context = LocalContext.current

    val database = remember {
        DatabaseProvider.getDatabase(context)
    }

    val repository = remember {
        EnergyParameterRepository(database.energyParameterDao())
    }

    val factory = remember {
        EnergyParameterViewModelFactory(repository)
    }

    val viewModel: EnergyParameterViewModel = viewModel(
        factory = factory
    )

    val parameters by viewModel.allParameters.collectAsState()

    var voltageInput by remember { mutableStateOf("") }
    var currentInput by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Int?>(null) }
    var errorMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Історія параметрів") }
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

            Text(
                text = "Енергетичні параметри підстанції",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = voltageInput,
                onValueChange = {
                    voltageInput = it
                    errorMessage = ""
                },
                label = { Text("Напруга (кВ)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = currentInput,
                onValueChange = {
                    currentInput = it
                    errorMessage = ""
                },
                label = { Text("Струм (А)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val voltage = voltageInput.toDoubleOrNull()
                    val current = currentInput.toDoubleOrNull()

                    if (voltage == null || current == null ||
                        voltage <= 0 || current < 0
                    ) {
                        errorMessage = "Введіть коректні значення параметрів"
                    } else {
                        val status = when {
                            current > 150 -> "Перевантаження"
                            current > 100 -> "Підвищене навантаження"
                            else -> "Нормальна робота"
                        }

                        if (editingId == null) {
                            viewModel.insertParameter(
                                voltage,
                                current,
                                status
                            )
                        } else {
                            val oldParameter = parameters.find {
                                it.id == editingId
                            }

                            if (oldParameter != null) {
                                viewModel.updateParameter(
                                    oldParameter.copy(
                                        voltage = voltage,
                                        current = current,
                                        status = status
                                    )
                                )
                            }
                        }

                        voltageInput = ""
                        currentInput = ""
                        editingId = null
                        errorMessage = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (editingId == null) "Зберегти параметри"
                    else "Оновити параметри"
                )
            }

            if (editingId != null) {
                OutlinedButton(
                    onClick = {
                        editingId = null
                        voltageInput = ""
                        currentInput = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Скасувати редагування")
                }
            }

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = "Збережені записи: ${parameters.size}",
                style = MaterialTheme.typography.titleMedium
            )

            if (parameters.isEmpty()) {
                Text("Поки що немає збережених параметрів")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = parameters,
                        key = { it.id }
                    ) { parameter ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Напруга: ${parameter.voltage} кВ")
                                Text("Струм: ${parameter.current} А")
                                Text("Стан: ${parameter.status}")

                                Text(
                                    "Дата: ${
                                        SimpleDateFormat(
                                            "dd.MM.yyyy HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(parameter.timestamp))
                                    }"
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            editingId = parameter.id
                                            voltageInput = parameter.voltage.toString()
                                            currentInput = parameter.current.toString()
                                            errorMessage = ""
                                        }
                                    ) {
                                        Text("Редагувати")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            viewModel.deleteParameter(parameter)
                                        }
                                    ) {
                                        Text("Видалити")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Назад")
            }
        }
    }
}
