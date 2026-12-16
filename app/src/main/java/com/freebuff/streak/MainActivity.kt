package com.freebuff.streak

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.freebuff.streak.widget.FreebuffWidgetProvider
import com.freebuff.streak.widget.WidgetUpdater
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var selectedId = "freebuff"
    private var updatingSwitch = false

    private val accents = mapOf(
        "freebuff" to Pair(0xFFFFB43C.toInt(), 0xFFFF7A1A.toInt()),
        "push" to Pair(0xFFC084FC.toInt(), 0xFF9333EA.toInt())
    )
    private val dayLabels = arrayOf("D", "L", "M", "M", "G", "V", "S")
    private val goals = listOf(7, 30, 100)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        for (id in StreakStore.STREAKS) StreakStore.initName(this, id)
        selectedId = StreakStore.selectedStreak(this)
        FreebuffWidgetProvider.scheduleWork(this)
        AppIconManager.update(this)
        wireTabs()
        wireCta()
        wireSettings()
        renderAll()
    }

    override fun onResume() {
        super.onResume()
        renderAll()
        refreshFreebuff()
        refreshPushup()
    }

    private fun wireTabs() {
        findViewById<View>(R.id.tab_freebuff).setOnClickListener { select("freebuff") }
        findViewById<View>(R.id.tab_push).setOnClickListener { select("push") }
    }

    private fun select(id: String) {
        if (id == selectedId) return
        selectedId = id
        StreakStore.setSelectedStreak(this, id)
        renderAll()
    }

    private fun renderAll() {
        renderTabs()
        renderHero()
        renderStats()
        renderCta()
        renderAccount()
        renderSettings()
    }

    private fun renderTabs() {
        val tabs = mapOf("freebuff" to R.id.tab_freebuff, "push" to R.id.tab_push)
        for ((id, viewId) in tabs) {
            val tv = findViewById<TextView>(viewId)
            val selected = id == selectedId
            val (soft, accent) = accents[id]!!
            if (selected) {
                val bg = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(soft, accent))
                bg.cornerRadius = dp(14f).toFloat()
                tv.background = bg
                tv.setTextColor(if (id == "freebuff") 0xFF1C0E02.toInt() else 0xFFFFFFFF.toInt())
            } else {
                tv.background = null
                tv.setTextColor(0xFF98929F.toInt())
            }
        }
    }

    private fun renderHero() {
        val streak = StreakStore.displayStreak(this, selectedId)
        val (soft, _) = accents[selectedId]!!
        val number = findViewById<TextView>(R.id.hero_number)
        number.text = streak.toString()
        number.setTextColor(if (streak > 0) soft else 0xFF3D3A46.toInt())
        val status = findViewById<TextView>(R.id.hero_status)
        status.text = heroStatus()
        status.setTextColor(soft)
        renderWeek()
    }

    private fun heroStatus(): String {
        val last = StreakStore.lastDone(this, selectedId)
        val today = StreakStore.todayKey()
        val yesterday = StreakStore.yesterdayKey()
        return if (selectedId == "freebuff") {
            val token = StreakStore.freebuffToken(this)
            val err = StreakStore.freebuffError(this)
            when {
                token.isEmpty() && StreakStore.freebuffPending(this) -> "Accesso in attesa. Conferma nel browser e torna qui."
                token.isEmpty() -> "Collega Freebuff. Serve una volta sola."
                err.isNotEmpty() -> "Non riesco a leggere Freebuff. Riprovo tra poco."
                last == today -> "Oggi già fatto. A domani."
                last == yesterday -> "Fai oggi per non perdere la streak."
                else -> "Oggi non ancora fatto."
            }
        } else {
            val err = StreakStore.pushupError(this)
            val count = StreakStore.pushupDayCount(this)
            when {
                err.isNotEmpty() && count == 0 -> "Non riesco a leggere Push-up. Tocca Aggiorna."
                last == today -> "Oggi già fatto. A domani."
                last == yesterday -> "Fai oggi per continuare la streak."
                StreakStore.isLost(this, "push") -> "Streak persa, riparti oggi."
                StreakStore.pushupLastSync(this) > 0 && count == 0 -> "Nessun allenamento online. Apri Push-up e tocca Aggiorna."
                else -> "Oggi non ancora fatto."
            }
        }
    }

    private fun usedDays(id: String): Set<String> {
        if (id == "push") return StreakStore.pushupDates(this)
        val streak = StreakStore.displayStreak(this, id)
        if (streak <= 0) return emptySet()
        val last = StreakStore.lastDone(this, id).ifEmpty { return emptySet() }
        val end = runCatching { LocalDate.parse(last) }.getOrNull() ?: return emptySet()
        val out = HashSet<String>()
        val limit = minOf(streak, 60)
        for (i in 0 until limit) out.add(end.minusDays(i.toLong()).toString())
        return out
    }

    private fun renderWeek() {
        val today = LocalDate.now()
        val onDays = usedDays(selectedId)
        val (soft, accent) = accents[selectedId]!!
        for (i in 0..6) {
            val date = today.minusDays((6 - i).toLong())
            val key = date.toString()
            val on = key in onDays
            val isToday = i == 6
            val dot = findViewById<View>(resources.getIdentifier("dot_$i", "id", packageName))
            val g = GradientDrawable()
            g.shape = GradientDrawable.OVAL
            if (on) {
                g.orientation = GradientDrawable.Orientation.TL_BR
                g.colors = intArrayOf(soft, accent)
                if (isToday) g.setStroke(dp(2f), 0xB3FFFFFF.toInt())
            } else {
                g.setColor(0xFF16151D.toInt())
                g.setStroke(dp(1f), if (isToday) 0xFF98929F.toInt() else 0xFF262431.toInt())
            }
            dot.background = g
            val label = findViewById<TextView>(resources.getIdentifier("day_$i", "id", packageName))
            label.text = dayLabels[date.dayOfWeek.value % 7]
            label.setTextColor(if (on || isToday) 0xFF98929F.toInt() else 0xFF6D6878.toInt())
        }
    }

    private fun renderStats() {
        val streak = StreakStore.displayStreak(this, selectedId)
        findViewById<TextView>(R.id.stat_record).text = pluralDays(StreakStore.record(this, selectedId))
        val target = goals.firstOrNull { streak < it }
        findViewById<TextView>(R.id.stat_goal).text =
            if (target != null) pluralDays(target - streak) else "Obiettivo fatto"
        findViewById<TextView>(R.id.total_days).text =
            "Giorni totali: ${StreakStore.totalDays(this, selectedId)}"
    }

    private fun pluralDays(n: Int): String = if (n == 1) "1 giorno" else "$n giorni"

    private fun renderCta() {
        val cta = findViewById<TextView>(R.id.cta_main)
        cta.text = if (selectedId == "freebuff") {
            val token = StreakStore.freebuffToken(this)
            if (token.isEmpty() && !StreakStore.freebuffPending(this)) "Collega Freebuff" else "Aggiorna"
        } else {
            "Aggiorna"
        }
    }

    private fun renderAccount() {
        val tv = findViewById<TextView>(R.id.account_text)
        tv.text = if (selectedId == "freebuff") freebuffAccountText() else pushupAccountText()
    }

    private fun pushupAccountText(): String {
        val at = StreakStore.pushupLastSync(this)
        val err = StreakStore.pushupError(this)
        val count = StreakStore.pushupDayCount(this)
        return when {
            at > 0 -> {
                val whenText = SimpleDateFormat("HH:mm", Locale.ITALIAN).format(Date(at))
                when {
                    err.isNotEmpty() -> "Collegato a Push-up. Ultimo aggiornamento riuscito: $whenText. Ora: $err."
                    count == 0 -> "Nessun allenamento online. Apri l'app Push-up, aspetta la sincronizzazione e tocca \"Aggiorna\"."
                    else -> "Collegato a Push-up. Ultimo aggiornamento: $whenText."
                }
            }
            err.isNotEmpty() -> "Non riesco a leggere Push-up: $err. Tocca \"Aggiorna\"."
            else -> "Tocca \"Aggiorna\" per leggere la streak dall'app Push-up."
        }
    }

    private fun freebuffAccountText(): String {
        val token = StreakStore.freebuffToken(this)
        val at = StreakStore.freebuffLastSync(this)
        val err = StreakStore.freebuffError(this)
        return when {
            token.isNotEmpty() -> {
                val whenText = if (at > 0) SimpleDateFormat("HH:mm", Locale.ITALIAN).format(Date(at)) else "--:--"
                if (err.isNotEmpty()) "Collegato. Ultimo aggiornamento riuscito: $whenText. Ora: $err."
                else "Collegato. Ultimo aggiornamento: $whenText."
            }
            StreakStore.freebuffPending(this) -> "Accesso in attesa. Conferma nel browser e torna qui."
            else -> "Non collegato. Tocca \"Collega Freebuff\" per leggere la streak dal tuo account."
        }
    }

    private fun renderSettings() {
        findViewById<TextView>(R.id.settings_name).text = "Nome: ${StreakStore.getName(this, selectedId)}"
        val sw = findViewById<Switch>(R.id.switch_reminder)
        updatingSwitch = true
        sw.isChecked = StreakStore.reminderEnabled(this, selectedId)
        updatingSwitch = false
        val h = StreakStore.reminderHour(this, selectedId)
        val m = StreakStore.reminderMinute(this, selectedId)
        findViewById<TextView>(R.id.btn_reminder_time).text = String.format("Orario: %02d:%02d", h, m)
    }

    private fun wireSettings() {
        findViewById<View>(R.id.btn_edit_name).setOnClickListener { showEditNameDialog() }
        val timeBtn = findViewById<TextView>(R.id.btn_reminder_time)
        timeBtn.setOnClickListener { showTimePicker(timeBtn) }
        val sw = findViewById<Switch>(R.id.switch_reminder)
        sw.setOnCheckedChangeListener { _, checked ->
            if (updatingSwitch) return@setOnCheckedChangeListener
            if (checked && !ensureNotificationPermission()) {
                updatingSwitch = true
                sw.isChecked = false
                updatingSwitch = false
                return@setOnCheckedChangeListener
            }
            StreakStore.setReminderEnabled(this, selectedId, checked)
            if (checked) ReminderScheduler.schedule(this, selectedId) else ReminderScheduler.cancel(this, selectedId)
        }
    }

    private fun wireCta() {
        findViewById<View>(R.id.cta_main).setOnClickListener {
            if (selectedId == "freebuff") {
                if (StreakStore.freebuffToken(this).isEmpty() && !StreakStore.freebuffPending(this)) {
                    connectFreebuff()
                } else {
                    refreshFreebuff()
                }
            } else {
                refreshPushup()
            }
        }
    }

    private fun refreshFreebuff() {
        FreebuffSync.syncAsync(applicationContext) {
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                onFreebuffUpdated()
            }
        }
    }

    private fun connectFreebuff() {
        findViewById<TextView>(R.id.account_text).text = "Apro il browser per l'accesso a Freebuff..."
        Thread {
            val url = FreebuffSync.startLogin(applicationContext)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (url != null) {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: Exception) {
                        Toast.makeText(this, "Apri questo link nel browser: $url", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this, "Non riesco a contattare Freebuff. Controlla la connessione.", Toast.LENGTH_LONG).show()
                }
                renderAll()
            }
            if (url != null) {
                FreebuffSync.pollUntilToken(applicationContext)
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    onFreebuffUpdated()
                }
            }
        }.start()
    }

    private fun onFreebuffUpdated() {
        renderAll()
        WidgetUpdater.updateAllFor(this, "freebuff")
        WidgetUpdater.updateAllCombined(this)
    }

    private fun refreshPushup() {
        PushupSync.syncAsync(applicationContext) {
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                renderAll()
                WidgetUpdater.updateAllFor(this, "push")
                WidgetUpdater.updateAllCombined(this)
            }
        }
    }

    private fun showEditNameDialog() {
        val id = selectedId
        val input = android.widget.EditText(this)
        input.setText(StreakStore.getName(this, id))
        AlertDialog.Builder(this)
            .setTitle("Cambia nome")
            .setView(input)
            .setPositiveButton("Salva") { _, _ ->
                StreakStore.setName(this, id, input.text.toString())
                renderAll()
                WidgetUpdater.updateAllFor(this, id)
                WidgetUpdater.updateAllCombined(this)
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun showTimePicker(btn: TextView) {
        val id = selectedId
        val h = StreakStore.reminderHour(this, id)
        val m = StreakStore.reminderMinute(this, id)
        TimePickerDialog(this, { _, hour, minute ->
            StreakStore.setReminderTime(this, id, hour, minute)
            btn.text = String.format("Orario: %02d:%02d", hour, minute)
            if (StreakStore.reminderEnabled(this, id)) ReminderScheduler.schedule(this, id)
        }, h, m, true).show()
    }

    private fun ensureNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            return true
        }
        AlertDialog.Builder(this)
            .setTitle("Permesso notifiche")
            .setMessage("Serve per inviare i promemoria giornalieri delle streak.")
            .setPositiveButton("Continua") { _, _ ->
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
            .setNegativeButton("Annulla", null)
            .show()
        return false
    }

    private fun dp(v: Float): Int = (v * resources.displayMetrics.density).toInt()

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
}
