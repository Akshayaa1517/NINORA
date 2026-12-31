package com.example.ninora.data.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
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

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var isCurrentlyListening = false

    override fun isAvailable(): Boolean {
        val available = SpeechRecognizer.isRecognitionAvailable(context)
        Log.d("NINORA_VOICE", "SpeechRecognizer.isRecognitionAvailable = $available")
        return available
    }

    override fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("NINORA_VOICE", "startListening requested with languageCode: $languageCode")
        if (!isAvailable()) {
            Log.e("NINORA_VOICE", "Speech recognition unavailable on device")
            onError("Speech recognition is not available on this device.")
            return
        }

        mainHandler.post {
            try {
                stopListeningInternal()

                val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
                if (speechRecognizer == null) {
                    Log.e("NINORA_VOICE", "Failed to create SpeechRecognizer instance")
                    onError("Failed to initialize SpeechRecognizer.")
                    return@post
                }
                recognizer = speechRecognizer

                val localeTag = if (languageCode == "ta") "ta-IN" else "en-IN"
                Log.d("NINORA_VOICE", "Configuring RecognizerIntent with locale: $localeTag")

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }

                speechRecognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        Log.d("NINORA_VOICE", "RecognitionListener: onReadyForSpeech")
                    }

                    override fun onBeginningOfSpeech() {
                        Log.d("NINORA_VOICE", "RecognitionListener: onBeginningOfSpeech")
                    }

                    override fun onRmsChanged(rmsdB: Float) = Unit

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        Log.d("NINORA_VOICE", "RecognitionListener: onEndOfSpeech")
                    }

                    override fun onError(error: Int) {
                        isCurrentlyListening = false
                        val errorMessage = getSpeechErrorString(error)
                        Log.e("NINORA_VOICE", "RecognitionListener: onError code $error -> $errorMessage")
                        onError(errorMessage)
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val partial = matches?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            Log.d("NINORA_VOICE", "RecognitionListener: onPartialResults -> $partial")
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        isCurrentlyListening = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spokenText = matches?.firstOrNull().orEmpty()
                        Log.d("NINORA_VOICE", "RecognitionListener: onResults -> match count: ${matches?.size}, best: '$spokenText'")
                        if (spokenText.isNotBlank()) {
                            onResult(spokenText)
                        } else {
                            onError("No speech detected. Please try again.")
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })

                speechRecognizer.startListening(intent)
                isCurrentlyListening = true
                Log.d("NINORA_VOICE", "SpeechRecognizer started listening successfully")
            } catch (e: Exception) {
                isCurrentlyListening = false
                Log.e("NINORA_VOICE", "Exception starting SpeechRecognizer", e)
                onError("Error starting speech recognition: ${e.localizedMessage}")
            }
        }
    }

    override fun stopListening() {
        Log.d("NINORA_VOICE", "stopListening requested by caller")
        mainHandler.post {
            stopListeningInternal()
        }
    }

    private fun stopListeningInternal() {
        try {
            if (recognizer != null) {
                Log.d("NINORA_VOICE", "Destroying active SpeechRecognizer instance")
                recognizer?.stopListening()
                recognizer?.cancel()
                recognizer?.destroy()
                recognizer = null
            }
        } catch (e: Exception) {
            Log.e("NINORA_VOICE", "Error during stopListeningInternal", e)
        } finally {
            isCurrentlyListening = false
        }
    }

    private fun getSpeechErrorString(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Check microphone."
            SpeechRecognizer.ERROR_CLIENT -> "Client side recognition error."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission missing."
            SpeechRecognizer.ERROR_NETWORK -> "Network error. Check internet connection."
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout."
            SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Please speak clearly."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy. Please try again."
            SpeechRecognizer.ERROR_SERVER -> "Server error from speech service."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected before timeout."
            else -> "Speech recognition error code $errorCode"
        }
    }
}

@Singleton
class AndroidTextToSpeechService @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeechService {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingSpeak: Triple<String, String, Float>? = null

    init {
        initTts()
    }

    private fun initTts() {
        if (tts != null) return
        Log.d("NINORA_VOICE", "Initializing TextToSpeech engine...")
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ready = true
                Log.d("NINORA_VOICE", "TextToSpeech initialized successfully")
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        Log.d("NINORA_VOICE", "TTS utterance started: $utteranceId")
                    }

                    override fun onDone(utteranceId: String?) {
                        Log.d("NINORA_VOICE", "TTS utterance finished: $utteranceId")
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        Log.e("NINORA_VOICE", "TTS utterance error for id: $utteranceId")
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        Log.e("NINORA_VOICE", "TTS utterance error for id: $utteranceId, errorCode: $errorCode")
                    }
                })
                pendingSpeak?.let { (text, lang, rate) ->
                    pendingSpeak = null
                    speak(text, lang, rate)
                }
            } else {
                ready = false
                Log.e("NINORA_VOICE", "TextToSpeech initialization failed with status: $status")
            }
        }
    }

    override fun speak(text: String, languageCode: String, speechRate: Float) {
        Log.d("NINORA_VOICE", "TTS speak requested. Lang: $languageCode, rate: $speechRate, text length: ${text.length}")
        if (!ready || tts == null) {
            Log.w("NINORA_VOICE", "TTS not ready yet. Queuing pending speak.")
            pendingSpeak = Triple(text, languageCode, speechRate)
            initTts()
            return
        }

        val locale = if (languageCode == "ta") Locale.forLanguageTag("ta-IN") else Locale.forLanguageTag("en-IN")
        val availability = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        Log.d("NINORA_VOICE", "TTS language $locale availability status: $availability")

        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w("NINORA_VOICE", "Language $locale missing data or not supported. Falling back to US English.")
            tts?.language = Locale.US
        } else {
            tts?.language = locale
        }

        tts?.setSpeechRate(speechRate)
        val utteranceId = "ninora_utterance_${System.currentTimeMillis()}"
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        Log.d("NINORA_VOICE", "TTS speak result code: $result (SUCCESS=${TextToSpeech.SUCCESS})")
    }

    override fun stop() {
        Log.d("NINORA_VOICE", "TTS stop requested")
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e("NINORA_VOICE", "Error stopping TTS", e)
        }
    }
}
