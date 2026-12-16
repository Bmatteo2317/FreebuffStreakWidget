package com.freebuff.streak

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

object PushupSync {
    private const val STREAK_URL = "https://push-up-sigma.vercel.app/api/pushup-streak"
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
        try {
            val c = URL(STREAK_URL).openConnection() as HttpURLConnection
            c.requestMethod = "GET"
            c.connectTimeout = 12000
            c.readTimeout = 12000
            c.setRequestProperty("Accept", "application/json")
            c.setRequestProperty("User-Agent", "FreebuffStreakAndroid")
            val code = c.responseCode
            if (code !in 200..299) {
                c.disconnect()
                StreakStore.setPushupError(ctx, "errore del server Push-up")
                return
            }
            val text = c.inputStream.bufferedReader().use { it.readText() }
            c.disconnect()
            val data = JSONObject(text)
            val arr: JSONArray = data.optJSONArray("days") ?: JSONArray()
            val days = ArrayList<String>()
            for (i in 0 until arr.length()) {
                val v = arr.optString(i, "")
                if (v.isNotEmpty()) days.add(v)
            }
            StreakStore.applyPushupSync(ctx, days)
            StreakStore.setPushupError(ctx, "")
            AppIconManager.update(ctx)
        } catch (_: Exception) {
            StreakStore.setPushupError(ctx, "nessuna connessione")
        }
    }
}
