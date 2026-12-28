package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ultronDataStore: DataStore<Preferences> by preferencesDataStore(name = "ultron_prefs")

data class UltronSettingsState(
    val setupCompleted: Boolean = false,
    val freeModeActive: Boolean = true,
    val freeModeMinutesLeft: Int = 10,
    val energyBalance: Int = 1,

    // Screen 14: Personal Identity
    val userName: String = "Ultron AI",
    val userGender: String = "Prefer not to say",
    val userPhone: String = "",

    // Screen 15: Music & Gemini Key Note
    val defaultMusicPlayer: String = "YT Music",
    val favoriteSong: String = "Kesariya",
    val customGeminiKeyHint: String = "",

    // Screen 16: YouTube Integration
    val youtubeHandle: String = "",
    val youtubeApiKey: String = "",

    // Screen 17: Persona & Girlfriend Mode
    val assistantName: String = "Ultron AI",
    val personaVibe: String = "Smart Cyberpunk Companion",
    val companionMode: String = "Friendly", // "Friendly" or "Romantic"

    // Screen 18: Memory & Voice Selector
    val autoRemember: Boolean = true,
    val incognitoMode: Boolean = false,
    val selectedVoiceProfile: String = "Ultron AI", // Ultron AI | Friday | Venom | Jarvis
    val selectedVoiceVariant: String = "Breezy", // Breezy | Firm | Youthful | Bright

    // Screen 19: Conversation Mode & Custom TTS
    val conversationMode: Boolean = true,
    val customTtsKey: String = "",

    // Screen 20: Message Alerts & Reels Auto-scroll
    val whatsappAlerts: Boolean = true,
    val readAloudSleeping: Boolean = false,
    val instagramAutoScroll: Boolean = false,

    // Screen 21: Language, Wake Word & Proactive Loop
    val language: String = "Hinglish (Hindi + English)",
    val autoStartWakeWord: Boolean = true,
    val proactiveMode: Boolean = false,
    val proactiveTimeout: String = "Never", // Never | 5 min | 10 min

    // Screen 22: Call Announcement & Driving Mode
    val announceCalls: Boolean = false,
    val keepRingtonePlaying: Boolean = true,
    val drivingMode: Boolean = false,
    val drivingAutoReply: String = "I'm driving right now. Will call you back shortly.",

    // Screen 26: Sub-agents
    val subAgentGeminiDefault: Boolean = true,
    val preferredSubAgentProvider: String = "Gemini Free (Default)",
    val subAgentEndpointKey: String = "",

    // Screen 27-28: Email SMTP
    val smtpEmail: String = "",
    val smtpAppPassword: String = "",
    val smtpSenderName: String = "",
    val smtpSignature: String = "Sent via ULTRON AI // AI ASSISTANT",
    val smtpHost: String = "",
    val smtpPort: String = "465",

    // Screen 30: Social Media
    val socialHandle: String = "@yourname",
    val socialPlatform: String = "Instagram", // Instagram | Facebook
    val socialCaptionVoice: String = "motivational, simple",
    val dailyStoryEnabled: Boolean = true,
    val dailyStoryQuote: String = "",

    // Connectors & Security toggles
    val connectedServices: Set<String> = setOf("Google AI Studio"),
    val touchGuardEnabled: Boolean = true,
    val voiceGuardianEnabled: Boolean = true,
    val pcBridgePaired: Boolean = false,
    val pcHostName: String = "",
    val mapsPlacesEnabled: Boolean = false,
    val weakNetworkMode: Boolean = false,
    val personalityMode: String = "Companion" // Friendly | Professional | Companion
)

class UltronPreferences(private val context: Context) {

    private object Keys {
        val SETUP_COMPLETED = booleanPreferencesKey("setup_completed")
        val FREE_MODE_ACTIVE = booleanPreferencesKey("free_mode_active")
        val FREE_MODE_MINS = intPreferencesKey("free_mode_mins")
        val ENERGY_BALANCE = intPreferencesKey("energy_balance")

        val USER_NAME = stringPreferencesKey("user_name")
        val USER_GENDER = stringPreferencesKey("user_gender")
        val USER_PHONE = stringPreferencesKey("user_phone")

        val DEFAULT_MUSIC = stringPreferencesKey("default_music")
        val FAVORITE_SONG = stringPreferencesKey("favorite_song")
        val GEMINI_KEY_HINT = stringPreferencesKey("gemini_key_hint")

