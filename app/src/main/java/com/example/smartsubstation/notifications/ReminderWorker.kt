package com.example.smartsubstation.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val title = inputData.getString("title")
            ?: "Планова перевірка підстанції"

        val message = inputData.getString("message")
            ?: "Необхідно провести перевірку обладнання."

        val notificationManager =
            SubstationNotificationManager(applicationContext)

        notificationManager.showNotification(
            title = title,
            message = message,
            channelId = SubstationNotificationManager.CHANNEL_REMINDERS
        )

        return Result.success()
    }
}