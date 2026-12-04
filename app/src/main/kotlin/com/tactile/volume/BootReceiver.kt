package com.tactile.volume

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * Restores the foreground service after device reboot only when auto-start
 * and at least one persistent entry point (notification or permitted overlay) are enabled.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val appCtx = context.applicationContext
        val prefs = AppPrefs(appCtx)
        val shouldStart = OverlayService.shouldAutoStartOnBoot(
            autoStartEnabled = prefs.autoStartEnabled,
            notificationEnabled = prefs.notificationEnabled,
            overlayEnabled = prefs.overlayEnabled,
            hasOverlayPermission = Settings.canDrawOverlays(appCtx)
        )
        if (shouldStart) {
            OverlayService.sync(appCtx)
        }
    }
}
