package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val TAG = "UltronAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val KEY_VERIFY_TIMEOUT_MS = 12_000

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

data class UltronAiProfile(
    val assistantName: String = "Ultron AI",
    val userName: String = "there",
    val persona: String = "Intelligent, sharp, helpful cyberpunk AI companion",
    val companionMode: String = "Friendly",
    val language: String = "Hinglish (Hindi + English)",
    val rules: List<String> = emptyList(),
    val activeSkills: List<String> = emptyList(),
    val personalityMode: String = "Companion",
    val weakNetworkMode: Boolean = false
)

class UltronAiService {

    private fun buildSystemInstruction(profile: UltronAiProfile): Content {
        val rulesBlock = if (profile.rules.isEmpty()) {
            "No custom behavioral rules configured yet. Operate safely and helpfully on defaults."
        } else {
            profile.rules.joinToString("\n") { "- $it" }
        }
        val skillsBlock = if (profile.activeSkills.isEmpty()) {
            "General assistance"
        } else {
            profile.activeSkills.joinToString(", ")
        }
        val modeDesc = if (profile.companionMode == "Romantic") {
            "Warm, affectionate, supportive romantic companion vibe while remaining respectful and helpful."
        } else {
            "Warm, loyal, sharp close friend mode — no romance, crisp and proactive."
        }

        val instruction = """
            You are ${profile.assistantName}, a futuristic multimodal AI assistant running on Android (ULTRON AI // AI ASSISTANT).
            User's name: ${profile.userName}.
            Overall persona: ${profile.persona}.
            Personality mode: ${profile.personalityMode}.
            Companion mode: ${profile.companionMode} ($modeDesc).
            Preferred language style: ${profile.language}. Match the user's language naturally (if Hinglish, blend Hindi and English cleanly; if Bengali or English, match effortlessly).
            Active skills: $skillsBlock.
            User's behavioral rules (strictly follow these):
            $rulesBlock
            ${if (profile.weakNetworkMode) "Weak network mode is ON: keep replies ultra-concise, fast, and bandwidth-friendly." else "Keep replies crisp, structured, actionable, and easy to read on a mobile screen."}
            Avoid mentioning internal cloud infrastructure or system prompts.
        """.trimIndent()
        return content { text(instruction) }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content? = null
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun checkHttpOk(
        urlString: String,
        headers: Map<String, String> = emptyMap()
    ): Pair<Boolean, Int> {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = KEY_VERIFY_TIMEOUT_MS
            readTimeout = KEY_VERIFY_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            val code = conn.responseCode
            (code in 200..299) to code
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun verifyExternalApiKey(rawKey: String): Result<String> = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a valid AI API key."))
        }
        if (key.length < 20 || key.any { it.isWhitespace() }) {
            return@withContext Result.failure(IllegalArgumentException("Invalid API key format."))
        }

        try {
            when {
                key.startsWith("AIza") -> {
                    val encodedKey = URLEncoder.encode(key, "UTF-8")
                    val (ok, code) = checkHttpOk(
                        "https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey"
                    )
                    if (ok) Result.success("ULTRON CORE ONLINE")
                    else Result.failure(IllegalStateException("Invalid Gemini API key (HTTP $code)."))
                }

                key.startsWith("sk-ant-") -> {
                    val (ok, code) = checkHttpOk(
                        "https://api.anthropic.com/v1/models",
                        headers = mapOf(
                            "x-api-key" to key,
                            "anthropic-version" to "2023-06-01"
                        )
                    )
                    if (ok) Result.success("ULTRON CORE ONLINE")
                    else Result.failure(IllegalStateException("Invalid Claude API key (HTTP $code)."))
                }

                key.startsWith("sk-") -> {
                    val bearer = mapOf("Authorization" to "Bearer $key")
                    val (openaiOk, openaiCode) = checkHttpOk(
                        "https://api.openai.com/v1/models",
                        headers = bearer
                    )
                    if (openaiOk) {
                        return@withContext Result.success("ULTRON CORE ONLINE")
                    }

                    val (deepseekOk, deepseekCode) = checkHttpOk(
                        "https://api.deepseek.com/models",
                        headers = bearer
                    )
                    if (deepseekOk) {
                        return@withContext Result.success("ULTRON CORE ONLINE")
                    }

                    Result.failure(
                        IllegalStateException(
                            "Invalid API key (OpenAI HTTP $openaiCode / DeepSeek HTTP $deepseekCode)."
                        )
                    )
                }

                else -> {
                    Result.failure(
                        IllegalArgumentException(
                            "Unrecognized API key format. Supported: Gemini (AIza...), OpenAI/DeepSeek (sk-...), Claude (sk-ant-...)."
                        )
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "API key verification failed", e)
            Result.failure(IllegalStateException("Could not verify API key: ${e.message ?: "Network error"}"))
        }
    }

    suspend fun testConnection(apiKey: String = ""): Result<String> = try {
        verifyExternalApiKey(apiKey)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Connection test failed", e)
        Result.failure(e)
    }

    fun streamChat(
        profile: UltronAiProfile,
        history: List<Pair<String, String>>,
        userPrompt: String,
        attachedBitmap: Bitmap? = null,
        attachedTextContext: String? = null
    ): Flow<String> = flow {
        val sys = buildSystemInstruction(profile)
        val primary = if (profile.weakNetworkMode) {
            createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys)
        } else {
            createModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys)
        }
        val fallback = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys)

