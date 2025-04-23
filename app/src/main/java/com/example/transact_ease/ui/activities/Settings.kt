package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.App
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils

class Settings : AppCompatActivity() {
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

        // Set content view
        setContentView(R.layout.activity_settings)

        // Initialize language manager
        languageManager = LanguageManager(this)
        currentLanguage = languageManager.getLanguageCode()
        currentCategory = languageManager.getLanguageCategory()

        Log.d(TAG, "Current language: $currentLanguage, category: $currentCategory")

        // Load translations and update UI text
        updateUITexts()

        // Initialize UI components
        initializeLanguageControls()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnSaveSettings)?.setOnClickListener {
            saveSettings()
        }
    }

    private fun updateUITexts() {
        // Update top bar
        val textViewAppName = findViewById<TextView>(R.id.textViewAppName)
        Log.d(TAG, "textViewAppName: $textViewAppName")
        textViewAppName?.text = LanguageUtils.getString(this, "settings.app_name")

        val textViewSettings = findViewById<TextView>(R.id.textViewSettings)
        Log.d(TAG, "textViewSettings: $textViewSettings")
        textViewSettings?.text = LanguageUtils.getString(this, "settings.title")

        // Update language settings
        val textViewLanguageSettings = findViewById<TextView>(R.id.textViewLanguageSettings)
        Log.d(TAG, "textViewLanguageSettings: $textViewLanguageSettings")
        textViewLanguageSettings?.text = LanguageUtils.getString(this, "settings.language_settings")

        val textViewLanguageCategory = findViewById<TextView>(R.id.textViewLanguageCategory)
        Log.d(TAG, "textViewLanguageCategory: $textViewLanguageCategory")
        textViewLanguageCategory?.text = LanguageUtils.getString(this, "settings.language_category")

        val textViewSelectLanguage = findViewById<TextView>(R.id.textViewSelectLanguage)
        Log.d(TAG, "textViewSelectLanguage: $textViewSelectLanguage")
        textViewSelectLanguage?.text = LanguageUtils.getString(this, "settings.select_language")

        if (::radioDomesticLanguages.isInitialized) {
            Log.d(TAG, "radioDomesticLanguages: $radioDomesticLanguages")
            radioDomesticLanguages.text = LanguageUtils.getString(this, "settings.domestic")
            Log.d(TAG, "radioInternationalLanguages: $radioInternationalLanguages")
            radioInternationalLanguages.text = LanguageUtils.getString(this, "settings.international")
        }

        // Update security settings
        val textViewSecuritySettings = findViewById<TextView>(R.id.textViewSecuritySettings)
        Log.d(TAG, "textViewSecuritySettings: $textViewSecuritySettings")
        textViewSecuritySettings?.text = LanguageUtils.getString(this, "settings.security_settings")

        val switchTwoFactor = findViewById<Switch>(R.id.switchTwoFactor)
        Log.d(TAG, "switchTwoFactor: $switchTwoFactor")
        switchTwoFactor?.text = LanguageUtils.getString(this, "settings.two_factor_authentication")

        val switchBiometricLogin = findViewById<Switch>(R.id.switchBiometricLogin)
        Log.d(TAG, "switchBiometricLogin: $switchBiometricLogin")
        switchBiometricLogin?.text = LanguageUtils.getString(this, "settings.biometric_login")

        // Update support section
        val supportTitle = findViewById<TextView>(R.id.support_title)
        Log.d(TAG, "supportTitle: $supportTitle")
        supportTitle?.text = LanguageUtils.getString(this, "settings.support_header")

        val helpSupportLayout = findViewById<LinearLayout>(R.id.layoutHelpSupport)
        Log.d(TAG, "helpSupportLayout: $helpSupportLayout")
        if (helpSupportLayout != null) {
            val helpSupportTitle = helpSupportLayout.findViewById<TextView>(R.id.textViewSupportHeader)
            Log.d(TAG, "helpSupportTitle: $helpSupportTitle")
            helpSupportTitle?.text = LanguageUtils.getString(this, "settings.help_support")

            val helpSupportDescription = helpSupportLayout.findViewById<TextView>(R.id.support_description)
            Log.d(TAG, "helpSupportDescription: $helpSupportDescription")
            helpSupportDescription?.text = LanguageUtils.getString(this, "settings.help_support_description")
        } else {
            Log.e(TAG, "layoutHelpSupport not found in layout")
        }

        val aboutAppLayout = findViewById<LinearLayout>(R.id.layoutAboutApp)
        Log.d(TAG, "aboutAppLayout: $aboutAppLayout")
        if (aboutAppLayout != null) {
            val aboutAppTitle = aboutAppLayout.findViewById<TextView>(R.id.about_app_title)
            Log.d(TAG, "aboutAppTitle: $aboutAppTitle")
            aboutAppTitle?.text = LanguageUtils.getString(this, "settings.about_app")

            val aboutAppVersion = aboutAppLayout.findViewById<TextView>(R.id.about_app_version)
            Log.d(TAG, "aboutAppVersion: $aboutAppVersion")
            aboutAppVersion?.text = LanguageUtils.getString(this, "settings.about_app_version")
        } else {
            Log.e(TAG, "layoutAboutApp not found in layout")
        }

        // Update legal section
        val textViewLegalHeader = findViewById<TextView>(R.id.textViewLegalHeader)
        Log.d(TAG, "textViewLegalHeader: $textViewLegalHeader")
        textViewLegalHeader?.text = LanguageUtils.getString(this, "settings.legal_header")

        val privacyPolicyLayout = findViewById<LinearLayout>(R.id.layoutPrivacyPolicy)
        Log.d(TAG, "privacyPolicyLayout: $privacyPolicyLayout")
        if (privacyPolicyLayout != null) {
            val privacyPolicyText = privacyPolicyLayout.findViewById<TextView>(R.id.privacy_policy_text)
            Log.d(TAG, "privacyPolicyText: $privacyPolicyText")
            privacyPolicyText?.text = LanguageUtils.getString(this, "settings.privacy_policy")
        } else {
            Log.e(TAG, "layoutPrivacyPolicy not found in layout")
        }

        val termsOfServiceLayout = findViewById<LinearLayout>(R.id.layoutTermsOfService)
        Log.d(TAG, "termsOfServiceLayout: $termsOfServiceLayout")
        if (termsOfServiceLayout != null) {
            val termsOfServiceText = termsOfServiceLayout.findViewById<TextView>(R.id.terms_of_service_text)
            Log.d(TAG, "termsOfServiceText: $termsOfServiceText")
            termsOfServiceText?.text = LanguageUtils.getString(this, "settings.terms_of_service")
        } else {
            Log.e(TAG, "layoutTermsOfService not found in layout")
        }

        // Update save button
        val btnSaveSettings = findViewById<Button>(R.id.btnSaveSettings)
        Log.d(TAG, "btnSaveSettings: $btnSaveSettings")
        btnSaveSettings?.text = LanguageUtils.getString(this, "settings.save_settings")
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
        findViewById<TextView>(R.id.textViewLanguageCategory)?.text = LanguageUtils.getString(this, "settings.language_category")
        findViewById<TextView>(R.id.textViewSelectLanguage)?.text = LanguageUtils.getString(this, "settings.select_language")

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

    private fun debugAssetFiles() {
        try {
            val rootAssets = assets.list("")
            Log.d(TAG, "Root assets: ${rootAssets?.joinToString() ?: "None"}")

            if (rootAssets?.contains("translations") == true) {
                val translationFiles = assets.list("translations")
                Log.d(TAG, "Translation files: ${translationFiles?.joinToString() ?: "None"}")

                val languages = listOf("en.json", "hi.json", "mr.json", "kn.json", "ta.json", "tcy.json", "ml.json", "gu.json", "th.json", "ms.json", "zh-TW.json", "zh-CN.json", "vi.json", "ar.json", "zh-SG.json")
                for (file in languages) {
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