        val YT_HANDLE = stringPreferencesKey("yt_handle")
        val YT_API_KEY = stringPreferencesKey("yt_api_key")

        val ASSISTANT_NAME = stringPreferencesKey("assistant_name")
        val PERSONA_VIBE = stringPreferencesKey("persona_vibe")
        val COMPANION_MODE = stringPreferencesKey("companion_mode")

        val AUTO_REMEMBER = booleanPreferencesKey("auto_remember")
        val INCOGNITO = booleanPreferencesKey("incognito")
        val VOICE_PROFILE = stringPreferencesKey("voice_profile")
        val VOICE_VARIANT = stringPreferencesKey("voice_variant")

        val CONVERSATION_MODE = booleanPreferencesKey("conversation_mode")
        val CUSTOM_TTS_KEY = stringPreferencesKey("custom_tts_key")

        val WA_ALERTS = booleanPreferencesKey("wa_alerts")
        val READ_ALOUD_SLEEP = booleanPreferencesKey("read_aloud_sleep")
        val IG_AUTO_SCROLL = booleanPreferencesKey("ig_auto_scroll")

        val LANGUAGE = stringPreferencesKey("language")
        val AUTO_START_WAKE = booleanPreferencesKey("auto_start_wake")
        val PROACTIVE_MODE = booleanPreferencesKey("proactive_mode")
        val PROACTIVE_TIMEOUT = stringPreferencesKey("proactive_timeout")

        val ANNOUNCE_CALLS = booleanPreferencesKey("announce_calls")
        val KEEP_RINGTONE = booleanPreferencesKey("keep_ringtone")
        val DRIVING_MODE = booleanPreferencesKey("driving_mode")
        val DRIVING_REPLY = stringPreferencesKey("driving_reply")

        val SUB_AGENT_DEFAULT = booleanPreferencesKey("sub_agent_default")
        val SUB_AGENT_PROVIDER = stringPreferencesKey("sub_agent_provider")
        val SUB_AGENT_KEY = stringPreferencesKey("sub_agent_key")

        val SMTP_EMAIL = stringPreferencesKey("smtp_email")
        val SMTP_PASS = stringPreferencesKey("smtp_pass")
        val SMTP_SENDER = stringPreferencesKey("smtp_sender")
        val SMTP_SIG = stringPreferencesKey("smtp_sig")
        val SMTP_HOST = stringPreferencesKey("smtp_host")
        val SMTP_PORT = stringPreferencesKey("smtp_port")

        val SOCIAL_HANDLE = stringPreferencesKey("social_handle")
        val SOCIAL_PLATFORM = stringPreferencesKey("social_platform")
        val SOCIAL_VOICE = stringPreferencesKey("social_voice")
        val DAILY_STORY = booleanPreferencesKey("daily_story")
        val DAILY_STORY_QUOTE = stringPreferencesKey("daily_story_quote")

        val CONNECTORS = stringSetPreferencesKey("connectors")
        val TOUCH_GUARD = booleanPreferencesKey("touch_guard")
        val VOICE_GUARDIAN = booleanPreferencesKey("voice_guardian")
        val PC_PAIRED = booleanPreferencesKey("pc_paired")
        val PC_HOST = stringPreferencesKey("pc_host")
        val MAPS_PLACES = booleanPreferencesKey("maps_places")
        val WEAK_NETWORK = booleanPreferencesKey("weak_network_mode")
        val PERSONALITY_MODE = stringPreferencesKey("personality_mode")
    }

