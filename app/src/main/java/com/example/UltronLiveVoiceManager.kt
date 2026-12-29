package com.example

import com.example.overlay.UltronOrbState
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@OptIn(PublicPreviewAPI::class)
class UltronLiveVoiceManager(
    private val femaleVoiceName: String = "Aoede"
) {
    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var liveSession: LiveSession? = null

    val isRunning: Boolean
        get() = liveSession != null

    suspend fun startVoice(onStateChange: (UltronOrbState) -> Unit) {
        if (liveSession != null) return

        onStateChange(UltronOrbState.THINKING)

        val systemPrompt = content {
            text("You are ULTRON AI. Speak naturally with a clear, warm female voice without sounding robotic.")
        }

        val liveModel = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
            modelName = "gemini-4-live",
            generationConfig = liveGenerationConfig {
                speechConfig = SpeechConfig(voice = Voice(femaleVoiceName))
            },
            systemInstruction = systemPrompt
        )

        val connected = liveModel.connect()
        liveSession = connected

        onStateChange(UltronOrbState.LISTENING)
        connected.startAudioConversation()
    }

    fun stopVoice(onStateChange: ((UltronOrbState) -> Unit)? = null) {
        val currentSession = liveSession
        liveSession = null

        if (currentSession == null) {
            onStateChange?.invoke(UltronOrbState.IDLE)
            return
        }

        managerScope.launch {
            try {
                currentSession.close()
            } catch (_: Exception) {
            } finally {
                onStateChange?.invoke(UltronOrbState.IDLE)
            }
        }
    }
}
