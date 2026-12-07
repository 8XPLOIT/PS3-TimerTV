package com.ps3timertv.nemo.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class TvPowerAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: TvPowerAccessibilityService? = null
            private set
    }
}
