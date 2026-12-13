package com.example.smartsubstation.objects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EnergyObjectDetailsScreen(
    energyObject: EnergyObject,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Інформація про об'єкт",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = energyObject.name,
                    style = MaterialTheme.typography.titleLarge
                )

                Text("Тип обладнання: ${energyObject.type}")

                Text("Поточний стан: ${energyObject.status}")
                Text("Потужність: ${energyObject.power} кВт")

                Text(
                    text = "Останнє оновлення: ${
                        java.text.SimpleDateFormat(
                            "dd.MM.yyyy HH:mm",
                            java.util.Locale.getDefault()
                        ).format(java.util.Date(energyObject.lastUpdated))
                    }"
                )
                Text(
                    text = "Опис: ${energyObject.description}"
                )
            }
        }

        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад до списку")
        }
    }
}