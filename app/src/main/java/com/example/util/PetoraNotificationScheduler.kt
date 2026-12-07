package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import java.util.concurrent.TimeUnit
import kotlin.math.max

class PetoraReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Petora Care Reminder"
        val message = inputData.getString(KEY_MESSAGE) ?: "It's time to check your pet's care schedule."
        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, 1001)

        PetoraNotificationScheduler.showInstantNotification(
            context = applicationContext,
            title = title,
            message = message,
            notificationId = notificationId
        )
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "key_title"
        const val KEY_MESSAGE = "key_message"
        const val KEY_NOTIFICATION_ID = "key_notification_id"
    }
}

object PetoraNotificationScheduler {
    const val CHANNEL_ID = "petora_care_reminders"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Petora Care & Vet Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for pet feeding, medications, vaccinations, grooming, and veterinary appointments"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleReminderWork(
        context: Context,
        uniqueWorkKey: String,
        title: String,
        message: String,
        triggerAtMillis: Long,
        notificationId: Int
    ) {
        ensureNotificationChannel(context)
        val now = System.currentTimeMillis()
        val delayMillis = max(5_000L, triggerAtMillis - now)

        val inputData = Data.Builder()
            .putString(PetoraReminderWorker.KEY_TITLE, title)
            .putString(PetoraReminderWorker.KEY_MESSAGE, message)
            .putInt(PetoraReminderWorker.KEY_NOTIFICATION_ID, notificationId)
            .build()

        val request = OneTimeWorkRequestBuilder<PetoraReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(uniqueWorkKey)
            .build()

        // ExistingWorkPolicy.REPLACE prevents duplicate reminder scheduling
        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueWorkKey,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelReminderWork(context: Context, uniqueWorkKey: String) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkKey)
    }

    fun showInstantNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int
    ) {
        ensureNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // Handled gracefully if permission was revoked
        }
    }
}
