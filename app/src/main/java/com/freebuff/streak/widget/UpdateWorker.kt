package com.freebuff.streak.widget

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.freebuff.streak.AppIconManager

class UpdateWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {
    override fun doWork(): Result {
        AppIconManager.update(applicationContext)
        WidgetUpdater.updateAll(applicationContext)
        return Result.success()
    }
}
