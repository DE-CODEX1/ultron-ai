package com.example.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class UltronAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Optional Touch Guard / screen event handling
    }

    override fun onInterrupt() {
        // Called when system interrupts the service
    }
}
