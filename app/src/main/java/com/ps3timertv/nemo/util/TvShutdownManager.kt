package com.ps3timertv.nemo.util

import android.accessibilityservice.AccessibilityService
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.ps3timertv.nemo.receiver.TvDeviceAdminReceiver
import com.ps3timertv.nemo.service.TvPowerAccessibilityService

object TvShutdownManager {

    fun isDeviceAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return false
        val adminComponent = ComponentName(context, TvDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(adminComponent)
    }

    fun isAnyShutdownMethodReady(context: Context): Boolean {
        return isDeviceAdminActive(context) || TvPowerAccessibilityService.instance != null
    }

    fun triggerTvShutdown(context: Context): Boolean {
        var success = false

        try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            val adminComponent = ComponentName(context, TvDeviceAdminReceiver::class.java)
            if (dpm != null && dpm.isAdminActive(adminComponent)) {
                dpm.lockNow()
                success = true
            }
        } catch (_: Exception) {
        }

        if (!success) {
            val accessibilityService = TvPowerAccessibilityService.instance
            if (accessibilityService != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    if (accessibilityService.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)) {
                        success = true
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (!success) {
            val shellCommands = listOf(
                arrayOf("su", "-c", "reboot -p"),
                arrayOf("su", "-c", "svc power shutdown"),
                arrayOf("sh", "-c", "input keyevent 223"),
                arrayOf("sh", "-c", "input keyevent 26"),
                arrayOf("sh", "-c", "svc power shutdown")
            )
            for (cmd in shellCommands) {
                try {
                    val process = Runtime.getRuntime().exec(cmd)
                    val exitCode = process.waitFor()
                    if (exitCode == 0) {
                        success = true
                        break
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (!success) {
            try {
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val goToSleep = PowerManager::class.java.getMethod(
                    "goToSleep",
                    Long::class.javaPrimitiveType
                )
                goToSleep.invoke(pm, android.os.SystemClock.uptimeMillis())
                success = true
            } catch (_: Exception) {
            }
        }

        if (!success) {
            try {
                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(homeIntent)
            } catch (_: Exception) {
            }
        }

        return success
    }
}
