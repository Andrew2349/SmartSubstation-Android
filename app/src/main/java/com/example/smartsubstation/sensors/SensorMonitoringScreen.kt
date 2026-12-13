
package com.example.smartsubstation.sensors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SensorMonitoringScreen() {
    val context = LocalContext.current

    val sensorManager = androidx.compose.runtime.remember {
        SubstationSensorManager(context)
    }

    val sensorData by sensorManager.sensorData.collectAsState()

    DisposableEffect(sensorManager) {
        sensorManager.startListening()

        onDispose {
            sensorManager.stopListening()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Моніторинг датчиків підстанції",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Акселерометр",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = sensorData.vibration?.let {
                        "Показник: %.2f м/с²".format(it)
                    } ?: "Очікування даних..."
                )

                SensorGauge(
                    value = sensorData.vibration,
                    gaugeColor = Color(0xFF50638F),
                    gaugeSize = 180.dp
                )

                Text(
                    text = if (sensorManager.isAccelerometerAvailable())
                        "Датчик доступний"
                    else
                        "Датчик відсутній"
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Датчик освітленості",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = sensorData.light?.let {
                        "Освітленість: %.2f люкс".format(it)
                    } ?: "Очікування даних..."
                )

                Text(
                    text = if (sensorManager.isLightSensorAvailable())
                        "Датчик доступний"
                    else
                        "Датчик відсутній"
                )
            }
        }
    }
}
