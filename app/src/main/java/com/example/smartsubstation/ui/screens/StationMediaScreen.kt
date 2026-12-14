
package com.example.smartsubstation.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.smartsubstation.media.MediaFile
import com.example.smartsubstation.media.MediaRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun StationMediaScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { MediaRepository(context) }

    val mediaFiles = remember { mutableStateListOf<MediaFile>() }
    var message by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Усі") }
    var previewFile by remember { mutableStateOf<MediaFile?>(null) }

    fun loadFiles() {
        val directory = File(context.filesDir, "station_media")
        mediaFiles.clear()

        directory.listFiles()?.forEach { file ->
            val extension = file.extension.lowercase(Locale.ROOT)
            val type = when (extension) {
                "jpg", "jpeg", "png", "webp" -> "Фото"
                "pdf" -> "PDF"
                "docx" -> "DOCX"
                else -> "Файл"
            }

            mediaFiles.add(
                MediaFile(
                    name = file.name,
                    path = file.absolutePath,
                    type = type,
                    dateAdded = file.lastModified()
                )
            )
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedFile = repository.saveFile(uri)

            if (savedFile != null) {
                loadFiles()
                message = "Файл успішно додано"
            } else {
                message = "Не вдалося додати файл. Перевірте його формат."
            }
        }
    }

    LaunchedEffect(Unit) {
        loadFiles()
    }

    val filteredFiles = mediaFiles
        .filter { filter == "Усі" || it.type == filter }
        .sortedByDescending { it.dateAdded }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Файли підстанції") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    filePicker.launch(
                        arrayOf(
                            "image/*",
                            "application/pdf",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Додати фото або документ")
            }

            if (message.isNotBlank()) {
                Text(message)
            }

            Text(
                text = "Фільтр файлів:",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Усі", "Фото", "PDF", "DOCX").forEach { option ->
                    if (filter == option) {
                        Button(
                            onClick = { filter = option },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(option)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { filter = option },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(option)
                        }
                    }
                }
            }

            Text("Збережені файли: ${filteredFiles.size}")

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredFiles) { file ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { previewFile = file }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall)
                            Text("Тип: ${file.type}")
                            Text(
                                "Дата: ${
                                    SimpleDateFormat(
                                        "dd.MM.yyyy HH:mm",
                                        Locale.getDefault()
                                    ).format(Date(file.dateAdded))
                                }"
                            )
                            Text("Натисніть, щоб відкрити")
                        }
                    }
                }
            }
        }
    }

    previewFile?.let { file ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { previewFile = null },
            title = { Text(file.name) },
            text = {
                Text(
                    when (file.type) {
                        "Фото" -> "Зображення збережено. Для перегляду відкрийте файл."
                        "PDF" -> "PDF-документ збережено."
                        "DOCX" -> "Документ Word збережено."
                        else -> "Файл збережено."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                File(file.path)
                            )
                            val mimeType = when (file.type) {
                                "Фото" -> "image/*"
                                "PDF" -> "application/pdf"
                                "DOCX" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                else -> "*/*"
                            }
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(uri, mimeType)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            message = "Не вдалося відкрити файл"
                        }
                        previewFile = null
                    }
                ) {
                    Text("Відкрити")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { previewFile = null }) {
                    Text("Закрити")
                }
            }
        )
    }
}
