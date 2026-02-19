package com.leosoft.kendinekoc.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.leosoft.kendinekoc.R
import com.leosoft.kendinekoc.data.SettingsDataStore
import kotlinx.coroutines.flow.first

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    private val settings = SettingsDataStore(appContext)

    override suspend fun doWork(): Result {
        val enabled = settings.reminderEnabledFlow.first()
        if (!enabled) return Result.success()

        createChannel()
        sendNotification(0, "Bizimle çalışmalarını kaydetmeyi unutma.")
        return Result.success()
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Kendine Koç Hatırlatmalar",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun sendNotification(id: Int, message: String) {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Kendine Koç")
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(id, notification)
    }

    companion object {
        const val CHANNEL_ID = "kendine_koc_reminder"
    }
}
