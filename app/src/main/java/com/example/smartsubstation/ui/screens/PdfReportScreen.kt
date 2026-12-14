
package com.example.smartsubstation.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.smartsubstation.data.StationRecordRepository
import com.example.smartsubstation.pdf.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PdfReportScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var recordsCount by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Завантаження історії показників...") }
    var isGenerating by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val records = withContext(Dispatchers.IO) {
            StationRecordRepository(context).loadRecords()
        }

        recordsCount = records.size
        message = if (records.isEmpty()) {
            "Історія показників порожня. Спочатку додайте записи."
        } else {
            "Знайдено записів: ${records.size}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "PDF-звіт підстанції",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Формування аналітичного документа на основі збережених показників енергетичного об'єкта."
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Дані для звіту")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Кількість записів: $recordsCount")
            }
        }

        Text(text = message)

        Button(
            onClick = {
                scope.launch {
                    isGenerating = true
                    message = "Формування PDF-звіту..."

                    try {
                        val reportFile = withContext(Dispatchers.IO) {
                            val repository = StationRecordRepository(context)
                            val records = repository.loadRecords()

                            require(records.isNotEmpty()) {
                                "Немає даних для формування звіту"
                            }

                            PdfReportGenerator(context).generateReport(records)
                        }

                        message = "PDF-звіт успішно створено."

                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.provider",
                            reportFile
                        )

                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, "application/pdf")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }

                        context.startActivity(intent)
                    } catch (e: Exception) {
                        message = "Помилка: ${e.message ?: "не вдалося створити звіт"}"
                    } finally {
                        isGenerating = false
                    }
                }
            },
            enabled = recordsCount > 0 && !isGenerating,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isGenerating) "Формування..." else "Створити PDF-звіт")
        }
    }
}
