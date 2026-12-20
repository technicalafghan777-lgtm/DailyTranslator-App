package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "daily_translator_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class VoiceGender(val label: String) {
    FEMALE("Female"),
    MALE("Male")
}

enum class SubscriptionPlan(val label: String, val price: String, val period: String, val badge: String?) {
    YEARLY("Annual Pro", "$39.99", "per year ($3.33/mo)", "Save 50%"),
    MONTHLY("Monthly Pro", "$6.99", "per month", null)
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val voiceGender: VoiceGender = VoiceGender.FEMALE,
    val speechRate: Float = 0.95f,
    val autoSpeak: Boolean = true,
    val offlineModeOnly: Boolean = false,
    val sourceLangCode: String = "en",
    val targetLangCode: String = "es",
    val recentLangCodes: List<String> = listOf("en", "es", "fr", "ar", "ur", "ps"),
    val isPremiumActive: Boolean = false,
    val selectedPlan: SubscriptionPlan = SubscriptionPlan.YEARLY
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val OFFLINE_ONLY = booleanPreferencesKey("offline_only")
        val SOURCE_LANG = stringPreferencesKey("source_lang")
        val TARGET_LANG = stringPreferencesKey("target_lang")
        val RECENT_LANGS = stringPreferencesKey("recent_langs")
        val PREMIUM_ACTIVE = booleanPreferencesKey("premium_active")
        val SELECTED_PLAN = stringPreferencesKey("selected_plan")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val genderName = prefs[Keys.VOICE_GENDER] ?: VoiceGender.FEMALE.name
        val planName = prefs[Keys.SELECTED_PLAN] ?: SubscriptionPlan.YEARLY.name
        val recentRaw = prefs[Keys.RECENT_LANGS] ?: "en,es,fr,ar,ur,ps"
        UserSettings(
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
            voiceGender = runCatching { VoiceGender.valueOf(genderName) }.getOrDefault(VoiceGender.FEMALE),
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 0.95f).coerceIn(0.6f, 1.4f),
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
            offlineModeOnly = prefs[Keys.OFFLINE_ONLY] ?: false,
            sourceLangCode = prefs[Keys.SOURCE_LANG] ?: "en",
            targetLangCode = prefs[Keys.TARGET_LANG] ?: "es",
            recentLangCodes = recentRaw.split(",").filter { it.isNotBlank() }.distinct(),
            isPremiumActive = prefs[Keys.PREMIUM_ACTIVE] ?: false,
            selectedPlan = runCatching { SubscriptionPlan.valueOf(planName) }.getOrDefault(SubscriptionPlan.YEARLY)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setVoiceGender(gender: VoiceGender) {
        context.dataStore.edit { it[Keys.VOICE_GENDER] = gender.name }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.4f) }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_ONLY] = enabled }
    }

    suspend fun setSourceLang(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SOURCE_LANG] = code
            addRecent(prefs, code)
        }
    }

    suspend fun setTargetLang(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TARGET_LANG] = code
            addRecent(prefs, code)
        }
    }

    suspend fun swapLanguages(newSource: String, newTarget: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SOURCE_LANG] = newSource
            prefs[Keys.TARGET_LANG] = newTarget
        }
    }

    suspend fun setPremiumActive(active: Boolean) {
        context.dataStore.edit { it[Keys.PREMIUM_ACTIVE] = active }
    }

    suspend fun setSelectedPlan(plan: SubscriptionPlan) {
        context.dataStore.edit { it[Keys.SELECTED_PLAN] = plan.name }
    }

    private fun addRecent(prefs: androidx.datastore.preferences.core.MutablePreferences, code: String) {
        val current = (prefs[Keys.RECENT_LANGS] ?: "en,es,fr,ar,ur,ps")
            .split(",")
            .filter { it.isNotBlank() && it != code }
        prefs[Keys.RECENT_LANGS] = (listOf(code) + current).take(8).joinToString(",")
    }
}
