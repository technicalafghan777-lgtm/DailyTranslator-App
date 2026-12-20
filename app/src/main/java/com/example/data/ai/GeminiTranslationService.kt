package com.example.data.ai

import android.util.Log
import com.example.data.model.LanguageInfo
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiTranslationResult(
    val translatedText: String,
    val pronunciation: String,
    val alternativePhrasing: String,
    val detectedSourceCode: String
)

private const val TAG = "GeminiTranslationSvc"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiTranslationService {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translatedText" to Schema.string(description = "Accurate, natural translation in the target language"),
            "pronunciation" to Schema.string(description = "Helpful Latin phonetic transliteration for non-Latin scripts or empty string if identical alphabet"),
            "alternativePhrasing" to Schema.string(description = "One natural alternative or polite phrasing in the target language"),
            "detectedSourceCode" to Schema.string(description = "BCP-47 or ISO-639-1 code of the detected input language")
        ),
        optionalProperties = listOf("pronunciation", "alternativePhrasing", "detectedSourceCode")
    )

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Daily Translator, a fast, accurate, culturally fluent multilingual voice translator. " +
                        "Translate the user's input text faithfully into the exact requested target language. " +
                        "Preserve tone, politeness, names, and punctuation. Do not add commentary or explanations inside translatedText. " +
                        "Provide a clear Latin phonetic pronunciation guide when the target script is non-Latin (Arabic, Persian, Pashto, Dari, Urdu, Hindi, Chinese, Japanese, Korean, Russian, Greek, Thai, Hebrew, etc.). " +
                        "Respond strictly matching the requested JSON schema."
                )
            }
        )
    }

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun translate(
        text: String,
        sourceLang: LanguageInfo,
        targetLang: LanguageInfo,
        isConversationMode: Boolean = false
    ): Result<AiTranslationResult> {
        val styleHint = if (isConversationMode) {
            "This is a live spoken conversation. Keep the translation natural, concise, and easy to speak aloud."
        } else {
            "Provide an accurate, natural translation."
        }

        val prompt = buildString {
            appendLine("Source language: ${sourceLang.name} (${sourceLang.code})")
            appendLine("Target language: ${targetLang.name} (${targetLang.code})")
            appendLine("Style: $styleHint")
            appendLine("Text to translate:")
            append(text.trim())
        }

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Translation returned an empty response."))
            }

            val json = JSONObject(jsonString)
            val translated = json.optString("translatedText", "").trim()
            if (translated.isBlank()) {
                return Result.failure(IllegalStateException("Could not extract translated text from response."))
            }

            Result.success(
                AiTranslationResult(
                    translatedText = translated,
                    pronunciation = json.optString("pronunciation", "").trim(),
                    alternativePhrasing = json.optString("alternativePhrasing", "").trim(),
                    detectedSourceCode = json.optString("detectedSourceCode", sourceLang.code).trim()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Translation timed out after fallback attempt", e)
            Result.failure(Exception("Translation timed out. Check your connection or try offline mode.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI translation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Translation failed. Please try again.", e))
        }
    }
}
