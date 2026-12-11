package com.freebuff.streak.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

open class FreebuffWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) WidgetUpdater.updateSingle(context, "freebuff", appWidgetManager, id)
        scheduleWork(context)
    }
    override fun onEnabled(context: Context) { scheduleWork(context) }
    companion object {
        fun scheduleWork(context: Context) {
            val req = PeriodicWorkRequestBuilder<UpdateWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("streak_update", ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}
