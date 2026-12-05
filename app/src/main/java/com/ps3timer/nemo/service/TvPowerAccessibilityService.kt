package com.ps3timer.nemo.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class TvPowerAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Event stream unused; service is bound solely for global standby/lock action
    }

    override fun onInterrupt() {
        // No continuous feedback stream to interrupt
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
