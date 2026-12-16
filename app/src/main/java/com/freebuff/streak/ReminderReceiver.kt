package com.freebuff.streak

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.scheduleAll(context)
            AppIconManager.update(context)
            return
        }
        val id = intent.getStringExtra("streak_id") ?: return
        if (id !in StreakStore.STREAKS) return
        if (StreakStore.displayStreak(context, id) == 0 || StreakStore.statusText(context, id) == "fai oggi") {
            showNotification(context, id)
        }
        ReminderScheduler.schedule(context, id)
    }

    private fun showNotification(context: Context, id: String) {
        val name = StreakStore.getName(context, id)
        val channelId = "streak_reminders"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(channelId) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(channelId, "Promemoria streak", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
        }
        val pi = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Hai fatto $name oggi?")
            .setContentText("Non hai ancora segnato $name per oggi.")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id.hashCode(), notif)
    }
}
