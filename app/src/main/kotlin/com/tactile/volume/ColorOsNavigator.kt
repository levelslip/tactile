package com.tactile.volume

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast

/**
 * Safely navigates to system permission screens and ColorOS 11.1 (OPPO) power/autostart
 * pages, always falling back to standard App Info when vendor intents are unavailable.
 */
object ColorOsNavigator {

    private val AUTO_LAUNCH_COMPONENTS = listOf(
        ComponentName(
            "com.coloros.safecenter",
            "com.coloros.safecenter.permission.startup.StartupAppListActivity"
        ),
        ComponentName(
            "com.coloros.safecenter",
            "com.coloros.safecenter.startupapp.StartupAppListActivity"
        ),
        ComponentName(
            "com.oplus.safecenter",
            "com.oplus.safecenter.permission.startup.StartupAppListActivity"
        ),
        ComponentName(
            "com.oppo.safe",
            "com.oppo.safe.permission.startup.StartupAppListActivity"
        ),
        ComponentName(
            "com.coloros.oppoguardelf",
            "com.coloros.powermanager.fuelgaue.PowerConsumptionActivity"
        )
    )

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val powerManager = context.getSystemService(PowerManager::class.java) ?: return false
        return try {
            powerManager.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: RuntimeException) {
            false
        }
    }

    fun openOverlaySettings(context: Context) {
        Toast.makeText(context, R.string.overlay_permission_hint, Toast.LENGTH_LONG).show()
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
        if (!tryStartActivity(context, intent)) {
            openAppInfo(context)
        }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        if (!tryStartActivity(context, intent)) {
            openAppInfo(context)
        }
    }

    fun openAutoLaunchSettings(context: Context) {
        for (component in AUTO_LAUNCH_COMPONENTS) {
            val intent = Intent().setComponent(component)
            if (tryStartActivity(context, intent)) {
                return
            }
        }
        Toast.makeText(context, R.string.coloros_fallback_app_info, Toast.LENGTH_LONG).show()
        openAppInfo(context)
    }

    fun openAppInfo(context: Context) {
        val appInfoIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
        if (!tryStartActivity(context, appInfoIntent)) {
            val genericSettings = Intent(Settings.ACTION_SETTINGS)
            if (!tryStartActivity(context, genericSettings)) {
                Toast.makeText(context, R.string.settings_unavailable, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean {
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: RuntimeException) {
            false
        }
    }
}
