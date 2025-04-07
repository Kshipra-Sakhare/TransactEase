package com.example.transact_ease.utils

import android.content.Context
import android.content.SharedPreferences

class LanguageManager(private val context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("LanguagePrefs", Context.MODE_PRIVATE)

    // Language categories
    val internationalLanguages = mapOf(
        "Thai" to "th",
        "Malay" to "ms",
        "Taiwanese" to "zh-TW",
        "Mandarin" to "zh-CN",
        "Vietnamese" to "vi",
        "Arabic" to "ar",
        "Singaporean" to "zh-SG"
    )

    val domesticLanguages = mapOf(
        "English" to "en",
        "Hindi" to "hi",
        "Marathi" to "mr",
        "Kannada" to "kn",
        "Tamil" to "ta",
        "Tulu" to "tcy",
        "Malayalam" to "ml",
        "Gujarati" to "gu"
    )

    // Save selected language
    fun saveLanguage(languageCode: String, languageName: String, category: String) {
        val editor = sharedPreferences.edit()
        editor.putString("language_code", languageCode)
        editor.putString("language_name", languageName)
        editor.putString("language_category", category)
        editor.apply()

        // Apply the language
        LanguageUtils.setLanguage(context, languageCode)
    }

    // Get saved language code
    fun getLanguageCode(): String {
        return sharedPreferences.getString("language_code", "en") ?: "en"
    }

    // Get saved language name
    fun getLanguageName(): String {
        return sharedPreferences.getString("language_name", "English") ?: "English"
    }

    // Get saved language category
    fun getLanguageCategory(): String {
        return sharedPreferences.getString("language_category", "domestic") ?: "domestic"
    }

    // Get language map based on category
    fun getLanguagesByCategory(category: String): Map<String, String> {
        return if (category == "international") {
            internationalLanguages
        } else {
            domesticLanguages
        }
    }

    // Check if language exists in category
    fun isLanguageInCategory(languageCode: String, category: String): Boolean {
        val map = getLanguagesByCategory(category)
        return map.values.contains(languageCode)
    }
}