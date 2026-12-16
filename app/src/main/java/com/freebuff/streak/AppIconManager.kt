package com.freebuff.streak

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconManager {
    private const val DEFAULT_ALIAS = "com.freebuff.streak.MainActivityDefault"
    private const val DONE_ALIAS = "com.freebuff.streak.MainActivityDone"

    fun update(ctx: Context) {
        val done = StreakStore.anyDoneToday(ctx)
        if (done) {
            setEnabled(ctx, DONE_ALIAS, true)
            setEnabled(ctx, DEFAULT_ALIAS, false)
        } else {
            setEnabled(ctx, DEFAULT_ALIAS, true)
            setEnabled(ctx, DONE_ALIAS, false)
        }
    }

    private fun setEnabled(ctx: Context, name: String, enabled: Boolean) {
        val pm = ctx.packageManager
        val component = ComponentName(ctx.packageName, name)
        val desired = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        try {
            if (pm.getComponentEnabledSetting(component) != desired) {
                pm.setComponentEnabledSetting(component, desired, PackageManager.DONT_KILL_APP)
            }
        } catch (_: Exception) {
        }
    }
}
