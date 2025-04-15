package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.App
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.ThemePreferences

class Settings : AppCompatActivity() {
//    private lateinit var radioGroupTheme: RadioGroup
//    private lateinit var radioLightTheme: RadioButton
//    private lateinit var radioDarkTheme: RadioButton
//    private lateinit var radioSystemTheme: RadioButton

    private lateinit var radioGroupLanguageCategory: RadioGroup
    private lateinit var radioInternationalLanguages: RadioButton
    private lateinit var radioDomesticLanguages: RadioButton
    private lateinit var spinnerLanguage: Spinner


    val TAG = "TransactEase"
    private lateinit var languageManager: LanguageManager
    private lateinit var currentLanguage: String
    private lateinit var currentCategory: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Debug asset files to verify translations directory exists
        debugAssetFiles()

        // Set content view ONLY ONCE
        setContentView(R.layout.activity_settings)

        // Initialize language manager
        languageManager = LanguageManager(this)
        currentLanguage = languageManager.getLanguageCode()
        currentCategory = languageManager.getLanguageCategory()

        Log.d(TAG, "Current language: $currentLanguage, category: $currentCategory")

        // Load translations and update UI text
        updateUITexts()

        // Initialize UI components
        //initializeThemeControls()
        initializeLanguageControls()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnSaveSettings).setOnClickListener {
            saveSettings()
        }
    }

    private fun updateUITexts() {
        // Update all UI elements with translated text
        findViewById<TextView>(R.id.textViewSettings).text = LanguageUtils.getString(this, "settings.title")
        findViewById<TextView>(R.id.textViewLanguageSettings).text = LanguageUtils.getString(this, "settings.language_settings")
        //findViewById<TextView>(R.id.textViewThemeSettings).text = LanguageUtils.getString(this, "settings.theme_settings")
        findViewById<TextView>(R.id.textViewHardwareSettings).text = LanguageUtils.getString(this, "settings.hardware_settings")
        findViewById<TextView>(R.id.textViewSecuritySettings).text = LanguageUtils.getString(this, "settings.security_settings")
        findViewById<TextView>(R.id.textViewNfcLimit).text = LanguageUtils.getString(this, "settings.nfc_payment_limit")
        findViewById<Switch>(R.id.switchCashDrawer).text = LanguageUtils.getString(this, "settings.enable_cash_drawer")
        findViewById<Switch>(R.id.switchTwoFactor).text = LanguageUtils.getString(this, "settings.two_factor_authentication")
        findViewById<Switch>(R.id.switchBiometricLogin).text = LanguageUtils.getString(this, "settings.biometric_login")
        findViewById<Button>(R.id.btnSaveSettings).text = LanguageUtils.getString(this, "settings.save_settings")
        //findViewById<RadioButton>(R.id.radioLightTheme).text = LanguageUtils.getString(this, "settings.light_mode")
        //findViewById<RadioButton>(R.id.radioDarkTheme).text = LanguageUtils.getString(this, "settings.dark_mode")
        //findViewById<RadioButton>(R.id.radioSystemTheme).text = LanguageUtils.getString(this, "settings.system_mode")

        // If we have category radio buttons initialized, update them too
        if (::radioDomesticLanguages.isInitialized) {
            radioDomesticLanguages.text = LanguageUtils.getString(this, "settings.domestic")
            radioInternationalLanguages.text = LanguageUtils.getString(this, "settings.international")
        }
    }

    private fun initializeLanguageControls() {
        // Initialize radio buttons for language categories
        radioGroupLanguageCategory = findViewById(R.id.radioGroupLanguageCategory)
        radioInternationalLanguages = findViewById(R.id.radioInternationalLanguages)
        radioDomesticLanguages = findViewById(R.id.radioDomesticLanguages)
        spinnerLanguage = findViewById(R.id.spinnerLanguage)

        // Apply translated text
        radioDomesticLanguages.text = LanguageUtils.getString(this, "settings.domestic")
        radioInternationalLanguages.text = LanguageUtils.getString(this, "settings.international")
        findViewById<TextView>(R.id.textViewLanguageCategory).text = LanguageUtils.getString(this, "settings.language_category")
        findViewById<TextView>(R.id.textViewSelectLanguage).text = LanguageUtils.getString(this, "settings.select_language")

        // Set initial category based on saved preference
        if (currentCategory == "international") {
            radioInternationalLanguages.isChecked = true
        } else {
            radioDomesticLanguages.isChecked = true
        }

        // Update spinner based on selected category
        updateLanguageSpinner()

        // Set radio button listener
        radioGroupLanguageCategory.setOnCheckedChangeListener { _, checkedId ->
            currentCategory = when (checkedId) {
                R.id.radioInternationalLanguages -> "international"
                R.id.radioDomesticLanguages -> "domestic"
                else -> "domestic"
            }
            Log.d(TAG, "Language category changed to: $currentCategory")
            updateLanguageSpinner()
        }
    }

    private fun updateLanguageSpinner() {
        // Get language map based on selected category
        val languageMap = languageManager.getLanguagesByCategory(currentCategory)
        Log.d(TAG, "Languages in $currentCategory category: ${languageMap.keys}")

        val languageNames = languageMap.keys.toTypedArray()
        val languageCodes = languageMap.values.toTypedArray()

        ArrayAdapter(this, android.R.layout.simple_spinner_item, languageNames).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerLanguage.adapter = adapter
        }

        // Set current selection
        val currentIndex = languageCodes.indexOf(currentLanguage)
        Log.d(TAG, "Current language: $currentLanguage, index in list: $currentIndex")

        if (currentIndex != -1) {
            spinnerLanguage.setSelection(currentIndex)
        } else {
            // If the current language is not in this category, select the first one
            spinnerLanguage.setSelection(0)
            currentLanguage = languageCodes[0]
            Log.d(TAG, "Current language not found in category, defaulting to: $currentLanguage")
        }

        spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentLanguage = languageCodes[position]
                Log.d(TAG, "Language selected: $currentLanguage")
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

