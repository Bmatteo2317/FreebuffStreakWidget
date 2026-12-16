package com.freebuff.streak

import android.content.Context
import java.time.LocalDate

object StreakStore {
    private const val PREFS = "streak"

    val STREAKS = listOf("freebuff", "palestra", "playgames", "push")
    val DEFAULT_NAMES = mapOf(
        "freebuff" to "Freebuff",
        "palestra" to "Palestra",
        "playgames" to "Play Games",
        "push" to "Push"
    )
    val COLORS = mapOf(
        "freebuff" to 0xFFffb43c.toInt(),
        "palestra" to 0xFF4caf50.toInt(),
        "playgames" to 0xFF2196f3.toInt(),
        "push" to 0xFFab47bc.toInt()
    )

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun todayKey(): String = LocalDate.now().toString()
    fun yesterdayKey(): String = LocalDate.now().minusDays(1).toString()

    fun initName(ctx: Context, id: String) {
        val p = prefs(ctx)
        if (!p.contains("${id}_name")) {
            p.edit().putString("${id}_name", DEFAULT_NAMES[id] ?: id).apply()
        }
    }

    fun getName(ctx: Context, id: String): String {
        initName(ctx, id)
        return prefs(ctx).getString("${id}_name", DEFAULT_NAMES[id]) ?: (DEFAULT_NAMES[id] ?: id)
    }

    fun setName(ctx: Context, id: String, name: String) {
        prefs(ctx).edit().putString("${id}_name", name.ifBlank { DEFAULT_NAMES[id] ?: id }).apply()
    }

    fun markDone(ctx: Context, id: String) {
        val p = prefs(ctx)
        val today = todayKey()
        val last = p.getString("${id}_last_done", "") ?: ""
        val cur = p.getInt("${id}_streak", 0)
        val newStreak = when (last) {
            today -> cur
            yesterdayKey() -> cur + 1
            else -> 1
        }
        val newRecord = maxOf(p.getInt("${id}_record", 0), newStreak)
        val total = p.getInt("${id}_total", 0) + if (last == today) 0 else 1
        p.edit()
            .putString("${id}_last_done", today)
            .putInt("${id}_streak", newStreak)
            .putInt("${id}_record", newRecord)
            .putInt("${id}_total", total)
            .apply()
    }

    fun displayStreak(ctx: Context, id: String): Int {
        val p = prefs(ctx)
        val last = p.getString("${id}_last_done", "") ?: ""
        val streak = p.getInt("${id}_streak", 0)
        return if (last == todayKey() || last == yesterdayKey()) streak else 0
    }

    fun statusText(ctx: Context, id: String): String {
        val p = prefs(ctx)
        val last = p.getString("${id}_last_done", "") ?: ""
        return when {
            last == yesterdayKey() -> "fai oggi"
            last.isNotEmpty() && last != todayKey() && last != yesterdayKey() -> "streak persa, riparti oggi"
            else -> ""
        }
    }

    fun isLost(ctx: Context, id: String): Boolean {
        val last = prefs(ctx).getString("${id}_last_done", "") ?: ""
        return last.isNotEmpty() && last != todayKey() && last != yesterdayKey()
    }

    fun record(ctx: Context, id: String): Int = prefs(ctx).getInt("${id}_record", 0)

    fun totalDays(ctx: Context, id: String): Int = prefs(ctx).getInt("${id}_total", 0)

    fun totalDaysAll(ctx: Context): Int = STREAKS.sumOf { totalDays(ctx, it) }

    fun bestStreak(ctx: Context): Int = STREAKS.maxOf { record(ctx, it) }

    fun anyDoneToday(ctx: Context): Boolean {
        val today = todayKey()
        val p = prefs(ctx)
        return STREAKS.any { (p.getString("${it}_last_done", "") ?: "") == today }
    }

    fun reminderEnabled(ctx: Context, id: String): Boolean =
        prefs(ctx).getBoolean("${id}_reminder", false)

    fun setReminderEnabled(ctx: Context, id: String, enabled: Boolean) {
        prefs(ctx).edit().putBoolean("${id}_reminder", enabled).apply()
    }

    fun reminderHour(ctx: Context, id: String): Int =
        prefs(ctx).getInt("${id}_reminder_hour", 20)

    fun reminderMinute(ctx: Context, id: String): Int =
        prefs(ctx).getInt("${id}_reminder_minute", 0)

    fun setReminderTime(ctx: Context, id: String, hour: Int, minute: Int) {
        prefs(ctx).edit()
            .putInt("${id}_reminder_hour", hour)
            .putInt("${id}_reminder_minute", minute)
            .apply()
    }
}