    val settingsFlow: Flow<UltronSettingsState> = context.ultronDataStore.data.map { p ->
        UltronSettingsState(
            setupCompleted = p[Keys.SETUP_COMPLETED] ?: false,
            freeModeActive = p[Keys.FREE_MODE_ACTIVE] ?: true,
            freeModeMinutesLeft = p[Keys.FREE_MODE_MINS] ?: 10,
            energyBalance = p[Keys.ENERGY_BALANCE] ?: 1,
            userName = p[Keys.USER_NAME] ?: "Ultron AI",
            userGender = p[Keys.USER_GENDER] ?: "Prefer not to say",
            userPhone = p[Keys.USER_PHONE] ?: "",
            defaultMusicPlayer = p[Keys.DEFAULT_MUSIC] ?: "YT Music",
            favoriteSong = p[Keys.FAVORITE_SONG] ?: "Kesariya",
            customGeminiKeyHint = p[Keys.GEMINI_KEY_HINT] ?: "",
            youtubeHandle = p[Keys.YT_HANDLE] ?: "",
            youtubeApiKey = p[Keys.YT_API_KEY] ?: "",
            assistantName = p[Keys.ASSISTANT_NAME] ?: "Ultron AI",
            personaVibe = p[Keys.PERSONA_VIBE] ?: "Smart Cyberpunk Companion",
            companionMode = p[Keys.COMPANION_MODE] ?: "Friendly",
            autoRemember = p[Keys.AUTO_REMEMBER] ?: true,
            incognitoMode = p[Keys.INCOGNITO] ?: false,
            selectedVoiceProfile = p[Keys.VOICE_PROFILE] ?: "Ultron AI",
            selectedVoiceVariant = p[Keys.VOICE_VARIANT] ?: "Breezy",
            conversationMode = p[Keys.CONVERSATION_MODE] ?: true,
            customTtsKey = p[Keys.CUSTOM_TTS_KEY] ?: "",
            whatsappAlerts = p[Keys.WA_ALERTS] ?: true,
            readAloudSleeping = p[Keys.READ_ALOUD_SLEEP] ?: false,
            instagramAutoScroll = p[Keys.IG_AUTO_SCROLL] ?: false,
            language = p[Keys.LANGUAGE] ?: "Hinglish (Hindi + English)",
            autoStartWakeWord = p[Keys.AUTO_START_WAKE] ?: true,
            proactiveMode = p[Keys.PROACTIVE_MODE] ?: false,
            proactiveTimeout = p[Keys.PROACTIVE_TIMEOUT] ?: "Never",
            announceCalls = p[Keys.ANNOUNCE_CALLS] ?: false,
            keepRingtonePlaying = p[Keys.KEEP_RINGTONE] ?: true,
            drivingMode = p[Keys.DRIVING_MODE] ?: false,
            drivingAutoReply = p[Keys.DRIVING_REPLY] ?: "I'm driving right now. Will call you back shortly.",
            subAgentGeminiDefault = p[Keys.SUB_AGENT_DEFAULT] ?: true,
            preferredSubAgentProvider = p[Keys.SUB_AGENT_PROVIDER] ?: "Gemini Free (Default)",
            subAgentEndpointKey = p[Keys.SUB_AGENT_KEY] ?: "",
            smtpEmail = p[Keys.SMTP_EMAIL] ?: "",
            smtpAppPassword = p[Keys.SMTP_PASS] ?: "",
            smtpSenderName = p[Keys.SMTP_SENDER] ?: "",
            smtpSignature = p[Keys.SMTP_SIG] ?: "Sent via ULTRON AI // AI ASSISTANT",
            smtpHost = p[Keys.SMTP_HOST] ?: "",
            smtpPort = p[Keys.SMTP_PORT] ?: "465",
            socialHandle = p[Keys.SOCIAL_HANDLE] ?: "@yourname",
            socialPlatform = p[Keys.SOCIAL_PLATFORM] ?: "Instagram",
            socialCaptionVoice = p[Keys.SOCIAL_VOICE] ?: "motivational, simple",
            dailyStoryEnabled = p[Keys.DAILY_STORY] ?: true,
            dailyStoryQuote = p[Keys.DAILY_STORY_QUOTE] ?: "",
            connectedServices = p[Keys.CONNECTORS] ?: setOf("Google AI Studio"),
            touchGuardEnabled = p[Keys.TOUCH_GUARD] ?: true,
            voiceGuardianEnabled = p[Keys.VOICE_GUARDIAN] ?: true,
            pcBridgePaired = p[Keys.PC_PAIRED] ?: false,
            pcHostName = p[Keys.PC_HOST] ?: "",
            mapsPlacesEnabled = p[Keys.MAPS_PLACES] ?: false,
            weakNetworkMode = p[Keys.WEAK_NETWORK] ?: false,
            personalityMode = p[Keys.PERSONALITY_MODE] ?: "Companion"
        )
    }

