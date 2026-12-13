
package com.example.smartsubstation.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SubstationNotificationsScreen() {
    val context = LocalContext.current

    val notificationManager = remember {
        SubstationNotificationManager(context)
    }

    var selectedCategory by remember {
        mutableStateOf("warning")
    }

    var delayMinutes by remember {
        mutableStateOf("15")
    }

    var scheduleMessage by remember {
        mutableStateOf("")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val channel = when (selectedCategory) {
        "alert" -> SubstationNotificationManager.CHANNEL_ALERTS
        "reminder" -> SubstationNotificationManager.CHANNEL_REMINDERS
        else -> SubstationNotificationManager.CHANNEL_WARNINGS
    }

    val title = when (selectedCategory) {
        "alert" -> "Аварія підстанції"
        "reminder" -> "Планова перевірка"
        else -> "Попередження"
    }

    val message = when (selectedCategory) {
        "alert" -> "Виявлено несправність обладнання. Потрібна перевірка."
        "reminder" -> "Необхідно провести планову перевірку обладнання."
        else -> "Зафіксовано перевищення допустимих показників."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Сповіщення підстанції")
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Оберіть категорію повідомлення",
                style = MaterialTheme.typography.titleLarge
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    RowCategory(
                        title = "Аварійне повідомлення",
                        selected = selectedCategory == "alert",
                        onClick = { selectedCategory = "alert" }
                    )

                    RowCategory(
                        title = "Перевищення показників",
                        selected = selectedCategory == "warning",
                        onClick = { selectedCategory = "warning" }
                    )

                    RowCategory(
                        title = "Планова подія",
                        selected = selectedCategory == "reminder",
                        onClick = { selectedCategory = "reminder" }
                    )
                }
            }

            Button(
                onClick = {
                    notificationManager.showNotification(
                        title = title,
                        message = message,
                        channelId = channel
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Надіслати сповіщення")
            }

            Text(
                "Планування сповіщень",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "Вкажіть, через скільки хвилин потрібно надіслати повідомлення."
            )

            OutlinedTextField(
                value = delayMinutes,
                onValueChange = {
                    delayMinutes = it.filter { char -> char.isDigit() }
                    scheduleMessage = ""
                },
                label = {
                    Text("Затримка у хвилинах")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val minutes = delayMinutes.toLongOrNull()

                    if (minutes == null || minutes < 1) {
                        scheduleMessage = "Вкажіть час від 1 хвилини."
                    } else {
                        val inputData = workDataOf(
                            "title" to title,
                            "message" to message
                        )

                        val reminderWork =
                            OneTimeWorkRequestBuilder<ReminderWorker>()
                                .setInitialDelay(minutes, TimeUnit.MINUTES)
                                .setInputData(inputData)
                                .build()

                        WorkManager.getInstance(context)
                            .enqueue(reminderWork)

                        scheduleMessage =
                            "Сповіщення заплановано через $minutes хв."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Запланувати нагадування")
            }

            if (scheduleMessage.isNotEmpty()) {
                Text(
                    text = scheduleMessage,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun RowCategory(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )

        Text(title)
    }
}
