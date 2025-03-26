package com.example.transact_ease.ui.activities

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.App
import com.example.transact_ease.utils.LanguageContextWrapper
import java.util.Locale

open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val locale = Locale(App.getLanguage(newBase))
        val localeUpdatedContext = LanguageContextWrapper.wrap(newBase, locale.language)
        super.attachBaseContext(localeUpdatedContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateLocale()
    }

    private fun updateLocale() {
        val locale = Locale(App.getLanguage(this))
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        createConfigurationContext(config)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}