
package com.example.smartsubstation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.smartsubstation.monitoring.DeviceResourceMonitor
import com.example.smartsubstation.monitoring.ResourceInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceMonitoringScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val monitor = remember { DeviceResourceMonitor(context) }

    var resources by remember {
        mutableStateOf(ResourceInfo(0f, 0f, 0f))
    }

    var darkTheme by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            resources = withContext(Dispatchers.IO) {
                monitor.readResources()
            }
            delay(2000)
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Моніторинг ресурсів") }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Темна тема")
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = { darkTheme = it }
                    )
                }

                ResourceCard("Завантаження CPU", resources.cpu)
                ResourceCard("Використання RAM", resources.memory)
                ResourceCard("Рівень батареї", resources.battery)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Показники оновлюються кожні 2 секунди",
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Назад")
                }
            }
        }
    }
}

@Composable
private fun ResourceCard(title: String, value: Float) {
    val color = when {
        value >= 80f -> Color.Red
        value >= 60f -> Color(0xFFFF9800)
        else -> Color(0xFF4CAF50)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "${value.toInt()}%",
                style = MaterialTheme.typography.headlineMedium
            )

            LinearProgressIndicator(
                progress = { value / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = color
            )
        }
    }
}