    suspend fun update(block: (UltronSettingsState) -> UltronSettingsState) {
        context.ultronDataStore.edit { p ->
            val current = UltronSettingsState(
                setupCompleted = p[Keys.SETUP_COMPLETED] ?: false,
                freeModeActive = p[Keys.FREE_MODE_ACTIVE] ?: true,
                freeModeMinutesLeft = p[Keys.FREE_MODE_MINS] ?: 10,
                energyBalance = p[Keys.ENERGY_BALANCE] ?: 1,
                userName = p[Keys.USER_NAME] ?: "Ultron AI",
                userGender = p[Keys.USER_GENDER] ?: "Prefer not to say",
                userPhone = p[Keys.USER_PHONE] ?: "",
                defaultMusicPlayer = p[Keys.DEFAULT_MUSIC] ?: "YT Music",
                favoriteSong = p[Keys.FAVORITE_SONG] ?: "Kesariya",
                customGeminiKeyHint = p[Keys.GEMINI_KEY_HINT] ?: "",
                youtubeHandle = p[Keys.YT_HANDLE] ?: "",
                youtubeApiKey = p[Keys.YT_API_KEY] ?: "",
                assistantName = p[Keys.ASSISTANT_NAME] ?: "Ultron AI",
                personaVibe = p[Keys.PERSONA_VIBE] ?: "Smart Cyberpunk Companion",
                companionMode = p[Keys.COMPANION_MODE] ?: "Friendly",
                autoRemember = p[Keys.AUTO_REMEMBER] ?: true,
                incognitoMode = p[Keys.INCOGNITO] ?: false,
                selectedVoiceProfile = p[Keys.VOICE_PROFILE] ?: "Ultron AI",
                selectedVoiceVariant = p[Keys.VOICE_VARIANT] ?: "Breezy",
                conversationMode = p[Keys.CONVERSATION_MODE] ?: true,
                customTtsKey = p[Keys.CUSTOM_TTS_KEY] ?: "",
                whatsappAlerts = p[Keys.WA_ALERTS] ?: true,
                readAloudSleeping = p[Keys.READ_ALOUD_SLEEP] ?: false,
                instagramAutoScroll = p[Keys.IG_AUTO_SCROLL] ?: false,
                language = p[Keys.LANGUAGE] ?: "Hinglish (Hindi + English)",
                autoStartWakeWord = p[Keys.AUTO_START_WAKE] ?: true,
                proactiveMode = p[Keys.PROACTIVE_MODE] ?: false,
                proactiveTimeout = p[Keys.PROACTIVE_TIMEOUT] ?: "Never",
                announceCalls = p[Keys.ANNOUNCE_CALLS] ?: false,
                keepRingtonePlaying = p[Keys.KEEP_RINGTONE] ?: true,
                drivingMode = p[Keys.DRIVING_MODE] ?: false,
                drivingAutoReply = p[Keys.DRIVING_REPLY] ?: "I'm driving right now. Will call you back shortly.",
                subAgentGeminiDefault = p[Keys.SUB_AGENT_DEFAULT] ?: true,
                preferredSubAgentProvider = p[Keys.SUB_AGENT_PROVIDER] ?: "Gemini Free (Default)",
                subAgentEndpointKey = p[Keys.SUB_AGENT_KEY] ?: "",
                smtpEmail = p[Keys.SMTP_EMAIL] ?: "",
                smtpAppPassword = p[Keys.SMTP_PASS] ?: "",
                smtpSenderName = p[Keys.SMTP_SENDER] ?: "",
                smtpSignature = p[Keys.SMTP_SIG] ?: "Sent via ULTRON AI // AI ASSISTANT",
                smtpHost = p[Keys.SMTP_HOST] ?: "",
                smtpPort = p[Keys.SMTP_PORT] ?: "465",
                socialHandle = p[Keys.SOCIAL_HANDLE] ?: "@yourname",
                socialPlatform = p[Keys.SOCIAL_PLATFORM] ?: "Instagram",
                socialCaptionVoice = p[Keys.SOCIAL_VOICE] ?: "motivational, simple",
                dailyStoryEnabled = p[Keys.DAILY_STORY] ?: true,
                dailyStoryQuote = p[Keys.DAILY_STORY_QUOTE] ?: "",
                connectedServices = p[Keys.CONNECTORS] ?: setOf("Google AI Studio"),
                touchGuardEnabled = p[Keys.TOUCH_GUARD] ?: true,
                voiceGuardianEnabled = p[Keys.VOICE_GUARDIAN] ?: true,
                pcBridgePaired = p[Keys.PC_PAIRED] ?: false,
                pcHostName = p[Keys.PC_HOST] ?: "",
                mapsPlacesEnabled = p[Keys.MAPS_PLACES] ?: false,
                weakNetworkMode = p[Keys.WEAK_NETWORK] ?: false,
                personalityMode = p[Keys.PERSONALITY_MODE] ?: "Companion"
            )
            val next = block(current)
            p[Keys.SETUP_COMPLETED] = next.setupCompleted
            p[Keys.FREE_MODE_ACTIVE] = next.freeModeActive
            p[Keys.FREE_MODE_MINS] = next.freeModeMinutesLeft
            p[Keys.ENERGY_BALANCE] = next.energyBalance
            p[Keys.USER_NAME] = next.userName
            p[Keys.USER_GENDER] = next.userGender
            p[Keys.USER_PHONE] = next.userPhone
            p[Keys.DEFAULT_MUSIC] = next.defaultMusicPlayer
            p[Keys.FAVORITE_SONG] = next.favoriteSong
            p[Keys.GEMINI_KEY_HINT] = next.customGeminiKeyHint
            p[Keys.YT_HANDLE] = next.youtubeHandle
            p[Keys.YT_API_KEY] = next.youtubeApiKey
            p[Keys.ASSISTANT_NAME] = next.assistantName
            p[Keys.PERSONA_VIBE] = next.personaVibe
            p[Keys.COMPANION_MODE] = next.companionMode
            p[Keys.AUTO_REMEMBER] = next.autoRemember
            p[Keys.INCOGNITO] = next.incognitoMode
            p[Keys.VOICE_PROFILE] = next.selectedVoiceProfile
            p[Keys.VOICE_VARIANT] = next.selectedVoiceVariant
            p[Keys.CONVERSATION_MODE] = next.conversationMode
            p[Keys.CUSTOM_TTS_KEY] = next.customTtsKey
            p[Keys.WA_ALERTS] = next.whatsappAlerts
            p[Keys.READ_ALOUD_SLEEP] = next.readAloudSleeping
            p[Keys.IG_AUTO_SCROLL] = next.instagramAutoScroll
            p[Keys.LANGUAGE] = next.language
            p[Keys.AUTO_START_WAKE] = next.autoStartWakeWord
            p[Keys.PROACTIVE_MODE] = next.proactiveMode
            p[Keys.PROACTIVE_TIMEOUT] = next.proactiveTimeout
            p[Keys.ANNOUNCE_CALLS] = next.announceCalls
            p[Keys.KEEP_RINGTONE] = next.keepRingtonePlaying
            p[Keys.DRIVING_MODE] = next.drivingMode
            p[Keys.DRIVING_REPLY] = next.drivingAutoReply
            p[Keys.SUB_AGENT_DEFAULT] = next.subAgentGeminiDefault
            p[Keys.SUB_AGENT_PROVIDER] = next.preferredSubAgentProvider
            p[Keys.SUB_AGENT_KEY] = next.subAgentEndpointKey
            p[Keys.SMTP_EMAIL] = next.smtpEmail
            p[Keys.SMTP_PASS] = next.smtpAppPassword
            p[Keys.SMTP_SENDER] = next.smtpSenderName
            p[Keys.SMTP_SIG] = next.smtpSignature
            p[Keys.SMTP_HOST] = next.smtpHost
            p[Keys.SMTP_PORT] = next.smtpPort
            p[Keys.SOCIAL_HANDLE] = next.socialHandle
            p[Keys.SOCIAL_PLATFORM] = next.socialPlatform
            p[Keys.SOCIAL_VOICE] = next.socialCaptionVoice
            p[Keys.DAILY_STORY] = next.dailyStoryEnabled
            p[Keys.DAILY_STORY_QUOTE] = next.dailyStoryQuote
            p[Keys.CONNECTORS] = next.connectedServices
            p[Keys.TOUCH_GUARD] = next.touchGuardEnabled
            p[Keys.VOICE_GUARDIAN] = next.voiceGuardianEnabled
            p[Keys.PC_PAIRED] = next.pcBridgePaired
            p[Keys.PC_HOST] = next.pcHostName
            p[Keys.MAPS_PLACES] = next.mapsPlacesEnabled
            p[Keys.WEAK_NETWORK] = next.weakNetworkMode
            p[Keys.PERSONALITY_MODE] = next.personalityMode
        }
    }
}
