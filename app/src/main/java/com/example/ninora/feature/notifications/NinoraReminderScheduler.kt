package com.example.ninora.feature.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.ninora.R
import com.example.ninora.core.constants.NinoraConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

object NinoraNotificationChannels {
    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(
                NinoraConstants.NOTIFICATION_CHANNEL_MEDICATION,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Gentle reminders for scheduled medications."
            },
            NotificationChannel(
                NinoraConstants.NOTIFICATION_CHANNEL_ROUTINE,
                "Daily Routine Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Calm reminders for daily routine activities."
            },
            NotificationChannel(
                NinoraConstants.NOTIFICATION_CHANNEL_CAREGIVER,
                "Caregiver Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Optional caregiver alerts and check-in updates."
            }
        )
        channels.forEach { manager.createNotificationChannel(it) }
    }
}

class NinoraReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "NINORA Reminder"
        val message = inputData.getString(KEY_MESSAGE) ?: "Please check your schedule when ready."
        val channelId = inputData.getString(KEY_CHANNEL) ?: NinoraConstants.NOTIFICATION_CHANNEL_ROUTINE

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notification)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val KEY_CHANNEL = "channel"
    }
}

@Singleton
class NinoraReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun scheduleReminder(
        title: String,
        message: String,
        channelId: String,
        delayMinutes: Long
    ) {
        val data = Data.Builder()
            .putString(NinoraReminderWorker.KEY_TITLE, title)
            .putString(NinoraReminderWorker.KEY_MESSAGE, message)
            .putString(NinoraReminderWorker.KEY_CHANNEL, channelId)
            .build()
        val request = OneTimeWorkRequestBuilder<NinoraReminderWorker>()
            .setInitialDelay(delayMinutes.coerceAtLeast(1L), TimeUnit.MINUTES)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    fun cancelAllReminders() {
        WorkManager.getInstance(context).cancelAllWork()
    }
}
