package com.freebuff.streak.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.freebuff.streak.MainActivity
import com.freebuff.streak.R
import com.freebuff.streak.StreakStore

object WidgetUpdater {
    fun updateSingle(ctx: Context, streakId: String, manager: AppWidgetManager, widgetId: Int) {
        val views = RemoteViews(ctx.packageName, R.layout.widget_streak)
        val number = StreakStore.displayStreak(ctx, streakId)
        views.setTextViewText(R.id.streak_number, number.toString())
        val color = StreakStore.COLORS[streakId] ?: 0xFFffb43c.toInt()
        views.setTextColor(R.id.streak_number, color)
        val status = StreakStore.statusText(ctx, streakId)
        views.setTextViewText(
            R.id.streak_status,
            if (status.isEmpty()) "streak" else status
        )
        val name = StreakStore.getName(ctx, streakId)
        views.setTextViewText(R.id.streak_label, name)

        val intent = Intent(ctx, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pi)

        manager.updateAppWidget(widgetId, views)
    }

    fun updateAllFor(ctx: Context, streakId: String) {
        val manager = AppWidgetManager.getInstance(ctx)
        val provider = when (streakId) {
            "freebuff" -> com.freebuff.streak.widget.FreebuffWidgetProvider::class.java
            "palestra" -> com.freebuff.streak.widget.PalestraWidgetProvider::class.java
            "playgames" -> com.freebuff.streak.widget.PlayGamesWidgetProvider::class.java
            "push" -> com.freebuff.streak.widget.PushWidgetProvider::class.java
            else -> com.freebuff.streak.widget.FreebuffWidgetProvider::class.java
        }
        val ids = manager.getAppWidgetIds(ComponentName(ctx, provider))
        for (id in ids) updateSingle(ctx, streakId, manager, id)
    }

    fun updateAll(ctx: Context) {
        for (id in StreakStore.STREAKS) updateAllFor(ctx, id)
        updateAllCombined(ctx)
    }

    fun updateAllCombined(ctx: Context) {
        val manager = AppWidgetManager.getInstance(ctx)
        val ids = manager.getAppWidgetIds(ComponentName(ctx, AllStreaksWidgetProvider::class.java))
        for (id in ids) updateCombined(ctx, manager, id)
    }

    fun updateCombined(ctx: Context, manager: AppWidgetManager, widgetId: Int) {
        val views = RemoteViews(ctx.packageName, R.layout.widget_all)
        for ((i, sid) in StreakStore.STREAKS.withIndex()) {
            val num = StreakStore.displayStreak(ctx, sid)
            val tvId = when (i) { 0 -> R.id.all_num_0; 1 -> R.id.all_num_1; 2 -> R.id.all_num_2; else -> R.id.all_num_3 }
            val labelId = when (i) { 0 -> R.id.all_label_0; 1 -> R.id.all_label_1; 2 -> R.id.all_label_2; else -> R.id.all_label_3 }
            views.setTextViewText(tvId, num.toString())
            views.setTextColor(tvId, StreakStore.COLORS[sid] ?: 0xFFFFFFFF.toInt())
            views.setTextViewText(labelId, StreakStore.getName(ctx, sid))
        }
        val intent = Intent(ctx, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.all_root, pi)
        manager.updateAppWidget(widgetId, views)
    }
}
