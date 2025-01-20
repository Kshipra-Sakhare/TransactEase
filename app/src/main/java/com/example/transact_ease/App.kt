package com.example.transact_ease

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.transact_ease.utils.ThemePreferences

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        // Set default night mode to system default if not set
        val currentTheme = ThemePreferences.getThemeMode(this)
        AppCompatDelegate.setDefaultNightMode(currentTheme)
    }
}