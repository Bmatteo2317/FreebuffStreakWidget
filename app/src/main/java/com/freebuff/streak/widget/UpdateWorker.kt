package com.freebuff.streak.widget

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.freebuff.streak.AppIconManager
import com.freebuff.streak.FreebuffSync
import com.freebuff.streak.PushupSync

class UpdateWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {
    override fun doWork(): Result {
        FreebuffSync.sync(applicationContext)
        PushupSync.sync(applicationContext)
        AppIconManager.update(applicationContext)
        WidgetUpdater.updateAll(applicationContext)
        return Result.success()
    }
}
