package com.example.data.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.local.VoiceGender
import com.example.data.model.LanguageInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

sealed interface SpeechState {
    data object Idle : SpeechState
    data class Listening(val targetTag: String) : SpeechState
    data class Partial(val text: String, val targetTag: String) : SpeechState
    data class Error(val message: String) : SpeechState
}

class VoiceManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    private val _speechState = MutableStateFlow<SpeechState>(SpeechState.Idle)
    val speechState: StateFlow<SpeechState> = _speechState.asStateFlow()

    private val _rmsAmplitude = MutableStateFlow(0f)
    val rmsAmplitude: StateFlow<Float> = _rmsAmplitude.asStateFlow()

    private val _speakingItemId = MutableStateFlow<String?>(null)
    val speakingItemId: StateFlow<String?> = _speakingItemId.asStateFlow()

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private var onFinalSpeechResult: ((String, String) -> Unit)? = null
    private var activeListenTag: String = "home"

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                isTtsReady = status == TextToSpeech.SUCCESS
                _ttsReady.value = isTtsReady
                if (isTtsReady) {
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _speakingItemId.value = utteranceId
                        }

                        override fun onDone(utteranceId: String?) {
                            if (_speakingItemId.value == utteranceId) {
                                _speakingItemId.value = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (_speakingItemId.value == utteranceId) {
                                _speakingItemId.value = null
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (_speakingItemId.value == utteranceId) {
                                _speakingItemId.value = null
                            }
                        }
                    })
                } else {
                    Log.w(TAG, "TextToSpeech initialization returned status=$status")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create TextToSpeech engine", e)
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun startListening(
        language: LanguageInfo,
        tag: String = "home",
        onResult: (text: String, tag: String) -> Unit
    ) {
        stopSpeaking()
        if (!isSpeechRecognitionAvailable()) {
            _speechState.value = SpeechState.Error("Speech recognition service is unavailable on this device.")
            return
        }

        activeListenTag = tag
        onFinalSpeechResult = onResult

        try {
            destroyRecognizer()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _speechState.value = SpeechState.Listening(activeListenTag)
                }

                override fun onBeginningOfSpeech() {
                    _speechState.value = SpeechState.Listening(activeListenTag)
                }

                override fun onRmsChanged(rmsdB: Float) {
                    // Normalize typical speech RMS dB (-2..12) to 0..1
                    val normalized = ((rmsdB + 2f) / 14f).coerceIn(0.08f, 1f)
                    _rmsAmplitude.value = normalized
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _rmsAmplitude.value = 0f
                }

                override fun onError(error: Int) {
                    _rmsAmplitude.value = 0f
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network needed for speech recognition."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Tap mic and try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Try speaking closer to the mic."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer is busy. Please wait a moment."
                        else -> "Could not recognize speech. Please try again."
                    }
                    _speechState.value = SpeechState.Error(msg)
                }

                override fun onResults(results: Bundle?) {
                    _rmsAmplitude.value = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val recognized = matches?.firstOrNull().orEmpty().trim()
                    _speechState.value = SpeechState.Idle
                    if (recognized.isNotEmpty()) {
                        onFinalSpeechResult?.invoke(recognized, activeListenTag)
                    } else {
                        _speechState.value = SpeechState.Error("No speech detected.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                        .trim()
                    if (partial.isNotEmpty()) {
                        _speechState.value = SpeechState.Partial(partial, activeListenTag)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            _speechState.value = SpeechState.Listening(tag)
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error starting SpeechRecognizer", e)
            _rmsAmplitude.value = 0f
            _speechState.value = SpeechState.Error(e.localizedMessage ?: "Failed to start microphone.")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.w(TAG, "stopListening failed", e)
        }
        _rmsAmplitude.value = 0f
        if (_speechState.value is SpeechState.Listening || _speechState.value is SpeechState.Partial) {
            _speechState.value = SpeechState.Idle
        }
    }

    fun clearSpeechError() {
        if (_speechState.value is SpeechState.Error) {
            _speechState.value = SpeechState.Idle
        }
    }

    fun speak(
        text: String,
        language: LanguageInfo,
        gender: VoiceGender,
        speechRate: Float = 0.95f,
        itemId: String = UUID.randomUUID().toString()
    ) {
        val engine = tts ?: return
        if (!isTtsReady || text.isBlank()) return

        try {
            engine.stop()
            val locale = Locale.forLanguageTag(language.bcp47)
            val langResult = engine.setLanguage(locale)
            val useFallbackLocale = langResult == TextToSpeech.LANG_MISSING_DATA ||
                langResult == TextToSpeech.LANG_NOT_SUPPORTED
            val targetLocale = if (useFallbackLocale) {
                Locale.forLanguageTag(language.code)
            } else {
                locale
            }
            if (useFallbackLocale) {
                engine.setLanguage(targetLocale)
            }

            // Pick a matching gendered voice when installed on device; apply tasteful pitch shaping
            // so Male and Female modes are always clearly distinguishable across devices.
            val matchedVoice = findVoiceForGender(engine, targetLocale, gender)
            if (matchedVoice != null) {
                engine.voice = matchedVoice
                engine.setPitch(if (gender == VoiceGender.FEMALE) 1.04f else 0.92f)
            } else {
                engine.setPitch(if (gender == VoiceGender.FEMALE) 1.15f else 0.78f)
            }
            engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.4f))

            _speakingItemId.value = itemId
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, itemId)
        } catch (e: Exception) {
            Log.e(TAG, "TTS playback failed", e)
            _speakingItemId.value = null
        }
    }

    private fun findVoiceForGender(
        engine: TextToSpeech,
        locale: Locale,
        gender: VoiceGender
    ): Voice? {
        val voices = runCatching { engine.voices }.getOrNull() ?: return null
        val localeVoices = voices.filter { voice ->
            voice.locale.language.equals(locale.language, ignoreCase = true)
        }
        if (localeVoices.isEmpty()) return null

        val genderTokens = if (gender == VoiceGender.FEMALE) {
            listOf("female", "woman", "sfg", "tpf", "iol", "iob", "sfb", "f0", "f1", "f2", "f3")
        } else {
            listOf("male", "man", "iom", "iog", "sfb", "tpd", "m0", "m1", "m2", "m3")
        }

        val exactGenderMatch = localeVoices.firstOrNull { voice ->
            val name = voice.name.lowercase()
            val features = voice.features.joinToString(" ").lowercase()
            genderTokens.any { token -> name.contains(token) || features.contains(token) } &&
                !(gender == VoiceGender.MALE && name.contains("female"))
        }

        if (exactGenderMatch != null) return exactGenderMatch

        // Fallback: pick first vs second distinct voice in that locale for variation
        return if (gender == VoiceGender.FEMALE) {
            localeVoices.firstOrNull()
        } else {
            localeVoices.getOrNull(1) ?: localeVoices.lastOrNull()
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _speakingItemId.value = null
    }

    private fun destroyRecognizer() {
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
    }

    fun release() {
        destroyRecognizer()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }

    companion object {
        private const val TAG = "VoiceManager"
    }
}
