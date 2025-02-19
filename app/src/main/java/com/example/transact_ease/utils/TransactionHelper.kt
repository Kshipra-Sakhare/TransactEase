package com.example.transact_ease.utils

import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationHelper {
    private var translator: Translator? = null
    private var currentSourceLanguage: String = TranslateLanguage.ENGLISH
    private var currentTargetLanguage: String = TranslateLanguage.ENGLISH

    fun initializeTranslator(sourceLanguage: String, targetLanguage: String) {
        // Close existing translator before creating a new one
        close()

        // Use correct language codes
        val sourceCode = getLanguageCode(sourceLanguage)
        val targetCode = getLanguageCode(targetLanguage)

        // Save current languages for potential recreations
        currentSourceLanguage = sourceCode
        currentTargetLanguage = targetCode

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(sourceCode)
            .setTargetLanguage(targetCode)
            .build()
        translator = Translation.getClient(options)

        // Download the translation model if needed
        translator?.downloadModelIfNeeded()
            ?.addOnSuccessListener {
                // Model downloaded successfully. The translator can be used.
            }
            ?.addOnFailureListener { exception ->
                // Model couldn't be downloaded or other internal error.
                exception.printStackTrace()
            }
    }

    private fun getLanguageCode(code: String): String {
        return when (code) {
            "en" -> TranslateLanguage.ENGLISH
            "hi" -> TranslateLanguage.HINDI
            "mr" -> TranslateLanguage.MARATHI
            else -> TranslateLanguage.ENGLISH
        }
    }

    fun translateText(text: String, onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        // Check if translator is null or closed and reinitialize if needed
        if (translator == null) {
            initializeTranslator(currentSourceLanguage, currentTargetLanguage)
        }

        translator?.downloadModelIfNeeded()
            ?.addOnSuccessListener {
                // After ensuring model is downloaded, perform translation
                translator?.translate(text)
                    ?.addOnSuccessListener { translatedText ->
                        onSuccess(translatedText)
                    }
                    ?.addOnFailureListener { exception ->
                        if (exception.message?.contains("Translator has been closed") == true) {
                            // Recreate translator and try again
                            initializeTranslator(currentSourceLanguage, currentTargetLanguage)
                            translateText(text, onSuccess, onFailure)
                        } else {
                            onFailure(exception)
                        }
                    }
            }
            ?.addOnFailureListener { exception ->
                if (exception.message?.contains("Translator has been closed") == true) {
                    // Recreate translator and try again
                    initializeTranslator(currentSourceLanguage, currentTargetLanguage)
                    translateText(text, onSuccess, onFailure)
                } else {
                    onFailure(exception)
                }
            }
    }

    fun close() {
        translator?.close()
        translator = null
    }
}