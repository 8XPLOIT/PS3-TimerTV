package com.ps3timer.nemo.util

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.ps3timer.nemo.service.TvPowerAccessibilityService

object TvShutdownManager {

    fun triggerTvShutdown(context: Context): Boolean {
        val accessibilityService = TvPowerAccessibilityService.instance
        if (accessibilityService != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val locked = accessibilityService.performGlobalAction(
                AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN
            )
            if (locked) return true
        }

        val shellCommands = listOf(
            arrayOf("su", "-c", "reboot -p"),
            arrayOf("su", "-c", "svc power shutdown"),
            arrayOf("sh", "-c", "svc power shutdown"),
            arrayOf("sh", "-c", "input keyevent 26")
        )

        for (cmd in shellCommands) {
            try {
                val process = Runtime.getRuntime().exec(cmd)
                val exitCode = process.waitFor()
                if (exitCode == 0) return true
            } catch (_: Exception) {
            }
        }

        try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val goToSleep = PowerManager::class.java.getMethod(
                "goToSleep",
                Long::class.javaPrimitiveType
            )
            goToSleep.invoke(pm, android.os.SystemClock.uptimeMillis())
            return true
        } catch (_: Exception) {
            return false
        }
    }
}
