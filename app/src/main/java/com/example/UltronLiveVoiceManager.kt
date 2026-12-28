package com.example

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ExperimentalFirebaseAI
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig

@OptIn(ExperimentalFirebaseAI::class)
class UltronLiveVoiceManager {
    private var session: LiveSession? = null

    suspend fun startLiveVoice() {
        val model = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
            modelName = "gemini-4-live",
            generationConfig = liveGenerationConfig {
                responseModality = ResponseModality.AUDIO
            },
            systemInstruction = content {
                text("You are Ultron AI, a calm, sharp, and helpful voice assistant.")
            }
        )

        val liveSession = model.connect()
        session = liveSession
        liveSession.startAudioConversation()
    }

    fun stopLiveVoice() {
        session?.close()
        session = null
    }
}