//    private fun initializeThemeControls() {
//        radioGroupTheme = findViewById(R.id.radioGroupTheme)
//        radioLightTheme = findViewById(R.id.radioLightTheme)
//        radioDarkTheme = findViewById(R.id.radioDarkTheme)
//        radioSystemTheme = findViewById(R.id.radioSystemTheme)
//
//        // Set the initial check based on saved theme without triggering listener
//        when (ThemePreferences.getThemeMode(this)) {
//            AppCompatDelegate.MODE_NIGHT_NO -> radioLightTheme.isChecked = true
//            AppCompatDelegate.MODE_NIGHT_YES -> radioDarkTheme.isChecked = true
//            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> radioSystemTheme.isChecked = true
//        }
//
//        radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
//            val themeMode = when (checkedId) {
//                R.id.radioLightTheme -> AppCompatDelegate.MODE_NIGHT_NO
//                R.id.radioDarkTheme -> AppCompatDelegate.MODE_NIGHT_YES
//                R.id.radioSystemTheme -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
//                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
//            }
//
//            ThemePreferences.saveThemeMode(this, themeMode)
//        }
//    }

    private fun debugAssetFiles() {
        try {
            val rootAssets = assets.list("")
            Log.d(TAG, "Root assets: ${rootAssets?.joinToString() ?: "None"}")

            if (rootAssets?.contains("translations") == true) {
                val translationFiles = assets.list("translations")
                Log.d(TAG, "Translation files: ${translationFiles?.joinToString() ?: "None"}")

                for (file in listOf("en.json", "mr.json", "hi.json", "kn.json")) {
                    try {
                        val inputStream = assets.open("translations/$file")
                        val size = inputStream.available()
                        inputStream.close()
                        Log.d(TAG, "$file exists with size $size bytes")
                    } catch (e: Exception) {
                        Log.e(TAG, "Cannot open $file: ${e.message}")
                    }
                }
            } else {
                Log.e(TAG, "translations directory not found!")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error debugging assets", e)
        }
    }

    private fun saveSettings() {
//        // Save theme changes
//        val themeMode = when (radioGroupTheme.checkedRadioButtonId) {
//            R.id.radioLightTheme -> AppCompatDelegate.MODE_NIGHT_NO
//            R.id.radioDarkTheme -> AppCompatDelegate.MODE_NIGHT_YES
//            R.id.radioSystemTheme -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
//            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
//        }
//        ThemePreferences.saveThemeMode(this, themeMode)
//        AppCompatDelegate.setDefaultNightMode(themeMode)

        // Find language name for selected code
        val languageMap = languageManager.getLanguagesByCategory(currentCategory)
        val languageName = languageMap.entries.find { it.value == currentLanguage }?.key ?: "English"

        Log.d(TAG, "Saving settings - Language: $currentLanguage ($languageName), Category: $currentCategory")

        // Save language changes
        if (currentLanguage != languageManager.getLanguageCode() ||
            currentCategory != languageManager.getLanguageCategory()) {

            // Save language settings
            languageManager.saveLanguage(currentLanguage, languageName, currentCategory)
            Log.d(TAG, "Language settings saved")

            // Apply language
            App.setLanguage(this, currentLanguage)
            Log.d(TAG, "Language applied")

            // Log the current language after applying
            Log.d(TAG, "Current language after change: ${LanguageUtils.getCurrentLanguage()}")

            // Restart the app from Dashboard
            val intent = Intent(this, DashboardActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finishAffinity()
        } else {
            Log.d(TAG, "No language change detected, finishing activity")
            finish()
        }

        // Show toast with the current translation
        Toast.makeText(this, LanguageUtils.getString(this, "settings.settings_saved"), Toast.LENGTH_SHORT).show()
    }

    fun onBackArrowClicked(view: View) {
        startActivity(Intent(this@Settings, DashboardActivity::class.java))
    }
}