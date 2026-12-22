package com.example.autoclicker

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("AutoClickPrefs", Context.MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 80, 50, 50)
        }

        val switchActive = Switch(this).apply {
            text = "Auto-Click चालू रखें (ON/OFF)"
            textSize = 18f
            isChecked = prefs.getBoolean("IS_ACTIVE", true)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("IS_ACTIVE", isChecked).apply()
            }
        }

        val lblKeywords = TextView(this).apply {
            text = "\nTarget Button Keywords (कॉमा लगाकर लिखें):"
            textSize = 16f
        }

        val inputKeywords = EditText(this).apply {
            setText(prefs.getString("KEYWORDS", "Start now, Allow, Start, Accept, Share, अभी शुरू करें, अनुमति दें, शुरू करें"))
        }

        val btnSave = Button(this).apply {
            text = "1. Keywords Save करें"
            setOnClickListener {
                prefs.edit().putString("KEYWORDS", inputKeywords.text.toString()).apply()
                Toast.makeText(this@MainActivity, "Saved!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnAccess = Button(this).apply {
            text = "2. Accessibility Service ON करें"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnBattery = Button(this).apply {
            text = "3. Battery Optimization बंद करें"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }

        layout.addView(switchActive)
        layout.addView(lblKeywords)
        layout.addView(inputKeywords)
        layout.addView(btnSave)
        layout.addView(btnAccess)
        layout.addView(btnBattery)
        setContentView(layout)
    }
}
