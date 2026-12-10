package com.freebuff.streak

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Toast.makeText(
            this,
            "Aggiungi il widget dalla schermata Home: tieni premuto -> Widget -> Freebuff Streak.",
            Toast.LENGTH_LONG
        ).show()
        finish()
    }
}
