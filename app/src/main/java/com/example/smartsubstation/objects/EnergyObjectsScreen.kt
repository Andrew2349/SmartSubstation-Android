
package com.example.smartsubstation.objects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EnergyObjectsScreen(
    onObjectClick: (EnergyObject) -> Unit,
    viewModel: EnergyObjectsViewModel = viewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedType by viewModel.selectedType.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val objects by viewModel.filteredObjects.collectAsState()

    var typeMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val types = listOf(
        "Усі типи",
        "Трансформатор",
        "Вимикач",
        "Лінія електропередач",
        "Система захисту",
        "Роз'єднувач",
        "Вимірювальне обладнання"
    )

    val sortOptions = listOf(
        "За назвою",
        "За типом",
        "За потужністю",
        "За датою"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Об'єкти підстанції",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { newValue ->
                viewModel.updateSearch(newValue)
            },
            label = { Text("Пошук за назвою") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            singleLine = true,

        )

        OutlinedButton(
            onClick = { typeMenuExpanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Тип: $selectedType")
        }

        DropdownMenu(
            expanded = typeMenuExpanded,
            onDismissRequest = { typeMenuExpanded = false }
        ) {
            types.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type) },
                    onClick = {
                        viewModel.updateType(type)
                        typeMenuExpanded = false
                    }
                )
            }
        }

        OutlinedButton(
            onClick = { sortMenuExpanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сортування: $sortOrder")
        }

        DropdownMenu(
            expanded = sortMenuExpanded,
            onDismissRequest = { sortMenuExpanded = false }
        ) {
            sortOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        viewModel.updateSortOrder(option)
                        sortMenuExpanded = false
                    }
                )
            }
        }

        if (objects.isEmpty()) {
            Text(
                text = "За вашим запитом об'єктів не знайдено",
                modifier = Modifier.padding(top = 20.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(objects, key = { it.id }) { energyObject ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onObjectClick(energyObject)
                            },
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = energyObject.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Тип: ${energyObject.type}")
                            Text("Стан: ${energyObject.status}")
                            Text("Потужність: ${energyObject.power} кВт")
                            Text(
                                text = "Натисніть, щоб переглянути деталі",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
