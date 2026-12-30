package com.example.ninora.data.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

interface SpeechToTextService {
    fun isAvailable(): Boolean
    fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    )
    fun stopListening()
}

interface TextToSpeechService {
    fun speak(text: String, languageCode: String, speechRate: Float = 0.9f)
    fun stop()
}

@Singleton
class AndroidSpeechToTextService @Inject constructor(
    @ApplicationContext private val context: Context
) : SpeechToTextService {

    private var recognizer: SpeechRecognizer? = null

    override fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    override fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isAvailable()) {
            onError("Speech recognition is not available on this device.")
            return
        }
        stopListening()
        val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).also {
            recognizer = it
        }
        val localeTag = if (languageCode == "ta") "ta-IN" else "en-IN"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit

            override fun onError(error: Int) {
                onError("Could not hear clearly. Please try again.")
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spokenText = matches?.firstOrNull().orEmpty()
                if (spokenText.isNotBlank()) onResult(spokenText)
                else onError("No speech detected. Please try again.")
            }
        })
        speechRecognizer.startListening(intent)
    }

    override fun stopListening() {
        recognizer?.stopListening()
        recognizer?.destroy()
        recognizer = null
    }
}

@Singleton
class AndroidTextToSpeechService @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeechService {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingSpeak: Triple<String, String, Float>? = null

    private fun ensureInitialized() {
        if (tts != null) return
        tts = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                pendingSpeak?.let { (text, lang, rate) ->
                    pendingSpeak = null
                    speak(text, lang, rate)
                }
            }
        }
    }

    override fun speak(text: String, languageCode: String, speechRate: Float) {
        ensureInitialized()
        if (!ready) {
            pendingSpeak = Triple(text, languageCode, speechRate)
            return
        }
        val locale = if (languageCode == "ta") Locale.forLanguageTag("ta-IN") else Locale.forLanguageTag("en-IN")
        tts?.language = locale
        tts?.setSpeechRate(speechRate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ninora_tts_${System.currentTimeMillis()}")
    }

    override fun stop() {
        tts?.stop()
    }
}
