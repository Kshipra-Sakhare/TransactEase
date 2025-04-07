package com.example.transact_ease.utils

import android.content.Context
import android.content.res.Configuration
import android.util.Log
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.HashMap

class LanguageUtils {
    companion object {
        private const val TAG = "LanguageUtils"
        private var translations: HashMap<String, JSONObject> = HashMap()
        private var currentLanguage = "en"

        // Updated getString to support formatting with vararg
        fun getString(context: Context, key: String, vararg formatArgs: Any): String {
            Log.d(TAG, "Translation request - Key: '$key', Language: '$currentLanguage', FormatArgs: ${formatArgs.size}")

            // 1. First try: Load from JSON translations if available
            try {
                // Ensure translations are loaded
                if (translations[currentLanguage] == null) {
                    Log.d(TAG, "Loading translations for $currentLanguage")
                    loadTranslations(context, currentLanguage)
                }

                translations[currentLanguage]?.let { json ->
                    try {
                        // Navigate JSON structure using dot notation
                        var currentObj = json
                        val parts = key.split(".")

                        for (i in 0 until parts.size - 1) {
                            currentObj = currentObj.getJSONObject(parts[i])
                        }

                        val translation = currentObj.getString(parts.last())
                        Log.d(TAG, "Found translation: '$translation'")

                        // Apply formatting if arguments are provided
                        return if (formatArgs.isNotEmpty()) {
                            String.format(translation, *formatArgs)
                        } else {
                            translation
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "JSON navigation failed: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Translation system error: ${e.message}")
            }

            // 2. Second try: Fallback to Android string resources
            try {
                val resourceId = context.resources.getIdentifier(
                    key.replace(".", "_"), // Convert settings.title to settings_title
                    "string",
                    context.packageName
                )

                if (resourceId != 0) {
                    val androidTranslation = if (formatArgs.isNotEmpty()) {
                        context.getString(resourceId, *formatArgs) // Use Android's formatting
                    } else {
                        context.getString(resourceId)
                    }
                    Log.d(TAG, "Using Android resource fallback: '$androidTranslation'")
                    return androidTranslation
                }
            } catch (e: Exception) {
                Log.w(TAG, "Android resource fallback failed: ${e.message}")
            }

            // 3. Final fallback: Use key with warning
            Log.w(TAG, "No translation found for key: '$key'")
            val fallback = key.split(".").last().replace("_", " ").replaceFirstChar { it.uppercase() }
            return if (formatArgs.isNotEmpty()) {
                String.format(fallback, *formatArgs) // Apply formatting even to fallback
            } else {
                fallback
            }
        }

        // Load translations from JSON file
        private fun loadTranslations(context: Context, langCode: String) {
            try {
                val assetManager = context.assets
                Log.d(TAG, "Asset Manager available: ${assetManager != null}")
                val availableFiles = assetManager.list("translations")
                Log.d(TAG, "Available files in translations: ${availableFiles?.joinToString() ?: "None"}")

                val fileName = "translations/$langCode.json"
                Log.d(TAG, "Attempting to load file: $fileName")

                context.assets.open(fileName).use { inputStream ->
                    val buffer = ByteArray(inputStream.available())
                    val bytesRead = inputStream.read(buffer)
                    Log.d(TAG, "Read $bytesRead bytes from $fileName")

                    val jsonString = String(buffer)
                    Log.d(TAG, "JSON content sample: ${jsonString.take(50)}...")

                    val json = JSONObject(jsonString)
                    translations[langCode] = json
                    currentLanguage = langCode
                    Log.d(TAG, "Successfully loaded translations for $langCode")
                }
            } catch (e: IOException) {
                Log.e(TAG, "IOException loading $langCode.json: ${e.message}", e)

                // Only fallback to English if not already trying to load English
                if (langCode != "en") {
                    Log.d(TAG, "Falling back to English translations")
                    loadTranslations(context, "en")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error loading $langCode.json: ${e.message}", e)
                e.printStackTrace()
            }
        }

        // Set the app language
        fun setLanguage(context: Context, languageCode: String) {
            // Clear existing translations to force reload
            translations.clear()
            currentLanguage = languageCode

            // Force load translations for the new language
            loadTranslations(context, languageCode)

            // Apply locale configuration
            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)

            context.resources.updateConfiguration(
                config,
                context.resources.displayMetrics
            )
        }

        // Get current language code
        fun getCurrentLanguage(): String {
            return currentLanguage
        }
    }
}