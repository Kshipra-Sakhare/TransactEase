package com.example.transact_ease

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.ThemePreferences
import java.util.Locale

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        RetrofitClient.initialize(applicationContext)

        // Set theme from preferences
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        // Initialize with saved language
        val languageCode = getLanguage(this)
        setLanguage(this, languageCode)

        // Debug asset files
        try {
            val rootAssets = assets.list("")
            Log.d("App", "Root assets: ${rootAssets?.joinToString() ?: "None"}")

            if (rootAssets?.contains("translations") == true) {
                val files = assets.list("translations")
                Log.d("App", "Translation files: ${files?.joinToString() ?: "None"}")
                val inputStream = assets.open("translations/en.json")
                Log.d("App", "en.json size: ${inputStream.available()} bytes")
                inputStream.close()
            } else {
                Log.e("App", "No translations directory found!")
            }
        } catch (e: Exception) {
            Log.e("App", "Error checking assets: ${e.message}", e)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Reapply language when configuration changes
        setLanguage(this, getLanguage(this))
    }

    companion object {
        private const val LANGUAGE_PREFS = "LanguagePrefs"
        private const val LANGUAGE_CODE_KEY = "language_code"

        fun getLanguage(context: Context): String {
            val sharedPreferences = context.getSharedPreferences(LANGUAGE_PREFS, Context.MODE_PRIVATE)
            return sharedPreferences.getString(LANGUAGE_CODE_KEY, Locale.getDefault().language) ?: "en"
        }

        fun setLanguage(context: Context, languageCode: String) {
            // Save to preferences
            val sharedPreferences = context.getSharedPreferences(LANGUAGE_PREFS, Context.MODE_PRIVATE)
            sharedPreferences.edit().putString(LANGUAGE_CODE_KEY, languageCode).apply()

            // Use LanguageUtils to set the language and load translations
            LanguageUtils.setLanguage(context, languageCode)

            // Also update resources for system-level changes
            updateResources(context, languageCode)
        }

        private fun updateResources(context: Context, languageCode: String) {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val resources = context.resources
            val configuration = Configuration(resources.configuration)
            configuration.setLocale(locale)
            configuration.setLayoutDirection(locale)

            context.createConfigurationContext(configuration)
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }
    }

    override fun attachBaseContext(base: Context) {
        // Apply language before attaching base context
        val languageCode = getLanguage(base)
        super.attachBaseContext(updateBaseContext(base, languageCode))
    }

    private fun updateBaseContext(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }
}