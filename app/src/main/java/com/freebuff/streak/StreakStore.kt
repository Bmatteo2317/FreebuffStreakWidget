package com.freebuff.streak

import android.content.Context
import java.time.LocalDate

object StreakStore {
    private const val PREFS = "streak"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun todayKey(): String = LocalDate.now().toString()

    fun yesterdayKey(): String = LocalDate.now().minusDays(1).toString()

    fun markDone(ctx: Context) {
        val p = prefs(ctx)
        val today = todayKey()
        val last = p.getString("last_done", "") ?: ""
        val cur = p.getInt("streak", 0)
        val newStreak = when (last) {
            today -> cur
            yesterdayKey() -> cur + 1
            else -> 1
        }
        val newRecord = maxOf(p.getInt("record", 0), newStreak)
        p.edit()
            .putString("last_done", today)
            .putInt("streak", newStreak)
            .putInt("record", newRecord)
            .apply()
    }

    fun displayStreak(ctx: Context): Int {
        val p = prefs(ctx)
        val last = p.getString("last_done", "") ?: ""
        val streak = p.getInt("streak", 0)
        return if (last == todayKey() || last == yesterdayKey()) streak else 0
    }

    fun statusText(ctx: Context): String {
        val last = prefs(ctx).getString("last_done", "") ?: ""
        return if (last == yesterdayKey()) "fai oggi" else ""
    }

    fun record(ctx: Context): Int = prefs(ctx).getInt("record", 0)
}
