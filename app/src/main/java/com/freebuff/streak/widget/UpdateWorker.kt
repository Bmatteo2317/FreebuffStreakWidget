package com.freebuff.streak.widget

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class UpdateWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {
    override fun doWork(): Result {
        WidgetUpdater.updateAll(applicationContext)
        return Result.success()
    }
}
