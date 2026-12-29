package com.example.movierecommendationsystem

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_UPCOMING = "channel_upcoming_releases"
        const val CHANNEL_DAILY = "channel_daily_recs"
        const val CHANNEL_WATCHLIST = "channel_watchlist"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val upcomingChannel = NotificationChannel(
                CHANNEL_UPCOMING,
                "Upcoming Movie Releases",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Reminders for upcoming movie releases" }

            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY,
                "Daily Recommendations",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Personalized daily movie recommendations" }

            val watchlistChannel = NotificationChannel(
                CHANNEL_WATCHLIST,
                "Watchlist Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Updates on your watchlist movies" }

            notificationManager.createNotificationChannel(upcomingChannel)
            notificationManager.createNotificationChannel(dailyChannel)
            notificationManager.createNotificationChannel(watchlistChannel)
        }
    }

    fun showNotification(channelId: String, title: String, message: String, notificationId: Int = 100) {
        val prefs = context.getSharedPreferences("auth_session", Context.MODE_PRIVATE)
        val databaseHelper = DatabaseHelper(context)
        val userId = prefs.getLong("user_id", -1L)
        if (userId != -1L) {
            val notifPrefs = databaseHelper.getNotificationPreferences(userId)
            val enabled = when (channelId) {
                CHANNEL_UPCOMING -> notifPrefs["reminders"] ?: true
                CHANNEL_DAILY -> notifPrefs["daily_recs"] ?: true
                CHANNEL_WATCHLIST -> notifPrefs["watchlist_updates"] ?: true
                else -> true
            }
            if (!enabled) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(notificationId, builder.build())
        } catch (_: Exception) {}
    }
}
