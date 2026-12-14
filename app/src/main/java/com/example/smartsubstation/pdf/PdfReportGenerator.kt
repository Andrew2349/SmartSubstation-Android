
package com.example.smartsubstation.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import com.example.smartsubstation.data.StationRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfReportGenerator(private val context: Context) {

    // Формує PDF-звіт на основі збереженої історії показників підстанції.
    fun generateReport(records: List<StationRecord>): File {
        val document = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842

        val pageInfo = PdfDocument.PageInfo.Builder(
            pageWidth,
            pageHeight,
            1
        ).create()

        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(25, 55, 90)
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 65, 95)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 12f
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        canvas.drawColor(Color.WHITE)

        var y = 55f

        canvas.drawText("ЗВІТ ПРО СТАН ПІДСТАНЦІЇ", 40f, y, titlePaint)
        y += 30f

        canvas.drawText(
            "Об'єкт: Підстанція з автоматизованим управлінням",
            40f, y, textPaint
        )
        y += 20f

        val date = SimpleDateFormat(
            "dd.MM.yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        canvas.drawText("Дата формування: $date", 40f, y, textPaint)
        y += 30f

        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 30f

        canvas.drawText("Основні показники", 40f, y, headingPaint)
        y += 25f

        val averageVibration = records.map { it.vibration }.average()
        val averageLight = records.map { it.light }.average()
        val averagePower = records.map { it.power }.average()

        canvas.drawText(
            "Кількість записів: ${records.size}",
            40f, y, textPaint
        )
        y += 20f

        canvas.drawText(
            "Середня вібрація: ${"%.2f".format(Locale.US, averageVibration)}",
            40f, y, textPaint
        )
        y += 20f

        canvas.drawText(
            "Середній рівень освітленості: ${"%.2f".format(Locale.US, averageLight)}",
            40f, y, textPaint
        )
        y += 20f

        canvas.drawText(
            "Середня потужність: ${"%.2f".format(Locale.US, averagePower)}",
            40f, y, textPaint
        )
        y += 35f

        canvas.drawText("Історія показників", 40f, y, headingPaint)
        y += 25f

        val columns = listOf(
            "Час",
            "Вібрація",
            "Освітленість",
            "Потужність",
            "Стан"
        )

        val columnX = listOf(40f, 165f, 260f, 370f, 465f)

        columns.forEachIndexed { index, value ->
            canvas.drawText(value, columnX[index], y, textPaint)
        }

        y += 10f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 20f

        records.take(12).forEach { record ->
            val values = listOf(
                record.timestamp.takeLast(8),
                "%.2f".format(Locale.US, record.vibration),
                "%.2f".format(Locale.US, record.light),
                "%.2f".format(Locale.US, record.power),
                record.status.take(12)
            )

            values.forEachIndexed { index, value ->
                canvas.drawText(value, columnX[index], y, textPaint)
            }

            y += 22f
        }

        y += 25f
        canvas.drawText("Графік зміни потужності", 40f, y, headingPaint)
        y += 25f

        val chartLeft = 55f
        val chartRight = 540f
        val chartTop = y
        val chartBottom = y + 130f

        canvas.drawLine(
            chartLeft, chartTop,
            chartLeft, chartBottom,
            linePaint
        )
        canvas.drawLine(
            chartLeft, chartBottom,
            chartRight, chartBottom,
            linePaint
        )

        if (records.isNotEmpty()) {
            val chartRecords = records.take(12).reversed()
            val maxPower = (chartRecords.maxOf { it.power }).coerceAtLeast(1f)

            val graphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 120, 190)
                strokeWidth = 3f
                style = Paint.Style.STROKE
            }

            val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 120, 190)
                style = Paint.Style.FILL
            }

            val points = chartRecords.mapIndexed { index, record ->
                val x = chartLeft + (chartRight - chartLeft) *
                        index / (chartRecords.size.coerceAtLeast(2) - 1)

                val normalizedPower = record.power.coerceAtLeast(0f) / maxPower
                val pointY = chartBottom - normalizedPower * 110f

                Pair(x, pointY)
            }

            for (index in 0 until points.size - 1) {
                canvas.drawLine(
                    points[index].first,
                    points[index].second,
                    points[index + 1].first,
                    points[index + 1].second,
                    graphPaint
                )
            }

            points.forEach { point ->
                canvas.drawCircle(point.first, point.second, 4f, pointPaint)
            }
        }

        y = chartBottom + 45f

        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        val status = records.firstOrNull()?.status ?: "Немає даних"

        canvas.drawText(
            "Поточний стан за останнім записом: $status",
            40f, y, textPaint
        )

        y += 25f

        canvas.drawText(
            "Звіт сформовано автоматично мобільним застосунком SmartSubstation.",
            40f, y, textPaint
        )

        document.finishPage(page)

        val reportDirectory = File(context.filesDir, "reports")
        if (!reportDirectory.exists()) {
            reportDirectory.mkdirs()
        }

        val reportFile = File(
            reportDirectory,
            "station_report_${System.currentTimeMillis()}.pdf"
        )

        FileOutputStream(reportFile).use { output ->
            document.writeTo(output)
        }

        document.close()

        return reportFile
    }
}
