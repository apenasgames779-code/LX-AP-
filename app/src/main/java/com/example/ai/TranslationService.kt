package com.example.ai

import android.util.Log
import com.example.i18n.AppLanguage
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

private const val TAG = "TranslationService"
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

data class TranslatedFields(
    val title: String,
    val description: String,
    val instructions: String = ""
)

sealed interface TranslationResult {
    data class Success(val data: TranslatedFields) : TranslationResult
    data class Error(val message: String) : TranslationResult
}

class TranslationService {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Faithful translation of the original title"),
            "description" to Schema.string(description = "Faithful translation of the original description"),
            "instructions" to Schema.string(
                description = "Faithful translation of redemption instructions, or empty string if none",
                nullable = true
            )
        ),
        optionalProperties = listOf("instructions")
    )

    private val systemPrompt = content {
        text(
            """
            You are a precise professional gaming journalism translator.
            Translate faithfully from the source language into the requested target language.
            RULES:
            - Preserve proper nouns, game titles (unless officially localized), studio names, platform names, prices, percentages, currencies, and dates accurately.
            - Do NOT invent, add, omit, or alter any facts, prices, dates, or claims.
            - Keep natural gamer terminology appropriate to the target language.
            - Respond strictly following the provided JSON schema.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = translationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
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

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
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

    suspend fun translateContent(
        title: String,
        description: String,
        instructions: String = "",
        sourceLangCode: String,
        targetLanguage: AppLanguage
    ): TranslationResult {
        val prompt = buildString {
            appendLine("Source language code: $sourceLangCode")
            appendLine("Target language: ${targetLanguage.englishName} (${targetLanguage.bcp47Tag})")
            appendLine("Title: $title")
            appendLine("Description: $description")
            if (instructions.isNotBlank()) {
                appendLine("Instructions: $instructions")
            }
        }

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return TranslationResult.Error("Empty translation response.")
            }

            val json = JSONObject(jsonString)
            val translatedTitle = json.optString("title", "").ifBlank { title }
            val translatedDescription = json.optString("description", "").ifBlank { description }
            val translatedInstructions = if (instructions.isNotBlank()) {
                json.optString("instructions", "").ifBlank { instructions }
            } else {
                ""
            }

            TranslationResult.Success(
                TranslatedFields(
                    title = translatedTitle,
                    description = translatedDescription,
                    instructions = translatedInstructions
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Translation timed out after fallback", e)
            TranslationResult.Error("TIMEOUT")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Translation failed", e)
            TranslationResult.Error(e.localizedMessage ?: "TRANSLATION_FAILED")
        }
    }
}
