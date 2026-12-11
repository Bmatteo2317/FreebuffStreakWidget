package com.freebuff.streak

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.freebuff.streak.widget.WidgetUpdater

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        render()
        findViewById<Button>(R.id.done_button).setOnClickListener {
            StreakStore.markDone(this)
            render()
            WidgetUpdater.updateAll(this)
        }
    }

    private fun render() {
        findViewById<TextView>(R.id.streak_number).text = StreakStore.displayStreak(this).toString()
        findViewById<TextView>(R.id.streak_status).text = StreakStore.statusText(this).ifEmpty { "streak" }
        findViewById<TextView>(R.id.record_text).text = "Record: ${StreakStore.record(this)}"
    }
}
