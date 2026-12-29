package com.example.overlay

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.widget.UltronAppWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared assistant orb state synchronized across Compose UI, FloatingOrbService,
 * and UltronAppWidgetProvider via StateFlow and app-scoped broadcasts.
 */
enum class UltronOrbState(val label: String, val shortHint: String, val colorHex: Long) {
    IDLE("IDLE", "Tap orb to talk", 0xFF00E5FF),
    LISTENING("LISTENING", "Listening to voice...", 0xFF00FF87),
    THINKING("THINKING", "Reasoning...", 0xFF7F00FF),
    SPEAKING("SPEAKING", "Speaking reply", 0xFF00E5FF),
    COMPLETED("COMPLETED", "Task complete", 0xFF00FFB2),
    ERROR("ERROR", "Attention needed", 0xFFFF0055);

    companion object {
        fun fromName(name: String?): UltronOrbState =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: IDLE
    }
}

typealias UltronState = UltronOrbState

object UltronStateNotifier {
    const val ACTION_STATE_CHANGED = "com.example.ultron.ACTION_STATE_CHANGED"
    const val EXTRA_STATE = "extra_orb_state"
    const val EXTRA_OPEN_VOICE = "extra_open_voice"
    const val EXTRA_OPEN_CHAT = "extra_open_chat"
    private const val PREFS_NAME = "ultron_orb_state_prefs"
    private const val KEY_STATE = "last_orb_state"

    private val _state = MutableStateFlow(UltronOrbState.IDLE)
    val state: StateFlow<UltronOrbState> = _state.asStateFlow()

    private val _overlayRunning = MutableStateFlow(false)
    val overlayRunning: StateFlow<Boolean> = _overlayRunning.asStateFlow()

    fun setOverlayRunning(running: Boolean) {
        _overlayRunning.value = running
    }

    fun readPersistedState(context: Context): UltronOrbState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return UltronOrbState.fromName(prefs.getString(KEY_STATE, UltronOrbState.IDLE.name))
    }

    fun notifyState(context: Context, newState: UltronOrbState) {
        _state.value = newState
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STATE, newState.name)
            .apply()

        // App-scoped broadcast to FloatingOrbService and any internal receivers
        val broadcast = Intent(ACTION_STATE_CHANGED).apply {
            setPackage(context.packageName)
            putExtra(EXTRA_STATE, newState.name)
        }
        context.sendBroadcast(broadcast)

        // Refresh all pinned home screen widgets
        refreshWidgets(context)
    }

    fun refreshWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, UltronAppWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            val updateIntent = Intent(context, UltronAppWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(updateIntent)
        }
    }
}
