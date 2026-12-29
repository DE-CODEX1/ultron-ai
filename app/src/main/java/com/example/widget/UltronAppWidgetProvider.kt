package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.overlay.FloatingOrbService
import com.example.overlay.OverlayPermissionHelper
import com.example.overlay.UltronOrbState
import com.example.overlay.UltronStateNotifier

/**
 * Native Android home screen AppWidget rendering the transparent glowing ULTRON orb,
 * live status label, tap-to-open container, and quick voice action button.
 */
class UltronAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val state = UltronStateNotifier.readPersistedState(context)
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId, state)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            UltronStateNotifier.ACTION_STATE_CHANGED,
            ACTION_UPDATE_ORB_STATE -> {
                val manager = AppWidgetManager.getInstance(context)
                val rawState = intent.getStringExtra(UltronStateNotifier.EXTRA_STATE)
                    ?: intent.getStringExtra(EXTRA_ORB_STATE)
                val state = UltronOrbState.fromName(rawState)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, UltronAppWidgetProvider::class.java)
                )
                ids.forEach { updateWidget(context, manager, it, state) }
            }

            ACTION_TRIGGER_VOICE -> {
                val launch = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(UltronStateNotifier.EXTRA_OPEN_VOICE, true)
                    putExtra("trigger_voice", true)
                }
                runCatching { context.startActivity(launch) }
            }

            ACTION_TOGGLE_ORB -> {
                if (!OverlayPermissionHelper.canDrawOverlays(context)) {
                    OverlayPermissionHelper.openOverlaySettings(context)
                } else if (UltronStateNotifier.overlayRunning.value) {
                    FloatingOrbService.stop(context)
                } else {
                    FloatingOrbService.start(context)
                }
                UltronStateNotifier.refreshWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_VOICE = "ai.ultron.assistant.ACTION_TRIGGER_VOICE"
        const val ACTION_TOGGLE_ORB = "ai.ultron.assistant.ACTION_TOGGLE_ORB"
        const val ACTION_UPDATE_ORB_STATE = "ai.ultron.assistant.ACTION_UPDATE_ORB_STATE"
        const val EXTRA_ORB_STATE = "state"

        fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            state: UltronOrbState
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_ultron_orb)
            val statusLabel = when (state) {
                UltronOrbState.IDLE -> if (UltronStateNotifier.overlayRunning.value) "Orb Active" else "Ready"
                UltronOrbState.LISTENING -> "Listening..."
                UltronOrbState.THINKING -> "Thinking..."
                UltronOrbState.SPEAKING -> "Speaking..."
                UltronOrbState.COMPLETED -> "Done"
                UltronOrbState.ERROR -> "Attention"
            }
            views.setTextViewText(R.id.widget_status_text, statusLabel)
            views.setTextColor(R.id.widget_status_text, state.colorHex.toInt())

            val openChatIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(UltronStateNotifier.EXTRA_OPEN_CHAT, true)
            }
            val openChatPending = PendingIntent.getActivity(
                context,
                widgetId * 10 + 1,
                openChatIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, openChatPending)

            val voiceBroadcast = Intent(context, UltronAppWidgetProvider::class.java).apply {
                action = ACTION_TRIGGER_VOICE
            }
            val voicePending = PendingIntent.getBroadcast(
                context,
                widgetId * 10 + 2,
                voiceBroadcast,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_mic_button, voicePending)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
