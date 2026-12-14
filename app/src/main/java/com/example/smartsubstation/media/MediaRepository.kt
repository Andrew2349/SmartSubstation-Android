
package com.example.smartsubstation.media

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File

class MediaRepository(private val context: Context) {

    private val mediaDirectory = File(context.filesDir, "station_media")

    fun saveFile(uri: Uri): MediaFile? {
        return try {
            if (!mediaDirectory.exists()) {
                mediaDirectory.mkdirs()
            }

            val mimeType = context.contentResolver.getType(uri) ?: return null

            val type = when {
                mimeType.startsWith("image/") -> "Фото"
                mimeType == "application/pdf" -> "PDF"
                mimeType == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "DOCX"
                else -> return null
            }

            val originalName = getFileName(uri) ?: "file_${System.currentTimeMillis()}"
            val extension = MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mimeType) ?: "bin"

            val safeName = originalName
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")

            val fileName = "${System.currentTimeMillis()}_$safeName"
            val destination = File(mediaDirectory, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            MediaFile(
                name = originalName,
                path = destination.absolutePath,
                type = type,
                dateAdded = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun getFileName(uri: Uri): String? {
        val cursor = context.contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        return cursor?.use {
            val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)

            if (it.moveToFirst() && nameIndex >= 0) {
                it.getString(nameIndex)
            } else {
                null
            }
        }
    }
}
