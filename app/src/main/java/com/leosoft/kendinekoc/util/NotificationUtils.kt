package com.leosoft.kendinekoc.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.leosoft.kendinekoc.R

object NotificationUtils {
    const val POMODORO_CHANNEL_ID = "kendine_koc_pomodoro"

    fun showPomodoroFinished(context: Context) {
        createChannel(
            context,
            POMODORO_CHANNEL_ID,
            "Kendine Koç Pomodoro",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val notification = NotificationCompat.Builder(context, POMODORO_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Kendine Koç")
            .setContentText("Pomodoro süresi bitti. Dinlenme başladı.")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(2001, notification)
    }

    private fun createChannel(
        context: Context,
        channelId: String,
        name: String,
        importance: Int
    ) {
        val channel = NotificationChannel(channelId, name, importance)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}
