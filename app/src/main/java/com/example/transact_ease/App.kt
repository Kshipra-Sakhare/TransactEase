// App.kt
package com.example.transact_ease

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import com.example.transact_ease.utils.LanguageContextWrapper
import com.example.transact_ease.utils.ThemePreferences
import java.util.Locale

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        val currentTheme = ThemePreferences.getThemeMode(this)
        AppCompatDelegate.setDefaultNightMode(currentTheme)
        updateResources(this, getLanguage(this))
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
}