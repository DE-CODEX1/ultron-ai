package com.example.ui

import android.content.Context
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

fun isOverlayGranted(context: Context): Boolean {
    return Settings.canDrawOverlays(context)
}

fun isNotificationAccessGranted(context: Context): Boolean {
    val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
    return enabledPackages.contains(context.packageName)
}
