package com.example.smartsubstation.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class SubstationNotificationManager(
    private val context: Context
) {

    companion object {
        const val CHANNEL_ALERTS = "substation_alerts"
        const val CHANNEL_WARNINGS = "substation_warnings"

        // Новый ID, чтобы Android создал канал заново
        const val CHANNEL_REMINDERS = "substation_reminders_v2"
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "Аварійні повідомлення",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Критичні повідомлення про несправності підстанції"
            }

            val warningsChannel = NotificationChannel(
                CHANNEL_WARNINGS,
                "Попередження",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Повідомлення про перевищення показників"
            }

            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Планові події",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Нагадування про перевірку обладнання"
            }

            notificationManager.createNotificationChannels(
                listOf(
                    alertsChannel,
                    warningsChannel,
                    remindersChannel
                )
            )
        }
    }

    fun showNotification(
        title: String,
        message: String,
        channelId: String
    ) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            System.currentTimeMillis().toInt(),
            notification
        )
    }
}