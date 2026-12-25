package com.example.autoclicker

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var txtStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("AutoClickPrefs", Context.MODE_PRIVATE)

        val scrollView = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 70, 50, 70)
        }

        txtStatus = TextView(this).apply {
            textSize = 18f
            setPadding(0, 0, 0, 30)
        }

        val switchActive = Switch(this).apply {
            text = "Auto-Click चालू रखें (ON/OFF)"
            textSize = 17f
            isChecked = prefs.getBoolean("IS_ACTIVE", true)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("IS_ACTIVE", isChecked).apply()
            }
        }

        val lblKeywords = TextView(this).apply {
            text = "\nTarget Button Keywords (कॉमा लगाकर लिखें):"
            textSize = 15f
        }

        val defaultKeywords = "Start now, Allow, Start, Accept, Share, Start recording, Start casting, Share screen, अभी शुरू करें, अनुमति दें, शुरू करें"
        val inputKeywords = EditText(this).apply {
            setText(prefs.getString("KEYWORDS", defaultKeywords))
        }

        val btnSave = Button(this).apply {
            text = "1. Keywords Save करें"
            setOnClickListener {
                prefs.edit().putString("KEYWORDS", inputKeywords.text.toString()).apply()
                Toast.makeText(this@MainActivity, "Keywords Saved!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnAppInfo = Button(this).apply {
            text = "2. Restricted Settings खोलें (3 डॉट्स दबाएं)"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
                Toast.makeText(this@MainActivity, "ऊपर 3 डॉट्स दबाकर Allow restricted settings चुनें", Toast.LENGTH_LONG).show()
            }
        }

        val btnAccess = Button(this).apply {
            text = "3. Accessibility Service ON करें"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                Toast.makeText(this@MainActivity, "Installed/Downloaded apps में Smart Auto Clicker को ON करें", Toast.LENGTH_LONG).show()
            }
        }

        val btnBattery = Button(this).apply {
            text = "4. Battery Optimization बंद करें"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }

        layout.addView(txtStatus)
        layout.addView(switchActive)
        layout.addView(lblKeywords)
        layout.addView(inputKeywords)
        layout.addView(btnSave)
        layout.addView(btnAppInfo)
        layout.addView(btnAccess)
        layout.addView(btnBattery)

        scrollView.addView(layout)
        setContentView(scrollView)
    }

    override fun onResume() {
        super.onResume()
        if (isAccessibilityEnabled()) {
            txtStatus.text = "Service Status: ✅ चालू है (ACTIVE)"
            txtStatus.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            txtStatus.text = "Service Status: ❌ बंद है (नीचे से ON करें)"
            txtStatus.setTextColor(Color.parseColor("#C62828"))
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        for (service in enabledServices) {
            if (service.resolveInfo.serviceInfo.packageName == packageName) {
                return true
            }
        }
        return false
    }
}
