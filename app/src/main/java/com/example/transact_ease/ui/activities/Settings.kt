package com.example.transact_ease.ui.activities

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.App
import com.example.transact_ease.R
import com.example.transact_ease.utils.TranslationHelper
import com.example.transact_ease.utils.ThemePreferences

class Settings : AppCompatActivity() {
    private lateinit var radioGroupTheme: RadioGroup
    private lateinit var radioLightTheme: RadioButton
    private lateinit var radioDarkTheme: RadioButton
    private lateinit var radioSystemTheme: RadioButton
    private lateinit var spinnerLanguage: Spinner
    private lateinit var translationHelper: TranslationHelper
    private lateinit var progressDialog: ProgressDialog
    private var isThemeChanging = false
    private var currentLanguage = ""
    private var isFirstTranslation = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        // Initialize progress dialog
        progressDialog = ProgressDialog(this).apply {
            setMessage("Downloading translation model...")
            setCancelable(false)
        }

        // Initialize translation helper
        translationHelper = TranslationHelper()

        // Initialize UI components
        initializeThemeControls()
        currentLanguage = App.getLanguage(this)
        setupLanguageSpinner()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnSaveSettings).setOnClickListener {
            saveSettings()
        }

        // Initial translation of UI elements
        translateUI(currentLanguage)
    }

    private fun setupLanguageSpinner() {
        spinnerLanguage = findViewById(R.id.spinnerLanguage)

        val languages = arrayOf("English", "हिंदी", "मराठी")
        val languageCodes = arrayOf("en", "hi", "mr")

        ArrayAdapter(this, android.R.layout.simple_spinner_item, languages).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerLanguage.adapter = adapter
        }

        // Set current selection
        val currentIndex = languageCodes.indexOf(App.getLanguage(this))
        if (currentIndex != -1) {
            spinnerLanguage.setSelection(currentIndex)
        }

        spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedLangCode = languageCodes[position]
                if (selectedLangCode != currentLanguage) {
                    currentLanguage = selectedLangCode
                    translateUI(selectedLangCode)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun translateUI(targetLanguageCode: String) {
        if (isFirstTranslation) {
            progressDialog.show()
            isFirstTranslation = false
        }

        // Initialize translator for English to the selected language
        translationHelper.initializeTranslator("en", targetLanguageCode)

        // Translate all text views in the layout
        translateTextView(R.id.textViewSettings, "Settings")
        translateTextView(R.id.textViewLanguageSettings, "Language Settings")
        translateTextView(R.id.textViewThemeSettings, "Theme Settings")
        translateTextView(R.id.textViewHardwareSettings, "Hardware Settings")
        translateTextView(R.id.textViewSecuritySettings, "Security Settings")
        translateTextView(R.id.btnSaveSettings, "Save Settings")
        translateTextView(R.id.radioLightTheme, "Light Theme")
        translateTextView(R.id.radioDarkTheme, "Dark Theme")
        translateTextView(R.id.radioSystemTheme, "System Theme")
        translateTextView(R.id.textViewNfcLimit, "NFC Payment Limit")
        translateTextView(R.id.switchCashDrawer, "Enable Cash Drawer")
        translateTextView(R.id.switchTwoFactor, "Two-Factor Authentication")
        translateTextView(R.id.switchBiometricLogin, "Biometric Login")
        translateTextView(R.id.textViewAppName, "APOS SmartCard")

        // Dismiss progress dialog after all translations are initiated
        progressDialog.dismiss()
    }

    private fun translateTextView(textViewId: Int, defaultText: String) {
        val textView = findViewById<TextView>(textViewId)
        translationHelper.translateText(
            defaultText,
            onSuccess = { translatedText ->
                runOnUiThread {
                    textView.text = translatedText
                }
            },
            onFailure = { exception ->
                runOnUiThread {
                    // If translation fails, show the default text
                    textView.text = defaultText
                    // Only show toast for non-network related errors
                    if (!exception.message?.contains("network", ignoreCase = true)!!) {
                        Toast.makeText(
                            this,
                            "Translation failed: ${exception.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    private fun initializeThemeControls() {
        radioGroupTheme = findViewById(R.id.radioGroupTheme)
        radioLightTheme = findViewById(R.id.radioLightTheme)
        radioDarkTheme = findViewById(R.id.radioDarkTheme)
        radioSystemTheme = findViewById(R.id.radioSystemTheme)

        // Set the initial check based on saved theme without triggering listener
        when (ThemePreferences.getThemeMode(this)) {
            AppCompatDelegate.MODE_NIGHT_NO -> radioLightTheme.isChecked = true
            AppCompatDelegate.MODE_NIGHT_YES -> radioDarkTheme.isChecked = true
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> radioSystemTheme.isChecked = true
        }

        radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            if (isThemeChanging) return@setOnCheckedChangeListener
            isThemeChanging = true

            val themeMode = when (checkedId) {
                R.id.radioLightTheme -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.radioDarkTheme -> AppCompatDelegate.MODE_NIGHT_YES
                R.id.radioSystemTheme -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }

            ThemePreferences.saveThemeMode(this, themeMode)
            isThemeChanging = false
        }
    }

    private fun saveSettings() {
        // Save theme changes
        val themeMode = when (radioGroupTheme.checkedRadioButtonId) {
            R.id.radioLightTheme -> AppCompatDelegate.MODE_NIGHT_NO
            R.id.radioDarkTheme -> AppCompatDelegate.MODE_NIGHT_YES
            R.id.radioSystemTheme -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        ThemePreferences.saveThemeMode(this, themeMode)
        AppCompatDelegate.setDefaultNightMode(themeMode)

        // Save language changes
        if (currentLanguage != App.getLanguage(this)) {
            App.setLanguage(this, currentLanguage)

            // Restart the app from Dashboard
            val intent = Intent(this, DashboardActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finishAffinity()
        } else {
            finish()
        }

        Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
        translationHelper.close()
    }

    fun onBackArrowClicked(view: View) {
        startActivity(Intent(this@Settings, DashboardActivity::class.java))
    }
}