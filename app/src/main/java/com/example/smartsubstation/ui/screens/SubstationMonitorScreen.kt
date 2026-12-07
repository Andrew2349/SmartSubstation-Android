
package com.example.smartsubstation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartsubstation.viewmodel.SubstationViewModel

// Екран моніторингу підстанції, побудований за архітектурою MVVM.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubstationMonitorScreen(
    onBack: () -> Unit,
    viewModel: SubstationViewModel = viewModel()
) {
    val voltage by viewModel.voltage.collectAsState()
    val current by viewModel.current.collectAsState()
    val status by viewModel.status.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var voltageInput by remember { mutableStateOf(voltage.toString()) }
    var currentInput by remember { mutableStateOf(current.toString()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Моніторинг підстанції") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Поточні параметри",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Напруга: $voltage кВ")
            Text("Струм: $current А")

            OutlinedTextField(
                value = voltageInput,
                onValueChange = { voltageInput = it },
                label = { Text("Нова напруга (кВ)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = currentInput,
                onValueChange = { currentInput = it },
                label = { Text("Новий струм (А)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val newVoltage = voltageInput.toDoubleOrNull()
                    val newCurrent = currentInput.toDoubleOrNull()

                    if (newVoltage != null && newCurrent != null) {
                        viewModel.updateParameters(newVoltage, newCurrent)
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Оновити параметри")
            }

            if (isLoading) {
                CircularProgressIndicator()
                Text("Оновлення даних...")
            }

            Text(
                text = status,
                color = MaterialTheme.colorScheme.primary
            )

            if (error != null) {
                Text(
                    text = error ?: "",
                    color = MaterialTheme.colorScheme.error
                )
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
