package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiTranslationService
import com.example.data.audio.SpeechState
import com.example.data.audio.VoiceManager
import com.example.data.local.AppDatabase
import com.example.data.local.OfflinePackEntity
import com.example.data.local.OfflinePhrasebook
import com.example.data.local.SettingsRepository
import com.example.data.local.SubscriptionPlan
import com.example.data.local.ThemeMode
import com.example.data.local.TranslationRecord
import com.example.data.local.UserSettings
import com.example.data.local.VoiceGender
import com.example.data.model.LanguageCatalog
import com.example.data.model.LanguageInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface TranslationUiState {
    data object Idle : TranslationUiState
    data object Loading : TranslationUiState
    data class Success(
        val recordId: Long,
        val sourceText: String,
        val translatedText: String,
        val pronunciation: String,
        val alternativePhrasing: String,
        val sourceLang: LanguageInfo,
        val targetLang: LanguageInfo,
        val isFavorite: Boolean,
        val isOffline: Boolean,
        val mode: String
    ) : TranslationUiState
    data class Error(val message: String, val hasOfflineFallback: Boolean = false) : TranslationUiState
}

enum class SpeakerSide { A, B }

data class ConversationBubble(
    val id: String = UUID.randomUUID().toString(),
    val speaker: SpeakerSide,
    val sourceText: String,
    val translatedText: String,
    val pronunciation: String = "",
    val sourceLang: LanguageInfo,
    val targetLang: LanguageInfo,
    val isOffline: Boolean = false,
    val isTranslating: Boolean = false,
    val errorMessage: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class AppScreen {
    HOME, CONVERSATION, HISTORY, SETTINGS,
    LANGUAGE_PICKER_SOURCE, LANGUAGE_PICKER_TARGET,
    OFFLINE_PACKS, PREMIUM
}

enum class HistoryFilter(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    VOICE("Voice"),
    CONVERSATION("Live Chat")
}

class TranslatorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val dao = db.translationDao()
    private val settingsRepo = SettingsRepository(application)
    private val aiService = GeminiTranslationService()
    val voiceManager = VoiceManager(application)

    val settings: StateFlow<UserSettings> = settingsRepo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val history: StateFlow<List<TranslationRecord>> = dao.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedPacks: StateFlow<List<OfflinePackEntity>> = dao.getDownloadedPacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val speechState: StateFlow<SpeechState> = voiceManager.speechState
    val rmsAmplitude: StateFlow<Float> = voiceManager.rmsAmplitude
    val speakingItemId: StateFlow<String?> = voiceManager.speakingItemId

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _previousScreen = MutableStateFlow(AppScreen.HOME)

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _translationState = MutableStateFlow<TranslationUiState>(TranslationUiState.Idle)
    val translationState: StateFlow<TranslationUiState> = _translationState.asStateFlow()

    private val _conversation = MutableStateFlow<List<ConversationBubble>>(emptyList())
    val conversation: StateFlow<List<ConversationBubble>> = _conversation.asStateFlow()

    private val _activePackDownloads = MutableStateFlow<Map<String, Float>>(emptyMap())
    val activePackDownloads: StateFlow<Map<String, Float>> = _activePackDownloads.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isOnline = MutableStateFlow(checkNetworkAvailable())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _historyFilter = MutableStateFlow(HistoryFilter.ALL)
    val historyFilter: StateFlow<HistoryFilter> = _historyFilter.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    init {
        viewModelScope.launch {
            ensureDefaultOfflinePacks()
        }
        // Mirror partial speech recognition into input box when listening on home
        viewModelScope.launch {
            voiceManager.speechState.collect { state ->
                if (state is SpeechState.Partial && state.targetTag == "home") {
                    _inputText.value = state.text
                }
            }
        }
    }

    private suspend fun ensureDefaultOfflinePacks() {
        val prefs = getApplication<Application>().getSharedPreferences("dt_meta", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("default_packs_seeded", false)) {
            dao.upsertOfflinePack(
                OfflinePackEntity(
                    langCode = "en",
                    sizeMb = 38,
                    phraseCount = OfflinePhrasebook.phraseCountFor("en")
                )
            )
            dao.upsertOfflinePack(
                OfflinePackEntity(
                    langCode = "es",
                    sizeMb = 36,
                    phraseCount = OfflinePhrasebook.phraseCountFor("es")
                )
            )
            prefs.edit().putBoolean("default_packs_seeded", true).apply()
        }
    }

    fun refreshNetworkStatus() {
        _isOnline.value = checkNetworkAvailable()
    }

    private fun checkNetworkAvailable(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Navigation
    fun navigateTo(screen: AppScreen) {
        if (screen == AppScreen.LANGUAGE_PICKER_SOURCE ||
            screen == AppScreen.LANGUAGE_PICKER_TARGET ||
            screen == AppScreen.OFFLINE_PACKS ||
            screen == AppScreen.PREMIUM
        ) {
            if (_currentScreen.value != screen) {
                _previousScreen.value = _currentScreen.value
            }
        } else {
            _previousScreen.value = screen
        }
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        return when (_currentScreen.value) {
            AppScreen.LANGUAGE_PICKER_SOURCE,
            AppScreen.LANGUAGE_PICKER_TARGET,
            AppScreen.OFFLINE_PACKS,
            AppScreen.PREMIUM -> {
                _currentScreen.value = _previousScreen.value
                true
            }
            AppScreen.CONVERSATION, AppScreen.HISTORY, AppScreen.SETTINGS -> {
                _currentScreen.value = AppScreen.HOME
                true
            }
            AppScreen.HOME -> false
        }
    }

    // Input & Languages
    fun updateInputText(text: String) {
        _inputText.value = text
        if (text.isEmpty() && _translationState.value !is TranslationUiState.Loading) {
            _translationState.value = TranslationUiState.Idle
        }
    }

    fun clearInput() {
        _inputText.value = ""
        _translationState.value = TranslationUiState.Idle
        voiceManager.stopSpeaking()
    }

    fun selectLanguage(isSource: Boolean, code: String) {
        viewModelScope.launch {
            val current = settings.value
            if (isSource) {
                if (code == current.targetLangCode) {
                    settingsRepo.swapLanguages(code, current.sourceLangCode)
                } else {
                    settingsRepo.setSourceLang(code)
                }
            } else {
                if (code == current.sourceLangCode) {
                    settingsRepo.swapLanguages(current.targetLangCode, code)
                } else {
                    settingsRepo.setTargetLang(code)
                }
            }
            navigateBack()
        }
    }

    fun swapLanguages() {
        viewModelScope.launch {
            val current = settings.value
            settingsRepo.swapLanguages(current.targetLangCode, current.sourceLangCode)
            val state = _translationState.value
            if (state is TranslationUiState.Success) {
                _inputText.value = state.translatedText
                _translationState.value = TranslationUiState.Idle
            }
        }
    }

    // Translation
    fun translateCurrent(
        mode: String = TranslationRecord.MODE_TEXT,
        forceOffline: Boolean = false
    ) {
        val text = _inputText.value.trim()
        if (text.isBlank()) {
            _snackbarMessage.value = "Enter text or tap the mic to speak."
            return
        }
        val current = settings.value
        val sourceLang = LanguageCatalog.findByCode(current.sourceLangCode)
        val targetLang = LanguageCatalog.findByCode(current.targetLangCode)
        performTranslation(text, sourceLang, targetLang, mode, forceOffline)
    }

    private fun performTranslation(
        text: String,
        sourceLang: LanguageInfo,
        targetLang: LanguageInfo,
        mode: String,
        forceOffline: Boolean
    ) {
        viewModelScope.launch {
            refreshNetworkStatus()
            val shouldUseOffline = forceOffline || settings.value.offlineModeOnly || !_isOnline.value
            _translationState.value = TranslationUiState.Loading

            if (shouldUseOffline) {
                val cached = dao.findCachedTranslation(text, sourceLang.code, targetLang.code)
                if (cached != null) {
                    val savedId = dao.insertHistory(
                        cached.copy(id = 0, timestamp = System.currentTimeMillis(), mode = mode, isOffline = true)
                    )
                    _translationState.value = TranslationUiState.Success(
                        recordId = savedId,
                        sourceText = text,
                        translatedText = cached.translatedText,
                        pronunciation = cached.pronunciation,
                        alternativePhrasing = cached.alternativePhrasing,
                        sourceLang = sourceLang,
                        targetLang = targetLang,
                        isFavorite = cached.isFavorite,
                        isOffline = true,
                        mode = mode
                    )
                    if (settings.value.autoSpeak && mode == TranslationRecord.MODE_VOICE) {
                        speakText(cached.translatedText, targetLang, "home_result")
                    }
                    return@launch
                }

                val offlineHit = OfflinePhrasebook.translate(text, sourceLang.code, targetLang.code)
                if (offlineHit != null) {
                    val record = TranslationRecord(
                        sourceText = text,
                        translatedText = offlineHit.translatedText,
                        sourceLangCode = sourceLang.code,
                        targetLangCode = targetLang.code,
                        pronunciation = offlineHit.pronunciation,
                        mode = mode,
                        isOffline = true
                    )
                    val savedId = dao.insertHistory(record)
                    _translationState.value = TranslationUiState.Success(
                        recordId = savedId,
                        sourceText = text,
                        translatedText = offlineHit.translatedText,
                        pronunciation = offlineHit.pronunciation,
                        alternativePhrasing = "",
                        sourceLang = sourceLang,
                        targetLang = targetLang,
                        isFavorite = false,
                        isOffline = true,
                        mode = mode
                    )
                    if (settings.value.autoSpeak && mode == TranslationRecord.MODE_VOICE) {
                        speakText(offlineHit.translatedText, targetLang, "home_result")
                    }
                } else {
                    val reason = if (settings.value.offlineModeOnly) {
                        "Offline-only mode is on. Phrase not in your offline phrasebook or cache."
                    } else {
                        "You appear offline and this phrase is not cached yet."
                    }
                    _translationState.value = TranslationUiState.Error(reason, hasOfflineFallback = false)
                }
                return@launch
            }

            // Online Gemini AI translation via Firebase AI Logic
            val result = aiService.translate(
                text = text,
                sourceLang = sourceLang,
                targetLang = targetLang,
                isConversationMode = mode == TranslationRecord.MODE_CONVERSATION
            )

            result.onSuccess { aiResult ->
                val record = TranslationRecord(
                    sourceText = text,
                    translatedText = aiResult.translatedText,
                    sourceLangCode = sourceLang.code,
                    targetLangCode = targetLang.code,
                    pronunciation = aiResult.pronunciation,
                    alternativePhrasing = aiResult.alternativePhrasing,
                    mode = mode,
                    isOffline = false
                )
                val savedId = dao.insertHistory(record)
                _translationState.value = TranslationUiState.Success(
                    recordId = savedId,
                    sourceText = text,
                    translatedText = aiResult.translatedText,
                    pronunciation = aiResult.pronunciation,
                    alternativePhrasing = aiResult.alternativePhrasing,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    isFavorite = false,
                    isOffline = false,
                    mode = mode
                )
                if (settings.value.autoSpeak && mode == TranslationRecord.MODE_VOICE) {
                    speakText(aiResult.translatedText, targetLang, "home_result")
                }
            }.onFailure { error ->
                val hasOffline = OfflinePhrasebook.translate(text, sourceLang.code, targetLang.code) != null
                _translationState.value = TranslationUiState.Error(
                    message = error.localizedMessage ?: "Translation failed. Please try again.",
                    hasOfflineFallback = hasOffline
                )
            }
        }
    }

    // Voice & TTS
    fun startHomeVoiceInput() {
        val current = settings.value
        val sourceLang = LanguageCatalog.findByCode(current.sourceLangCode)
        voiceManager.startListening(language = sourceLang, tag = "home") { text, _ ->
            _inputText.value = text
            performTranslation(
                text = text,
                sourceLang = sourceLang,
                targetLang = LanguageCatalog.findByCode(settings.value.targetLangCode),
                mode = TranslationRecord.MODE_VOICE,
                forceOffline = false
            )
        }
    }

    fun startConversationVoiceInput(speaker: SpeakerSide) {
        val current = settings.value
        val langA = LanguageCatalog.findByCode(current.sourceLangCode)
        val langB = LanguageCatalog.findByCode(current.targetLangCode)
        val listenLang = if (speaker == SpeakerSide.A) langA else langB
        val tag = if (speaker == SpeakerSide.A) "conv_a" else "conv_b"

        voiceManager.startListening(language = listenLang, tag = tag) { text, _ ->
            sendConversationTurn(speaker, text)
        }
    }

    fun sendConversationTurn(speaker: SpeakerSide, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val current = settings.value
        val langA = LanguageCatalog.findByCode(current.sourceLangCode)
        val langB = LanguageCatalog.findByCode(current.targetLangCode)
        val src = if (speaker == SpeakerSide.A) langA else langB
        val dst = if (speaker == SpeakerSide.A) langB else langA

        val bubbleId = UUID.randomUUID().toString()
        val placeholder = ConversationBubble(
            id = bubbleId,
            speaker = speaker,
            sourceText = clean,
            translatedText = "",
            sourceLang = src,
            targetLang = dst,
            isTranslating = true
        )
        _conversation.update { it + placeholder }

        viewModelScope.launch {
            refreshNetworkStatus()
            val useOffline = settings.value.offlineModeOnly || !_isOnline.value
            if (useOffline) {
                val cached = dao.findCachedTranslation(clean, src.code, dst.code)
                val offline = OfflinePhrasebook.translate(clean, src.code, dst.code)
                val translated = cached?.translatedText ?: offline?.translatedText
                val pron = cached?.pronunciation ?: offline?.pronunciation.orEmpty()
                if (translated != null) {
                    updateBubble(bubbleId) {
                        it.copy(translatedText = translated, pronunciation = pron, isOffline = true, isTranslating = false)
                    }
                    dao.insertHistory(
                        TranslationRecord(
                            sourceText = clean,
                            translatedText = translated,
                            sourceLangCode = src.code,
                            targetLangCode = dst.code,
                            pronunciation = pron,
                            mode = TranslationRecord.MODE_CONVERSATION,
                            isOffline = true
                        )
                    )
                    if (settings.value.autoSpeak) {
                        speakText(translated, dst, bubbleId)
                    }
                } else {
                    updateBubble(bubbleId) {
                        it.copy(
                            isTranslating = false,
                            errorMessage = "Phrase not available offline."
                        )
                    }
                }
                return@launch
            }

            val result = aiService.translate(clean, src, dst, isConversationMode = true)
            result.onSuccess { ai ->
                updateBubble(bubbleId) {
                    it.copy(
                        translatedText = ai.translatedText,
                        pronunciation = ai.pronunciation,
                        isTranslating = false,
                        isOffline = false
                    )
                }
                dao.insertHistory(
                    TranslationRecord(
                        sourceText = clean,
                        translatedText = ai.translatedText,
                        sourceLangCode = src.code,
                        targetLangCode = dst.code,
                        pronunciation = ai.pronunciation,
                        alternativePhrasing = ai.alternativePhrasing,
                        mode = TranslationRecord.MODE_CONVERSATION,
                        isOffline = false
                    )
                )
                if (settings.value.autoSpeak) {
                    speakText(ai.translatedText, dst, bubbleId)
                }
            }.onFailure { err ->
                updateBubble(bubbleId) {
                    it.copy(
                        isTranslating = false,
                        errorMessage = err.localizedMessage ?: "Translation failed."
                    )
                }
            }
        }
    }

    private fun updateBubble(id: String, transform: (ConversationBubble) -> ConversationBubble) {
        _conversation.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    fun clearConversation() {
        voiceManager.stopSpeaking()
        _conversation.value = emptyList()
    }

    fun stopListening() {
        voiceManager.stopListening()
    }

    fun clearSpeechError() {
        voiceManager.clearSpeechError()
    }

    fun speakText(text: String, language: LanguageInfo, itemId: String) {
        if (speakingItemId.value == itemId) {
            voiceManager.stopSpeaking()
        } else {
            val s = settings.value
            voiceManager.speak(text, language, s.voiceGender, s.speechRate, itemId)
        }
    }

    fun previewVoice(gender: VoiceGender) {
        val sample = when (gender) {
            VoiceGender.FEMALE -> "Hello! Welcome to Daily Translator. Your voice assistant is ready."
            VoiceGender.MALE -> "Hello! Welcome to Daily Translator. Speak anytime to translate instantly."
        }
        voiceManager.speak(
            text = sample,
            language = LanguageCatalog.findByCode("en"),
            gender = gender,
            speechRate = settings.value.speechRate,
            itemId = "voice_preview_${gender.name}"
        )
    }

    // History actions
    fun toggleResultFavorite() {
        val state = _translationState.value
        if (state is TranslationUiState.Success) {
            val newFav = !state.isFavorite
            _translationState.value = state.copy(isFavorite = newFav)
            viewModelScope.launch {
                dao.setFavorite(state.recordId, newFav)
            }
        }
    }

    fun toggleHistoryFavorite(record: TranslationRecord) {
        viewModelScope.launch {
            dao.setFavorite(record.id, !record.isFavorite)
        }
    }

    fun deleteHistoryItem(record: TranslationRecord) {
        viewModelScope.launch {
            dao.deleteById(record.id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            dao.clearAllHistory()
            _snackbarMessage.value = "Translation history cleared."
        }
    }

    fun openHistoryInHome(record: TranslationRecord) {
        viewModelScope.launch {
            settingsRepo.swapLanguages(record.sourceLangCode, record.targetLangCode)
            _inputText.value = record.sourceText
            _translationState.value = TranslationUiState.Success(
                recordId = record.id,
                sourceText = record.sourceText,
                translatedText = record.translatedText,
                pronunciation = record.pronunciation,
                alternativePhrasing = record.alternativePhrasing,
                sourceLang = LanguageCatalog.findByCode(record.sourceLangCode),
                targetLang = LanguageCatalog.findByCode(record.targetLangCode),
                isFavorite = record.isFavorite,
                isOffline = record.isOffline,
                mode = record.mode
            )
            navigateTo(AppScreen.HOME)
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        _historyFilter.value = filter
    }

    fun setHistoryQuery(query: String) {
        _historyQuery.value = query
    }

    // Offline packs
    fun downloadOfflinePack(language: LanguageInfo) {
        if (_activePackDownloads.value.containsKey(language.code)) return
        viewModelScope.launch {
            for (step in 1..10) {
                _activePackDownloads.update { it + (language.code to (step / 10f)) }
                delay(90L)
            }
            dao.upsertOfflinePack(
                OfflinePackEntity(
                    langCode = language.code,
                    isDownloaded = true,
                    sizeMb = language.offlineSizeMb,
                    phraseCount = OfflinePhrasebook.phraseCountFor(language.code),
                    downloadedAt = System.currentTimeMillis()
                )
            )
            _activePackDownloads.update { it - language.code }
            _snackbarMessage.value = "${language.name} offline pack ready."
        }
    }

    fun removeOfflinePack(langCode: String) {
        viewModelScope.launch {
            dao.deleteOfflinePack(langCode)
            _snackbarMessage.value = "Offline pack removed."
        }
    }

    // Settings
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun setVoiceGender(gender: VoiceGender) {
        viewModelScope.launch { settingsRepo.setVoiceGender(gender) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { settingsRepo.setSpeechRate(rate) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoSpeak(enabled) }
    }

    fun setOfflineModeOnly(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setOfflineModeOnly(enabled) }
    }

    fun selectPlan(plan: SubscriptionPlan) {
        viewModelScope.launch { settingsRepo.setSelectedPlan(plan) }
    }

    fun setPremiumPreview(active: Boolean) {
        viewModelScope.launch {
            settingsRepo.setPremiumActive(active)
            _snackbarMessage.value = if (active) {
                "Daily Translator Pro preview unlocked on this device."
            } else {
                "Switched back to Free plan preview."
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
