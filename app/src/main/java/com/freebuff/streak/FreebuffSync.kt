package com.freebuff.streak

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

object FreebuffSync {
    private const val LOGIN_BASE = "https://freebuff.com"
    private const val API_BASE = "https://www.codebuff.com"
    private val running = AtomicBoolean(false)

    fun syncAsync(ctx: Context, onDone: () -> Unit = {}) {
        if (!running.compareAndSet(false, true)) return
        val app = ctx.applicationContext
        Thread {
            try {
                sync(app)
            } catch (_: Exception) {
            } finally {
                running.set(false)
                onDone()
            }
        }.start()
    }

    fun sync(ctx: Context) {
        val token = StreakStore.freebuffToken(ctx)
        if (token.isEmpty()) {
            if (StreakStore.freebuffPending(ctx)) pollLoginOnce(ctx)
            if (StreakStore.freebuffToken(ctx).isEmpty()) return
        }
        fetchStreak(ctx, StreakStore.freebuffToken(ctx))
    }

    fun startLogin(ctx: Context): String? {
        try {
            val fp = StreakStore.freebuffFingerprint(ctx).ifEmpty {
                UUID.randomUUID().toString().also { StreakStore.setFreebuffFingerprint(ctx, it) }
            }
            val body = JSONObject().put("fingerprintId", fp).toString()
            val conn = open("$LOGIN_BASE/api/auth/cli/code", "POST")
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return null
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val data = JSONObject(text)
            val loginUrl = str(data, "loginUrl")
            val hash = str(data, "fingerprintHash")
            val expiresAt = str(data, "expiresAt")
            if (loginUrl.isEmpty() || hash.isEmpty() || expiresAt.isEmpty()) return null
            val fpId = str(data, "fingerprintId").ifEmpty { fp }
            StreakStore.setFreebuffPending(ctx, true, fpId, hash, expiresAt)
            return loginUrl
        } catch (_: Exception) {
            return null
        }
    }

    fun pollUntilToken(ctx: Context) {
        val deadline = System.currentTimeMillis() + 5 * 60 * 1000L
        while (System.currentTimeMillis() < deadline) {
            val ended = pollLoginOnce(ctx)
            if (ended) break
            try {
                Thread.sleep(2500)
            } catch (_: InterruptedException) {
                break
            }
        }
        if (StreakStore.freebuffToken(ctx).isNotEmpty()) {
            fetchStreak(ctx, StreakStore.freebuffToken(ctx))
        }
    }

    private fun pollLoginOnce(ctx: Context): Boolean {
        if (!StreakStore.freebuffPending(ctx)) return true
        val fp = StreakStore.freebuffPendingFingerprint(ctx)
        val hash = StreakStore.freebuffPendingHash(ctx)
        val expiresAt = StreakStore.freebuffPendingExpires(ctx)
        if (fp.isEmpty() || hash.isEmpty() || expiresAt.isEmpty()) {
            StreakStore.clearFreebuffPending(ctx)
            return true
        }
        try {
            val query = "fingerprintId=${enc(fp)}&fingerprintHash=${enc(hash)}&expiresAt=${enc(expiresAt)}"
            val conn = open("$LOGIN_BASE/api/auth/cli/status?$query", "GET")
            val code = conn.responseCode
            if (code == 401) {
                conn.disconnect()
                return false
            }
            if (code !in 200..299) {
                conn.disconnect()
                return false
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val data = JSONObject(text)
            val user = data.optJSONObject("user")
            val token = str(user, "authToken").ifEmpty { str(user, "auth_token") }.ifEmpty { str(data, "authToken") }
            if (token.isNotEmpty()) {
                StreakStore.setFreebuffToken(ctx, token, str(user, "email"))
                return true
            }
            return false
        } catch (_: Exception) {
            return false
        }
    }

    private fun fetchStreak(ctx: Context, token: String) {
        try {
            val conn = open("$API_BASE/api/v1/freebuff/streak", "GET")
            conn.setRequestProperty("Authorization", "Bearer $token")
            val code = conn.responseCode
            if (code == 401 || code == 403) {
                conn.disconnect()
                StreakStore.clearFreebuffToken(ctx)
                StreakStore.setFreebuffError(ctx, "accesso scaduto, ricollega Freebuff")
                return
            }
            if (code !in 200..299) {
                conn.disconnect()
                StreakStore.setFreebuffError(ctx, "errore del server Freebuff")
                return
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val data = JSONObject(text)
            val rawStreak = data.optDouble("streak", 0.0)
            val streak = if (!rawStreak.isNaN() && rawStreak > 0) rawStreak.toInt() else 0
            val rawToday = data.opt("todayUsed")
            val todayUsed = when (rawToday) {
                is Boolean -> rawToday
                is Number -> rawToday.toDouble() > 0
                is String -> rawToday == "true" || (rawToday.toDoubleOrNull() ?: 0.0) > 0
                else -> false
            }
            val lastUsage = str(data, "lastUsageDate").take(10)
            StreakStore.applyFreebuffSync(ctx, streak, todayUsed, lastUsage)
            StreakStore.setFreebuffError(ctx, "")
            AppIconManager.update(ctx)
        } catch (_: Exception) {
            StreakStore.setFreebuffError(ctx, "nessuna connessione")
        }
    }

    private fun open(url: String, method: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 12000
        c.readTimeout = 12000
        c.setRequestProperty("Accept", "application/json")
        c.setRequestProperty("User-Agent", "FreebuffStreakAndroid")
        return c
    }

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun str(obj: JSONObject?, key: String): String {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return ""
        return obj.opt(key)?.toString() ?: ""
    }
}
