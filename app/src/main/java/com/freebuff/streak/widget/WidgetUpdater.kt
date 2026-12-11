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
    fun updateWidget(ctx: Context, manager: AppWidgetManager, widgetId: Int) {
        val views = RemoteViews(ctx.packageName, R.layout.widget_streak)
        val number = StreakStore.displayStreak(ctx)
        views.setTextViewText(R.id.streak_number, number.toString())

        val status = StreakStore.statusText(ctx)
        views.setTextViewText(
            R.id.streak_status,
            if (status.isEmpty()) "streak" else status
        )

        val intent = Intent(ctx, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pi)

        manager.updateAppWidget(widgetId, views)
    }

    fun updateAll(ctx: Context) {
        val manager = AppWidgetManager.getInstance(ctx)
        val ids = manager.getAppWidgetIds(ComponentName(ctx, StreakWidgetProvider::class.java))
        for (id in ids) updateWidget(ctx, manager, id)
    }
}