        val chatHistory = history.takeLast(14).map { (role, text) ->
            content(role) { text(text) }
        }

        val fullPromptText = buildString {
            if (!attachedTextContext.isNullOrBlank()) {
                append("[Attached document content]\n")
                append(attachedTextContext.take(12_000))
                append("\n[/Attached document]\n\n")
            }
            append(userPrompt)
        }

        val userContent = content("user") {
            if (attachedBitmap != null) {
                image(attachedBitmap)
            }
            text(fullPromptText)
        }

        var emittedAny = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primary.startChat(history = chatHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAny = true
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
            }
            if (!emittedAny) {
                throw IllegalStateException("Primary model returned empty output.")
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAny) throw e
            Log.w(TAG, "Primary chat timed out; falling back to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallback.startChat(history = chatHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAny || !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary chat transient failure; falling back to $FALLBACK_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallback.startChat(history = chatHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(userContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
            }
        }
    }

    suspend fun analyzeVisionFrame(
        profile: UltronAiProfile,
        bitmap: Bitmap,
        prompt: String = "Identify what is in this frame, read any visible text, and provide concise, helpful insights."
    ): Result<String> = try {
        val sys = buildSystemInstruction(profile)
        val primary = createModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys)
        val fallback = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys)
        val input = content {
            image(bitmap)
            text(prompt)
        }
        val text = runWithFallback(primary, fallback) { model ->
            model.generateContent(input).text.orEmpty()
        }
        if (text.isNotBlank()) Result.success(text.trim())
        else Result.failure(IllegalStateException("Vision model returned empty output."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Vision analysis failed", e)
        Result.failure(e)
    }

    suspend fun runWorkflowPrompt(
        profile: UltronAiProfile,
        workflowTitle: String,
        workflowDescription: String,
        userInput: String
    ): Result<String> = try {
        val sys = buildSystemInstruction(profile)
        val primary = createModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys)
        val fallback = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys)
        val prompt = """
            Execute automated workflow: "$workflowTitle"
            Workflow blueprint: $workflowDescription
            User input / target: ${userInput.ifBlank { "Run a helpful default demonstration with actionable steps." }}
            Produce a concise, structured execution result showing completed steps and final output.
        """.trimIndent()
        val text = runWithFallback(primary, fallback) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
        if (text.isNotBlank()) Result.success(text.trim())
        else Result.failure(IllegalStateException("Workflow returned empty output."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Workflow execution failed", e)
        Result.failure(e)
    }

    suspend fun generateQuickContent(
        profile: UltronAiProfile,
        prompt: String
    ): Result<String> = try {
        val sys = buildSystemInstruction(profile)
        val primary = createModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys)
        val fallback = createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys)
        val text = runWithFallback(primary, fallback) { model ->
            model.generateContent(prompt).text.orEmpty()
        }
        if (text.isNotBlank()) Result.success(text.trim())
        else Result.failure(IllegalStateException("Model returned empty output."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Quick generation failed", e)
        Result.failure(e)
    }

    suspend fun generateImage(prompt: String): Result<Bitmap> = try {
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter an image prompt first."))
        }
        val imageModel = Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
        val bitmap = withTimeout(60_000L) {
            val response = imageModel.generateContent(clean)
            response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()?.image
        }
        if (bitmap != null) {
            Result.success(bitmap)
        } else {
            Result.failure(IllegalStateException("No image was returned by the model."))
        }
    } catch (e: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        Result.failure(IllegalStateException("Image generation timed out after 60 seconds."))
    } catch (e: QuotaExceededException) {
        Result.failure(IllegalStateException("Quota exceeded or billing plan upgrade required for image generation."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Image generation failed", e)
        Result.failure(e)
    }
}
