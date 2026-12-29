package com.example.overlay

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.widget.UltronAppWidgetProvider

/**
 * Unified controller facade coordinating overlay permissions, FloatingOrbService,
 * live UltronStateNotifier broadcasts, and UltronAppWidgetProvider updates.
 */
object UltronOverlayController {

    private const val TAG = "UltronOverlayController"
    const val ACTION_UPDATE_ORB_STATE = "ai.ultron.assistant.ACTION_UPDATE_ORB_STATE"
    const val EXTRA_ORB_STATE = "state"

    /**
     * Checks if System Alert Window (Draw over other apps) permission is granted.
     */
    fun isOverlayPermissionGranted(context: Context): Boolean = try {
        OverlayPermissionHelper.canDrawOverlays(context)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to check overlay permission", e)
        false
    }

    /**
     * Opens native Android Overlay Permission Settings Screen.
     */
    fun requestOverlayPermission(context: Context): Boolean = try {
        OverlayPermissionHelper.openOverlaySettings(context)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to open overlay settings: ${e.message}", e)
        false
    }

    /**
     * Starts or stops the Android Foreground Overlay Floating Orb Service.
     */
    fun setFloatingOrbEnabled(context: Context, enabled: Boolean): Boolean = try {
        if (enabled) {
            if (!isOverlayPermissionGranted(context)) {
                false
            } else {
                FloatingOrbService.start(context)
            }
        } else {
            FloatingOrbService.stop(context)
            true
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to toggle floating orb service", e)
        false
    }

    /**
     * Syncs current state safely to Compose UI, the running overlay service (without
     * unexpectedly launching a stopped foreground service), and all home screen widgets.
     */
    fun updateOrbState(context: Context, stateName: String) {
        try {
            val state = UltronOrbState.fromName(stateName)
            UltronStateNotifier.notifyState(context, state)

            val widgetIntent = Intent(context, UltronAppWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_ORB_STATE
                putExtra(EXTRA_ORB_STATE, state.name)
            }
            context.sendBroadcast(widgetIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync state: ${e.message}", e)
        }
    }
}
