package com.freebuff.streak.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.freebuff.streak.R
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class UpdateWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {

    override fun doWork(): Result {
        val widgetId = inputData.getInt(KEY_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val manager = AppWidgetManager.getInstance(applicationContext)
        val ids = if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            intArrayOf(widgetId)
        } else {
            manager.getAppWidgetIds(ComponentName(applicationContext, StreakWidgetProvider::class.java))
        }

        val streak = fetchStreak()
        val label = if (streak == 1) "giorno" else "giorni"

        for (id in ids) {
            val views = RemoteViews(applicationContext.packageName, R.layout.widget_streak)
            views.setTextViewText(R.id.streak_number, streak.toString())
            views.setTextViewText(R.id.streak_label, label)
            manager.updateAppWidget(id, views)
        }
        return Result.success()
    }

    private fun fetchStreak(): Int {
        return try {
            val conn = URL("https://streakfreebuff.vercel.app/api/streak").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            val text = conn.inputStream.bufferedReader().readText()
            JSONObject(text).optInt("streak", 0)
        } catch (e: Exception) {
            0
        }
    }

    companion object {
        const val KEY_WIDGET_ID = "widget_id"
    }
}
