package com.example.smartsubstation.flow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SubstationAdvancedScreen(
    viewModel: SubstationAdvancedViewModel = viewModel()
) {
    val parameters by viewModel.parameters.collectAsState()
    val hotStatus by viewModel.hotStatus.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.startMonitoring()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Розширений моніторинг підстанції",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Об'єднання потоків даних через combine")
        Text(
            text = hotStatus,
            color = MaterialTheme.colorScheme.primary
        )
        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (parameters != null) {
                    Text("Напруга: ${parameters!!.first} кВ")
                    Text("Струм: ${parameters!!.second} А")
                    Text("Дані отримуються з двох датчиків")
                } else {
                    Text("Очікування даних...")
                }
            }
        }

        Button(onClick = { viewModel.startMonitoring() }) {
            Text("Запустити моніторинг")
        }
    }
}