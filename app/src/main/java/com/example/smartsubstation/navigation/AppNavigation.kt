
package com.example.smartsubstation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.ui.platform.LocalContext

import com.example.smartsubstation.auth.AuthManager
import com.example.smartsubstation.auth.AuthScreen
import com.example.smartsubstation.auth.TokenStorage
import com.example.smartsubstation.auth.SecureResource
import com.example.smartsubstation.forms.StationFormScreen
import com.example.smartsubstation.ui.screens.SubstationMonitorScreen
import com.example.smartsubstation.ui.screens.EnergyHistoryScreen
import com.example.smartsubstation.ui.screens.StationHistoryScreen
import com.example.smartsubstation.ui.screens.StationMediaScreen
import com.example.smartsubstation.ui.screens.PdfReportScreen
import com.example.smartsubstation.ui.screens.DeviceMonitoringScreen
import com.example.smartsubstation.flow.SubstationFlowScreen
import com.example.smartsubstation.flow.SubstationAdvancedScreen
import com.example.smartsubstation.maps.SubstationMapScreen
import com.example.smartsubstation.sensors.SensorMonitoringScreen
import com.example.smartsubstation.notifications.SubstationNotificationsScreen
import com.example.smartsubstation.charts.EnergyChartsScreen
import com.example.smartsubstation.objects.EnergyObject
import com.example.smartsubstation.objects.EnergyObjectsScreen
import com.example.smartsubstation.objects.EnergyObjectDetailsScreen
import com.example.smartsubstation.objects.EnergyObjectRepository

