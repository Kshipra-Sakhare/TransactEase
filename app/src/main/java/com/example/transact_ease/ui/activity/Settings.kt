package com.example.transact_ease.ui.activity

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.utils.ThemePreferences

class Settings : AppCompatActivity() {

    private lateinit var radioGroupTheme: RadioGroup
    private lateinit var radioLightTheme: RadioButton
    private lateinit var radioDarkTheme: RadioButton
    private lateinit var radioSystemTheme: RadioButton
    private var isThemeChanging = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        initializeThemeControls()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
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
        }
    }
}