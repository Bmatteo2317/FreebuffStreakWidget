package com.freebuff.streak.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.freebuff.streak.R
import java.util.concurrent.TimeUnit

class StreakWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_streak)
            views.setTextViewText(R.id.streak_number, "…")
            appWidgetManager.updateAppWidget(id, views)

            val work = OneTimeWorkRequestBuilder<UpdateWorker>()
                .setInputData(workDataOf(UpdateWorker.KEY_WIDGET_ID to id))
                .build()
            WorkManager.getInstance(context).enqueue(work)
        }
        scheduleWork(context)
    }

    override fun onEnabled(context: Context) {
        scheduleWork(context)
    }

    companion object {
        fun scheduleWork(context: Context) {
            val req = PeriodicWorkRequestBuilder<UpdateWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "streak_update",
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }
    }
}