// Основна навігація між екранами застосунку.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val authManager = remember {
        AuthManager(context.applicationContext)
    }

    val tokenStorage = remember {
        TokenStorage(context.applicationContext)
    }

    NavHost(
        navController = navController,
        startDestination = "auth"
    ) {

        composable("auth") {
            AuthScreen(
                authManager = authManager,
                onLoginSuccess = {
                    navController.navigate("menu") {
                        popUpTo("auth") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable("menu") {
            MainMenuScreen(
                onMonitorClick = {
                    navController.navigate("monitor")
                },
                onParametersClick = {
                    navController.navigate("parameters")
                },
                onInfoClick = {
                    navController.navigate("info")
                },
                onFormClick = {
                    navController.navigate("form")
                },
                onHistoryClick = {
                    navController.navigate("history")
                },
                onSecureClick = {
                    navController.navigate("secure")
                },
                onFlowClick = {
                    navController.navigate("flow")
                },
                onAdvancedClick = {
                    navController.navigate("advanced")
                },
                onObjectsClick = {
                    navController.navigate("objects")
                },
                onMapClick = {
                    navController.navigate("map")
                },
                onSensorsClick = {
                    navController.navigate("sensors")
                },
                onNotificationsClick = {
                    navController.navigate("notifications")
                },
                onChartsClick = {
                    navController.navigate("charts")
                },
                onStationHistoryClick = {
                    navController.navigate("station_history")
                },
                onStationMediaClick = {
                    navController.navigate("station_media")
                },
                onPdfReportClick = {
                    navController.navigate("pdf_report")
                },
                onDeviceMonitoringClick = {
                    navController.navigate("device_monitoring")
                }
            )
        }

        composable("secure") {
            SecureResourceScreen(
                onBack = {
                    navController.popBackStack()
                },
                tokenStorage = tokenStorage
            )
        }

        composable("flow") {
            SubstationFlowScreen()
        }

        composable("advanced") {
            SubstationAdvancedScreen()
        }

        composable("history") {
            EnergyHistoryScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("map") {
            SubstationMapScreen()
        }

        composable("sensors") {
            SensorMonitoringScreen()
        }

        composable("notifications") {
            SubstationNotificationsScreen()
        }

        composable("charts") {
            EnergyChartsScreen()
        }

        composable("station_history") {
            StationHistoryScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("station_media") {
            StationMediaScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("pdf_report") {
            PdfReportScreen()
        }

        composable("device_monitoring") {
            DeviceMonitoringScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("monitor") {
            SubstationMonitorScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("parameters") {
            ParametersScreen(
                onBack = {
                    navController.popBackStack()
                },
                onContinue = { name ->
                    navController.navigate("details/$name")
                }
            )
        }

        composable(
            route = "details/{stationName}",
            arguments = listOf(
                navArgument("stationName") {
                    type = NavType.StringType
                }
            )
        ) { entry ->
            DetailsScreen(
                stationName = entry.arguments?.getString("stationName") ?: "",
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("info") {
            InfoScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("form") {
            StationFormScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("objects") {
            EnergyObjectsScreen(
                onObjectClick = { energyObject ->
                    navController.navigate("object_details/${energyObject.id}")
                }
            )
        }

        composable("object_details/{objectId}") { backStackEntry ->
            val objectId = backStackEntry.arguments
                ?.getString("objectId")?.toIntOrNull()

            val energyObject = EnergyObjectRepository.objects
                .find { it.id == objectId }

            if (energyObject != null) {
                EnergyObjectDetailsScreen(
                    energyObject = energyObject,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

// Головне меню застосунку.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    onMonitorClick: () -> Unit,
    onParametersClick: () -> Unit,
    onInfoClick: () -> Unit,
    onFormClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSecureClick: () -> Unit,
    onFlowClick: () -> Unit,
    onAdvancedClick: () -> Unit,
    onObjectsClick: () -> Unit,
    onMapClick: () -> Unit,
    onSensorsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onChartsClick: () -> Unit,
    onStationHistoryClick: () -> Unit,
    onStationMediaClick: () -> Unit,
    onPdfReportClick: () -> Unit,
    onDeviceMonitoringClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("SmartSubstation")
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Система керування підстанцією",
                style = MaterialTheme.typography.headlineSmall
            )

            Button(
                onClick = onMonitorClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Моніторинг підстанції")
            }

            Button(
                onClick = onHistoryClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Історія параметрів")
            }

            Button(
                onClick = onParametersClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Параметри підстанції")
            }

            Button(
                onClick = onFormClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Заповнити форму підстанції")
            }

            OutlinedButton(
                onClick = onInfoClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Інформація про систему")
            }

            Button(
                onClick = onSecureClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Захищені дані підстанції")
            }

            Button(
                onClick = onFlowClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Моніторинг Flow")
            }

            Button(
                onClick = onAdvancedClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Розширений моніторинг")
            }

            Button(
                onClick = onObjectsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Об'єкти підстанції")
            }

            Button(
                onClick = onMapClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Карта енергетичних об'єктів")
            }

            Button(
                onClick = onSensorsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Моніторинг датчиків")
            }

            Button(
                onClick = onNotificationsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сповіщення підстанції")
            }

            Button(
                onClick = onChartsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Аналітика енергоспоживання")
            }

            Button(
                onClick = onStationHistoryClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Історія показників JSON")
            }

            Button(
                onClick = onStationMediaClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Фотографії та документи")
            }

            Button(
                onClick = onPdfReportClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Генерація PDF-звіту")
            }

            Button(
                onClick = onDeviceMonitoringClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Моніторинг ресурсів пристрою")
            }
        }
    }
}

// Екран введення назви підстанції.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParametersScreen(
    onBack: () -> Unit,
    onContinue: (String) -> Unit
) {
    val stationName = remember {
        mutableStateOf("")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Параметри підстанції")
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = stationName.value,
                onValueChange = {
                    stationName.value = it
                },
                label = {
                    Text("Назва підстанції")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onContinue(stationName.value)
                },
                enabled = stationName.value.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Продовжити")
            }

            OutlinedButton(onClick = onBack) {
                Text("Назад")
            }
        }
    }
}

// Екран відображення отриманих даних.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    stationName: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Дані підстанції")
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Назва підстанції: $stationName")

            OutlinedButton(onClick = onBack) {
                Text("Назад")
            }
        }
    }
}

// Інформаційний екран застосунку.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Про застосунок")
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("SmartSubstation")
            Text("Застосунок для моніторингу та керування електричною підстанцією.")
            Text("Індивідуальний варіант № 17")

            OutlinedButton(onClick = onBack) {
                Text("Назад")
            }
        }
    }
}

// Екран доступу до захищеного ресурсу.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureResourceScreen(
    onBack: () -> Unit,
    tokenStorage: TokenStorage
) {
    val resource = remember(tokenStorage) {
        SecureResource(tokenStorage)
    }

    val result = remember(tokenStorage) {
        resource.getSubstationData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Захищений ресурс")
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = result,
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedButton(onClick = onBack) {
                Text("Назад")
            }
        }
    }
}
