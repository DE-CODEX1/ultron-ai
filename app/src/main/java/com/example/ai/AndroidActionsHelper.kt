package com.example.ai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings

/**
 * Safe, Play-compliant Android Intent launcher for real device capabilities.
 * Returns a short status string for user feedback.
 */
object AndroidActionsHelper {

    fun openDialer(context: Context): String = launch(
        context,
        Intent(Intent.ACTION_DIAL),
        "Opened Phone Dialer"
    )

    fun openSmsComposer(context: Context, body: String = ""): String = launch(
        context,
        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).apply {
            if (body.isNotBlank()) putExtra("sms_body", body)
        },
        "Opened Messages"
    )

    fun openWhatsApp(context: Context): String {
        val pkgIntent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
        return if (pkgIntent != null) {
            launch(context, pkgIntent, "Opened WhatsApp")
        } else {
            launch(
                context,
                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/")),
                "Opening WhatsApp Web"
            )
        }
    }

    fun openMusicApp(context: Context): String = launch(
        context,
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC),
        "Opened Music Player",
        fallback = Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com"))
    )

    fun openSetAlarm(context: Context, hour: Int = 7, minute: Int = 0, label: String = "Ultron AI Alarm"): String = launch(
        context,
        Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        },
        "Opened Alarm Creator"
    )

    fun openMaps(context: Context, query: String = ""): String {
        val uri = if (query.isBlank()) Uri.parse("geo:0,0?q=") else Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        return launch(
            context,
            Intent(Intent.ACTION_VIEW, uri),
            "Opened Maps",
            fallback = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com"))
        )
    }

    fun openSystemSettings(context: Context): String = launch(
        context,
        Intent(Settings.ACTION_SETTINGS),
        "Opened Device Settings"
    )

    fun openWifiOrNetworkSettings(context: Context): String = launch(
        context,
        Intent(Settings.ACTION_WIRELESS_SETTINGS),
        "Opened Network Controls"
    )

    fun openCastScreenShare(context: Context): String = launch(
        context,
        Intent(Settings.ACTION_CAST_SETTINGS),
        "Opened Screen Share / Cast",
        fallback = Intent(Settings.ACTION_DISPLAY_SETTINGS)
    )

    fun openNotificationSettings(context: Context): String = launch(
        context,
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
        "Opened Notification Access",
        fallback = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    )

    fun shareText(context: Context, text: String): String = launch(
        context,
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            },
            "Share via Ultron AI"
        ),
        "Opened Share Sheet"
    )

    private fun launch(
        context: Context,
        intent: Intent,
        successMsg: String,
        fallback: Intent? = null
    ): String {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            successMsg
        }.getOrElse {
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching {
                    context.startActivity(fallback)
                    successMsg
                }.getOrElse { "Action unavailable on this device." }
            } else {
                "Action unavailable on this device."
            }
        }
    }
}
