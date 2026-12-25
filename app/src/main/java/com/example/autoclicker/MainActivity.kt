package com.example.autoclicker

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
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

    private lateinit var lockScreenLayout: LinearLayout
    private lateinit var mainAppScrollView: ScrollView
    private lateinit var txtLockTitle: TextView
    private lateinit var txtLockGuide: TextView
    private lateinit var btnWizardAction: Button
    private var restrictedStepDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("AutoClickPrefs", Context.MODE_PRIVATE)
        restrictedStepDone = prefs.getBoolean("RESTRICTED_DONE", false)

        // मुख्य कंटेनर जिसमें Lock Screen और Main App दोनों रहेंगे
        val rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // ==========================================
        // 1. LOCK SCREEN (जब तक सेटिंग्स ON न हों)
        // ==========================================
        lockScreenLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 80, 60, 80)
            setBackgroundColor(Color.parseColor("#FEF2F2"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val lockIcon = TextView(this).apply {
            text = "🔒"
            textSize = 48f
            gravity = Gravity.CENTER
        }

        txtLockTitle = TextView(this).apply {
            text = "ऐप लॉक है: सेटिंग्स ON करें"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#991B1B"))
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }

        txtLockGuide = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.parseColor("#374151"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }

        btnWizardAction = Button(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(40, 35, 40, 35)
        }

        lockScreenLayout.addView(lockIcon)
        lockScreenLayout.addView(txtLockTitle)
        lockScreenLayout.addView(txtLockGuide)
        lockScreenLayout.addView(btnWizardAction)

        // ==========================================
        // 2. MAIN APP SCREEN (सभी सेटिंग्स ON होने के बाद)
        // ==========================================
        mainAppScrollView = ScrollView(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 70, 50, 70)
        }

        val appHeader = TextView(this).apply {
            text = "✅ Smart Auto Clicker (Active)"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#166534"))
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
            text = "Keywords Save करें"
            setOnClickListener {
                prefs.edit().putString("KEYWORDS", inputKeywords.text.toString()).apply()
                Toast.makeText(this@MainActivity, "Keywords Saved!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnReopenSettings = Button(this).apply {
            text = "Accessibility Settings दोबारा खोलें"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        mainLayout.addView(appHeader)
        mainLayout.addView(switchActive)
        mainLayout.addView(lblKeywords)
        mainLayout.addView(inputKeywords)
        mainLayout.addView(btnSave)
        mainLayout.addView(btnReopenSettings)

        mainAppScrollView.addView(mainLayout)

        rootContainer.addView(lockScreenLayout)
        rootContainer.addView(mainAppScrollView)
        setContentView(rootContainer)
    }

    override fun onResume() {
        super.onResume()
        checkPermissionsAndGateApp()
    }

    private fun checkPermissionsAndGateApp() {
        val prefs = getSharedPreferences("AutoClickPrefs", Context.MODE_PRIVATE)
        val accessOn = isAccessibilityEnabled()
        val batteryIgnored = isBatteryOptimizationIgnored()

        if (accessOn && batteryIgnored) {
            // सभी परमिशन्स मिल गईं -> लॉक हटाएं और असली ऐप दिखाएं
            lockScreenLayout.visibility = View.GONE
            mainAppScrollView.visibility = View.VISIBLE
            return
        }

        // कोई परमिशन बाकी है -> मुख्य ऐप छिपाएं और लॉक स्क्रीन दिखाएं
        mainAppScrollView.visibility = View.GONE
        lockScreenLayout.visibility = View.VISIBLE

        if (!accessOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !restrictedStepDone) {
            // Step 1: Android 13+ Restricted Settings
            txtLockTitle.text = "स्टेप 1 / 3: सुरक्षा अनुमति दें"
            txtLockGuide.text = "बिना सेटिंग चालू किए ऐप आगे नहीं बढ़ेगा।\n\nनीचे बटन दबाएं -> ऊपर दाईं ओर 3 डॉट्स (⋮) दबाएं -> 'Allow restricted settings' चुनें और वापस आएं।"
            btnWizardAction.text = "Step 1: Restricted Settings खोलें"
            btnWizardAction.setBackgroundColor(Color.parseColor("#2563EB"))
            btnWizardAction.setOnClickListener {
                restrictedStepDone = true
                prefs.edit().putBoolean("RESTRICTED_DONE", true).apply()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        } else if (!accessOn) {
            // Step 2: Accessibility Service ON
            txtLockTitle.text = "स्टेप 2 / 3: Accessibility चालू करें"
            txtLockGuide.text = "ऐप खोलने के लिए Accessibility Service अनिवार्य है।\n\nनीचे बटन दबाएं -> 'Installed/Downloaded apps' में जाकर 'Smart Auto Clicker' को ON करें।"
            btnWizardAction.text = "Step 2: Accessibility ON करें"
            btnWizardAction.setBackgroundColor(Color.parseColor("#D97706"))
            btnWizardAction.setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        } else if (!batteryIgnored) {
            // Step 3: Battery Optimization
            txtLockTitle.text = "स्टेप 3 / 3: बैकग्राउंड सुरक्षा"
            txtLockGuide.text = "ताकि फोन ऐप को बंद न करे, नीचे बटन दबाकर 'Allow' चुनें। इसके तुरंत बाद ऐप खुल जाएगा।"
            btnWizardAction.text = "Step 3: Battery Optimization बंद करें"
            btnWizardAction.setBackgroundColor(Color.parseColor("#7C3AED"))
            btnWizardAction.setOnClickListener {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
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

    private fun isBatteryOptimizationIgnored(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(packageName)
        } else {
            true
        }
    }
}
