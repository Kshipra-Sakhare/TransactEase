package com.example.transact_ease.ui.activities

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        // Get saved language preference
        val sharedPrefs = newBase.getSharedPreferences("LanguagePrefs", Context.MODE_PRIVATE)
        val languageCode = sharedPrefs.getString("language_code", "en") ?: "en"

        // Apply language configuration
        val locale = Locale(languageCode)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)

        // Create new context with updated configuration
        val context = newBase.createConfigurationContext(config)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply language before super.onCreate()
        applyLanguage()
        super.onCreate(savedInstanceState)
    }

    private fun applyLanguage() {
        val sharedPrefs = getSharedPreferences("LanguagePrefs", Context.MODE_PRIVATE)
        val languageCode = sharedPrefs.getString("language_code", "en") ?: "en"

        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val resources = resources
        val config = Configuration(resources.configuration)
        config.setLocale(locale)

        // Update both configuration and display metrics
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}