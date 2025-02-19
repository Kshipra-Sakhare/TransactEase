package com.example.transact_ease

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import com.example.transact_ease.utils.LanguageContextWrapper
import com.example.transact_ease.utils.ThemePreferences
import com.example.transact_ease.utils.TranslationHelper
import java.util.Locale

class App : Application() {
    // Make translationHelper a property of the Application
    val translationHelper = TranslationHelper()

    override fun onCreate() {
        super.onCreate()
        val currentTheme = ThemePreferences.getThemeMode(this)
        AppCompatDelegate.setDefaultNightMode(currentTheme)
        updateResources(this, getLanguage(this))

        // Initialize translator with the current language
        translationHelper.initializeTranslator("en", getLanguage(this))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Re-initialize translator when configuration changes (including theme)
        translationHelper.close()
        translationHelper.initializeTranslator("en", getLanguage(this))
    }

    companion object {
        private const val LANGUAGE_PREF = "LanguagePref"
        private const val SELECTED_LANGUAGE = "SelectedLanguage"

        fun getLanguage(context: Context): String {
            val prefs = context.getSharedPreferences(LANGUAGE_PREF, Context.MODE_PRIVATE)
            return prefs.getString(SELECTED_LANGUAGE, "en") ?: "en"
        }

        fun setLanguage(context: Context, languageCode: String) {
            val prefs = context.getSharedPreferences(LANGUAGE_PREF, Context.MODE_PRIVATE)
            prefs.edit().putString(SELECTED_LANGUAGE, languageCode).apply()
            updateResources(context, languageCode)

            // Re-initialize translator when language changes
            (context.applicationContext as App).translationHelper.close()
            (context.applicationContext as App).translationHelper.initializeTranslator("en", languageCode)
        }

        private fun updateResources(context: Context, language: String) {
            val locale = Locale(language)
            Locale.setDefault(locale)

            val configuration = context.resources.configuration
            configuration.setLocale(locale)
            configuration.setLayoutDirection(locale)

            context.createConfigurationContext(configuration)
        }
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LanguageContextWrapper.wrap(base, getLanguage(base)))
    }

    override fun onTerminate() {
        super.onTerminate()
        // Ensure translator is closed on application termination
        translationHelper.close()
    }
}