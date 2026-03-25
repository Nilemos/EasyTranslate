package com.example.easytranslate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

data class Language(val name: String, val code: String)

class TranslationViewModel : ViewModel() {

    val availableLanguages = listOf(
        Language("English", TranslateLanguage.ENGLISH),
        Language("Spanish", TranslateLanguage.SPANISH),
        Language("French", TranslateLanguage.FRENCH),
        Language("German", TranslateLanguage.GERMAN),
        Language("Italian", TranslateLanguage.ITALIAN),
        Language("Portuguese", TranslateLanguage.PORTUGUESE),
        Language("Russian", TranslateLanguage.RUSSIAN),
        Language("Chinese", TranslateLanguage.CHINESE),
        Language("Japanese", TranslateLanguage.JAPANESE)
    )

    var sourceLanguage by mutableStateOf(availableLanguages[0])
    var targetLanguage by mutableStateOf(availableLanguages[1])

    var sourceText by mutableStateOf("")
    var translatedText by mutableStateOf("")
    var isDownloading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    private var translator: Translator? = null

    init {
        updateTranslator()
    }

    fun onSourceLanguageChange(language: Language) {
        sourceLanguage = language
        updateTranslator()
    }

    fun onTargetLanguageChange(language: Language) {
        targetLanguage = language
        updateTranslator()
    }

    private fun updateTranslator() {
        translator?.close()
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(sourceLanguage.code)
            .setTargetLanguage(targetLanguage.code)
            .build()
        translator = Translation.getClient(options)
    }

    fun translate(text: String? = null) {
        val textToTranslate = text ?: sourceText
        if (textToTranslate.isBlank()) return

        isDownloading = true
        error = null

        val conditions = DownloadConditions.Builder()
            .requireWifi()
            .build()

        translator?.downloadModelIfNeeded(conditions)
            ?.addOnSuccessListener {
                isDownloading = false
                translator?.translate(textToTranslate)
                    ?.addOnSuccessListener { result ->
                        translatedText = result
                    }
                    ?.addOnFailureListener { exception ->
                        error = "Translation failed: ${exception.message}"
                    }
            }
            ?.addOnFailureListener { exception ->
                isDownloading = false
                error = "Model download failed: ${exception.message}"
            }
    }

    override fun onCleared() {
        super.onCleared()
        translator?.close()
    }
}
