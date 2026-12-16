package com.freebuff.streak

import android.content.Context
import java.time.LocalDate

object StreakStore {
    private const val PREFS = "streak"

    val STREAKS = listOf("freebuff", "push")
    val DEFAULT_NAMES = mapOf(
        "freebuff" to "Freebuff",
        "push" to "Push"
    )
    val COLORS = mapOf(
        "freebuff" to 0xFFffb43c.toInt(),
        "push" to 0xFFc084fc.toInt()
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

    fun lastDone(ctx: Context, id: String): String = prefs(ctx).getString("${id}_last_done", "") ?: ""

    fun selectedStreak(ctx: Context): String {
        val v = prefs(ctx).getString("ui_selected", "freebuff") ?: "freebuff"
        return if (v in STREAKS) v else "freebuff"
    }

    fun setSelectedStreak(ctx: Context, id: String) {
        prefs(ctx).edit().putString("ui_selected", id).apply()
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

    fun freebuffToken(ctx: Context): String = prefs(ctx).getString("fb_token", "") ?: ""

    fun setFreebuffToken(ctx: Context, token: String, email: String) {
        prefs(ctx).edit()
            .putString("fb_token", token)
            .putString("fb_email", email)
            .putBoolean("fb_pending", false)
            .putString("fb_pending_fp", "")
            .putString("fb_pending_hash", "")
            .putString("fb_pending_expires", "")
            .apply()
    }

    fun clearFreebuffToken(ctx: Context) {
        prefs(ctx).edit().remove("fb_token").apply()
    }

    fun freebuffEmail(ctx: Context): String = prefs(ctx).getString("fb_email", "") ?: ""

    fun freebuffFingerprint(ctx: Context): String = prefs(ctx).getString("fb_fp", "") ?: ""

    fun setFreebuffFingerprint(ctx: Context, value: String) {
        prefs(ctx).edit().putString("fb_fp", value).apply()
    }

    fun freebuffPending(ctx: Context): Boolean = prefs(ctx).getBoolean("fb_pending", false)

    fun setFreebuffPending(ctx: Context, pending: Boolean, fp: String, hash: String, expiresAt: String) {
        prefs(ctx).edit()
            .putBoolean("fb_pending", pending)
            .putString("fb_pending_fp", fp)
            .putString("fb_pending_hash", hash)
            .putString("fb_pending_expires", expiresAt)
            .apply()
    }

    fun clearFreebuffPending(ctx: Context) {
        prefs(ctx).edit()
            .putBoolean("fb_pending", false)
            .putString("fb_pending_fp", "")
            .putString("fb_pending_hash", "")
            .putString("fb_pending_expires", "")
            .apply()
    }

    fun freebuffPendingFingerprint(ctx: Context): String = prefs(ctx).getString("fb_pending_fp", "") ?: ""

    fun freebuffPendingHash(ctx: Context): String = prefs(ctx).getString("fb_pending_hash", "") ?: ""

    fun freebuffPendingExpires(ctx: Context): String = prefs(ctx).getString("fb_pending_expires", "") ?: ""

    fun freebuffLastSync(ctx: Context): Long = prefs(ctx).getLong("fb_last_sync", 0L)

    fun freebuffError(ctx: Context): String = prefs(ctx).getString("fb_error", "") ?: ""

    fun setFreebuffError(ctx: Context, message: String) {
        prefs(ctx).edit().putString("fb_error", message).apply()
    }

    fun applyFreebuffSync(ctx: Context, streak: Int, todayUsed: Boolean, lastUsageDate: String) {
        val p = prefs(ctx)
        val today = todayKey()
        val prevLast = p.getString("freebuff_last_done", "") ?: ""
        val lastDone = when {
            todayUsed -> today
            lastUsageDate.isNotEmpty() -> lastUsageDate
            else -> ""
        }
        var total = p.getInt("freebuff_total", 0)
        if (todayUsed && prevLast != today) total += 1
        total = maxOf(total, streak)
        val record = maxOf(p.getInt("freebuff_record", 0), streak)
        val edit = p.edit()
            .putInt("freebuff_streak", streak)
            .putInt("freebuff_record", record)
            .putInt("freebuff_total", total)
            .putLong("fb_last_sync", System.currentTimeMillis())
        if (lastDone.isNotEmpty()) edit.putString("freebuff_last_done", lastDone) else edit.remove("freebuff_last_done")
        edit.apply()
    }

    fun pushupLastSync(ctx: Context): Long = prefs(ctx).getLong("pu_last_sync", 0L)

    fun pushupError(ctx: Context): String = prefs(ctx).getString("pu_error", "") ?: ""

    fun pushupDayCount(ctx: Context): Int = prefs(ctx).getInt("pu_days", 0)

    fun pushupDates(ctx: Context): Set<String> {
        val raw = prefs(ctx).getString("pu_dates", "") ?: ""
        return raw.split(",").filter { it.isNotEmpty() }.toSet()
    }

    fun setPushupError(ctx: Context, message: String) {
        prefs(ctx).edit().putString("pu_error", message).apply()
    }

    fun applyPushupSync(ctx: Context, days: List<String>) {
        val p = prefs(ctx)
        val today = LocalDate.now()
        val valid = days
            .filter { it.matches(Regex("""\d{4}-\d{2}-\d{2}""")) && it >= "2020-01-01" }
            .filter { runCatching { LocalDate.parse(it) }.isSuccess }
            .toSortedSet()
        var cur = today
        if (!valid.contains(cur.toString())) cur = cur.minusDays(1)
        var streak = 0
        while (valid.contains(cur.toString())) {
            streak++
            cur = cur.minusDays(1)
        }
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (s in valid) {
            val d = LocalDate.parse(s)
            run = if (prev != null && prev!!.plusDays(1) == d) run + 1 else 1
            best = maxOf(best, run)
            prev = d
        }
        val todayKey = today.toString()
        val past = valid.filter { it <= todayKey }
        val lastDone = past.lastOrNull() ?: ""
        val total = past.size
        val edit = p.edit()
            .putInt("push_streak", streak)
            .putInt("push_record", maxOf(p.getInt("push_record", 0), best))
            .putInt("push_total", maxOf(p.getInt("push_total", 0), total))
            .putInt("pu_days", total)
            .putString("pu_dates", past.joinToString(","))
            .putLong("pu_last_sync", System.currentTimeMillis())
        if (todayKey in valid) edit.putString("push_last_done", todayKey)
        else if (lastDone.isNotEmpty()) edit.putString("push_last_done", lastDone)
        else edit.remove("push_last_done")
        edit.apply()
    }
}
