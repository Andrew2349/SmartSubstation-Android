
package com.example.smartsubstation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsubstation.logic.SubstationCalculator
import com.example.smartsubstation.ui.theme.SmartSubstationTheme
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Color
import com.example.smartsubstation.auth.AuthScreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SmartSubstationTheme {
                var isAuthenticated by remember {
                    mutableStateOf(false)
                }

                if (isAuthenticated) {
                    SubstationScreen()
                } else {
                    AuthScreen(
                        onLoginSuccess = {
                            isAuthenticated = true
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun SubstationScreen() {
    var voltage by remember { mutableStateOf("220") }
    var current by remember { mutableStateOf("50") }
    var cosPhi by remember { mutableStateOf("0.9") }
    var ratedCurrent by remember { mutableStateOf("100") }

    var powerResult by remember { mutableStateOf<Double?>(null) }
    var loadResult by remember { mutableStateOf<Double?>(null) }
    var errorMessage by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SmartSubstation",
                fontSize = 28.sp
            )
            Image(
                painter = painterResource(id = R.drawable.substation_icon),
                contentDescription = "Іконка електричної підстанції",
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Fit
            )

            Text("Система моніторингу підстанції")

            OutlinedTextField(
                value = voltage,
                onValueChange = { voltage = it },
                label = { Text("Напруга (В)") }
            )

            OutlinedTextField(
                value = current,
                onValueChange = { current = it },
                label = { Text("Струм (А)") }
            )

            OutlinedTextField(
                value = cosPhi,
                onValueChange = { cosPhi = it },
                label = { Text("Коефіцієнт потужності") }
            )

            OutlinedTextField(
                value = ratedCurrent,
                onValueChange = { ratedCurrent = it },
                label = { Text("Номінальний струм (А)") }
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val u = voltage.toDoubleOrNull()
                        val i = current.toDoubleOrNull()
                        val cos = cosPhi.toDoubleOrNull()
                        val rated = ratedCurrent.toDoubleOrNull()

                        if (u != null && i != null && cos != null &&
                            rated != null && u > 0 && i >= 0 &&
                            cos in 0.0..1.0 && rated > 0
                        ) {
                            powerResult =
                                SubstationCalculator.calculatePower(u, i, cos)

                            loadResult =
                                SubstationCalculator.calculateLoad(i, rated)

                            errorMessage = ""
                        } else {
                            powerResult = null
                            loadResult = null
                            errorMessage = "Перевірте правильність введених даних"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Розрахувати")
                }

                OutlinedButton(
                    onClick = {
                        voltage = ""
                        current = ""
                        cosPhi = ""
                        ratedCurrent = ""
                        powerResult = null
                        loadResult = null
                        errorMessage = ""
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Очистити")
                }
            }


            if (errorMessage.isNotEmpty()) {
                Text(errorMessage)
            }

            powerResult?.let {
                IndicatorCard(
                    title = "Активна потужність",
                    value = "%.2f кВт".format(it)
                )
            }

            loadResult?.let {
                IndicatorCard(
                    title = "Навантаження трансформатора",
                    value = "%.2f%%".format(it)
                )
            }
            loadResult?.let {
                StatusCard(load = it)
            }
        }
    }
}

@Composable
fun IndicatorCard(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                fontSize = 22.sp
            )
        }
    }
}





@Composable
fun StatusCard(load: Double) {

    val status = when {
        load <= 80.0 -> "У нормі"
        load <= 100.0 -> "Підвищене навантаження"
        else -> "Перевантаження"
    }

    val statusColor = when {
        load <= 80.0 -> Color(0xFF2E7D32)
        load <= 100.0 -> Color(0xFFEF6C00)
        else -> Color(0xFFC62828)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Стан підстанції",
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = status,
                fontSize = 20.sp,
                color = statusColor
            )
        }
    }
}



