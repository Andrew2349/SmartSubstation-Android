
package com.example.smartsubstation.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun EnergyChartsScreen() {
    val dataManager = remember { EnergyChartData() }

    val lineData by dataManager.lineData.collectAsState()
    val zoneData by dataManager.zoneData.collectAsState()

    var selectedZone by remember {
        mutableIntStateOf(-1)
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            dataManager.updateData()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Аналітика енергоспоживання",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Динаміка навантаження",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Показники за часом, кВт",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                LineChart(data = lineData)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    lineData.forEach {
                        Text(
                            text = it.time,
                            fontSize = 10.sp
                        )
                    }
                }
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
                    "Споживання за зонами",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Натисніть на стовпчик для перегляду значення",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                BarChart(
                    data = zoneData,
                    selectedIndex = selectedZone,
                    onSelect = { selectedZone = it }
                )

                if (selectedZone in zoneData.indices) {
                    val zone = zoneData[selectedZone]

                    Text(
                        text = "${zone.name}: ${zone.consumption.toInt()} кВт",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Button(
            onClick = {
                dataManager.updateData()
                selectedZone = -1
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Оновити показники")
        }

        Text(
            "Дані оновлюються автоматично кожні 5 секунд.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun LineChart(data: List<EnergyData>) {
    val chartColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
    ) {
        if (data.size < 2) return@Canvas

        val maxValue = 300f
        val stepX = size.width / (data.size - 1)

        val path = Path()

        data.forEachIndexed { index, item ->
            val x = index * stepX
            val y = size.height -
                    (item.consumption / maxValue * size.height)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = chartColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        data.forEachIndexed { index, item ->
            val x = index * stepX
            val y = size.height -
                    (item.consumption / maxValue * size.height)

            drawCircle(
                color = chartColor,
                radius = 5.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun BarChart(
    data: List<EnergyZone>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val barColor = MaterialTheme.colorScheme.primary
    val selectedColor = MaterialTheme.colorScheme.tertiary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEachIndexed { index, item ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        onSelect(index)
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = item.consumption.toInt().toString(),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Spacer(
                    modifier = Modifier
                        .width(34.dp)
                        .height((item.consumption / 250f * 120f).dp)
                        .background(
                            color = if (selectedIndex == index) {
                                selectedColor
                            } else {
                                barColor
                            },
                            shape = RoundedCornerShape(
                                topStart = 6.dp,
                                topEnd = 6.dp
                            )
                        )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.name,
                    fontSize = 10.sp
                )
            }
        }
    }
}
