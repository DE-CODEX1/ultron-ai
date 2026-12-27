package com.example.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class UltronVoiceManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
            if (isReady) {
                tts?.language = Locale.US
            } else {
                Log.w("UltronVoice", "TextToSpeech init failed with status $status")
            }
        }
    }

    fun speak(
        text: String,
        voiceProfile: String = "Ultron AI",
        variant: String = "Breezy",
        languageLabel: String = "Hinglish"
    ) {
        val engine = tts ?: return
        if (!isReady) return

        val locale = when {
            languageLabel.contains("Bengali", ignoreCase = true) -> Locale.forLanguageTag("bn-IN")
            languageLabel.contains("Hindi", ignoreCase = true) -> Locale.forLanguageTag("hi-IN")
            else -> Locale.US
        }
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }

        val basePitch = when (voiceProfile) {
            "Venom" -> 0.65f
            "Jarvis" -> 0.92f
            "Friday" -> 1.15f
            else -> 0.85f
        }
        val variantOffset = when (variant) {
            "Breezy" -> 0.05f
            "Firm" -> -0.06f
            "Youthful" -> 0.14f
            "Bright" -> 0.10f
            else -> 0f
        }
        val speechRate = when (variant) {
            "Breezy" -> 1.02f
            "Firm" -> 0.95f
            "Youthful" -> 1.10f
            "Bright" -> 1.06f
            else -> 1.0f
        }

        engine.setPitch((basePitch + variantOffset).coerceIn(0.5f, 1.5f))
        engine.setSpeechRate(speechRate)
        engine.speak(text.take(600), TextToSpeech.QUEUE_FLUSH, null, "ultron_utt_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
