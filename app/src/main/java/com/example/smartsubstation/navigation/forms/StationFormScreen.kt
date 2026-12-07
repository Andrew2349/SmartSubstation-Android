
package com.example.smartsubstation.forms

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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Екран форми введення параметрів підстанції.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationFormScreen(onBack: () -> Unit) {
    var stationName by remember { mutableStateOf("") }
    var operatorEmail by remember { mutableStateOf("") }
    var voltage by remember { mutableStateOf("") }

    var submitted by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    val emailValid = android.util.Patterns.EMAIL_ADDRESS
        .matcher(operatorEmail)
        .matches()

    val voltageValue = voltage.toDoubleOrNull()
    val voltageValid = voltageValue != null && voltageValue > 0

    val formValid = stationName.isNotBlank() &&
            emailValid && voltageValid

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Параметри підстанції") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Введення даних підстанції",
                style = MaterialTheme.typography.headlineSmall
            )

            StationNameField(
                value = stationName,
                onValueChange = {
                    stationName = it
                    successMessage = ""
                },
                showError = submitted && stationName.isBlank()
            )

            EmailField(
                value = operatorEmail,
                onValueChange = {
                    operatorEmail = it
                    successMessage = ""
                },
                showError = submitted && !emailValid
            )

            VoltageField(
                value = voltage,
                onValueChange = {
                    voltage = it
                    successMessage = ""
                },
                showError = submitted && !voltageValid
            )

            Button(
                onClick = {
                    submitted = true
                    successMessage = ""

                    if (formValid) {
                        scope.launch {
                            isLoading = true
                            delay(1000)
                            isLoading = false
                            successMessage = "Дані підстанції успішно перевірено!"
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text("Підтвердити")
                }
            }

            if (successMessage.isNotEmpty()) {
                Text(
                    text = successMessage,
                    color = MaterialTheme.colorScheme.primary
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

// Поле введення назви підстанції.
@Composable
fun StationNameField(
    value: String,
    onValueChange: (String) -> Unit,
    showError: Boolean
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Назва підстанції") },
            placeholder = { Text("Наприклад, Підстанція №17") },
            isError = showError,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = if (showError) "Введіть назву підстанції"
            else "Вкажіть назву об'єкта",
            color = if (showError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Поле введення електронної пошти оператора.
@Composable
fun EmailField(
    value: String,
    onValueChange: (String) -> Unit,
    showError: Boolean
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Email оператора") },
            placeholder = { Text("operator@example.com") },
            isError = showError,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = if (showError) "Введіть коректну електронну пошту"
            else "Формат: name@example.com",
            color = if (showError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Поле введення номінальної напруги.
@Composable
fun VoltageField(
    value: String,
    onValueChange: (String) -> Unit,
    showError: Boolean
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Номінальна напруга (кВ)") },
            placeholder = { Text("Наприклад, 110") },
            isError = showError,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = if (showError) "Введіть число більше нуля"
            else "Вкажіть напругу в кіловольтах",
            color = if (showError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
