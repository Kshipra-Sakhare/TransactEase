package com.example.transact_ease

import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationHelper {
    private var translator: Translator? = null

    fun initializeTranslator(sourceLanguage: String, targetLanguage: String) {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)  // Use TranslateLanguage constants
            .setTargetLanguage(getLanguageCode(targetLanguage))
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
        translator?.downloadModelIfNeeded()
            ?.addOnSuccessListener {
                // After ensuring model is downloaded, perform translation
                translator?.translate(text)
                    ?.addOnSuccessListener { translatedText ->
                        onSuccess(translatedText)
                    }
                    ?.addOnFailureListener { exception ->
                        onFailure(exception)
                    }
            }
            ?.addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    fun close() {
        translator?.close()
    }
}