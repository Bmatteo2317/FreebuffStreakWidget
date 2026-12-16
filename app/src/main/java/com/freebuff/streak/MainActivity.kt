package com.freebuff.streak

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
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
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val ids = listOf("freebuff", "palestra", "playgames", "push")
    private val prefixes = mapOf("freebuff" to "fb", "palestra" to "pa", "playgames" to "pg", "push" to "pu")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        for (id in ids) StreakStore.initName(this, id)
        FreebuffWidgetProvider.scheduleWork(this)
        AppIconManager.update(this)
        renderAll()
        wireButtons()
        wireReminders()
    }

    override fun onResume() {
        super.onResume()
        renderAll()
        refreshFreebuff()
        refreshPushup()
    }

    private fun renderAll() {
        for (id in ids) renderCard(id)
        findViewById<TextView>(R.id.total_days).text = "Giorni fatti in tutto: ${StreakStore.totalDaysAll(this)}"
        findViewById<TextView>(R.id.best_streak).text = "Streak migliore: ${StreakStore.bestStreak(this)}"
    }

    private fun renderCard(id: String) {
        val p = prefixes[id]!!
        findViewById<TextView>(resources.getIdentifier("${p}_name", "id", packageName)).text = StreakStore.getName(this, id)
        findViewById<TextView>(resources.getIdentifier("${p}_number", "id", packageName)).text = StreakStore.displayStreak(this, id).toString()
        findViewById<TextView>(resources.getIdentifier("${p}_record", "id", packageName)).text = "Record: ${StreakStore.record(this, id)}"
        val status = StreakStore.statusText(this, id)
        val statusView = findViewById<TextView>(resources.getIdentifier("${p}_status", "id", packageName))
        statusView.text = status
        statusView.visibility = if (status.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
        if (id == "freebuff") {
            renderFreebuffAccount()
            val doneBtn = findViewById<Button>(R.id.fb_done)
            val token = StreakStore.freebuffToken(this)
            doneBtn.text = if (token.isEmpty()) "Collega Freebuff" else "Aggiorna"
        }
        if (id == "push") {
            renderPushupAccount()
            findViewById<Button>(R.id.pu_done).text = "Aggiorna"
        }
    }

    private fun renderPushupAccount() {
        val tv = findViewById<TextView>(R.id.pu_account)
        val at = StreakStore.pushupLastSync(this)
        val err = StreakStore.pushupError(this)
        val count = StreakStore.pushupDayCount(this)
        tv.text = when {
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

    private fun renderFreebuffAccount() {
        val tv = findViewById<TextView>(R.id.fb_account)
        val token = StreakStore.freebuffToken(this)
        val at = StreakStore.freebuffLastSync(this)
        val err = StreakStore.freebuffError(this)
        tv.text = when {
            token.isNotEmpty() -> {
                val whenText = if (at > 0) SimpleDateFormat("HH:mm", Locale.ITALIAN).format(Date(at)) else "--:--"
                if (err.isNotEmpty()) "Collegato. Ultimo aggiornamento riuscito: $whenText. Ora: $err."
                else "Collegato. Ultimo aggiornamento: $whenText."
            }
            StreakStore.freebuffPending(this) -> "Accesso in attesa. Conferma nel browser e torna qui."
            else -> "Non collegato. Tocca \"Collega Freebuff\" per leggere la streak dal tuo account."
        }
    }

    private fun wireButtons() {
        for (id in ids) {
            val p = prefixes[id]!!
            val doneBtn = findViewById<Button>(resources.getIdentifier("${p}_done", "id", packageName))
            doneBtn.setOnClickListener {
                if (id == "freebuff") {
                    if (StreakStore.freebuffToken(this).isEmpty() && !StreakStore.freebuffPending(this)) {
                        connectFreebuff()
                    } else {
                        refreshFreebuff()
                    }
                } else if (id == "push") {
                    refreshPushup()
                } else {
                    StreakStore.markDone(this, id)
                    AppIconManager.update(this)
                    renderAll()
                    WidgetUpdater.updateAllFor(this, id)
                    WidgetUpdater.updateAllCombined(this)
                }
            }
            val editBtn = findViewById<Button>(resources.getIdentifier("${p}_edit", "id", packageName))
            editBtn.setOnClickListener { showEditNameDialog(id) }
            val timeBtn = findViewById<Button>(resources.getIdentifier("${p}_time", "id", packageName))
            timeBtn.setOnClickListener { showTimePicker(id, timeBtn) }
            updateTimeLabel(id, timeBtn)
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
        findViewById<TextView>(R.id.fb_account).text = "Apro il browser per l'accesso a Freebuff..."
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
                renderFreebuffAccount()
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

    private fun wireReminders() {
        for (id in ids) {
            val p = prefixes[id]!!
            val sw = findViewById<Switch>(resources.getIdentifier("${p}_switch", "id", packageName))
            sw.isChecked = StreakStore.reminderEnabled(this, id)
            sw.setOnCheckedChangeListener { _, checked ->
                if (checked && !ensureNotificationPermission()) {
                    sw.isChecked = false
                    return@setOnCheckedChangeListener
                }
                StreakStore.setReminderEnabled(this, id, checked)
                if (checked) ReminderScheduler.schedule(this, id) else ReminderScheduler.cancel(this, id)
            }
        }
    }

    private fun showEditNameDialog(id: String) {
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

    private fun showTimePicker(id: String, btn: Button) {
        val h = StreakStore.reminderHour(this, id)
        val m = StreakStore.reminderMinute(this, id)
        TimePickerDialog(this, { _, hour, minute ->
            StreakStore.setReminderTime(this, id, hour, minute)
            updateTimeLabel(id, btn)
            if (StreakStore.reminderEnabled(this, id)) ReminderScheduler.schedule(this, id)
        }, h, m, true).show()
    }

    private fun updateTimeLabel(id: String, btn: Button) {
        val h = StreakStore.reminderHour(this, id)
        val m = StreakStore.reminderMinute(this, id)
        btn.text = String.format("Orario: %02d:%02d", h, m)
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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
}
