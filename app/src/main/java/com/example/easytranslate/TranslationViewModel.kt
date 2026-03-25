package com.example.easytranslate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationViewModel : ViewModel() {

    var sourceText by mutableStateOf("")
    var translatedText by mutableStateOf("")
    var isDownloading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    private val options = TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.ENGLISH)
        .setTargetLanguage(TranslateLanguage.SPANISH)
        .build()

    private val translator = Translation.getClient(options)

    fun translate(text: String? = null) {
        val textToTranslate = text ?: sourceText
        if (textToTranslate.isBlank()) return

        isDownloading = true
        error = null

        val conditions = DownloadConditions.Builder()
            .requireWifi()
            .build()

        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                isDownloading = false
                translator.translate(textToTranslate)
                    .addOnSuccessListener { result ->
                        translatedText = result
                    }
                    .addOnFailureListener { exception ->
                        error = "Translation failed: ${exception.message}"
                    }
            }
            .addOnFailureListener { exception ->
                isDownloading = false
                error = "Model download failed: ${exception.message}"
            }
    }

    override fun onCleared() {
        super.onCleared()
        translator.close()
    }
}
