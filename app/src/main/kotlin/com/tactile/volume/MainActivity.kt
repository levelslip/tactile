package com.tactile.volume

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Switch
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var prefs: AppPrefs
    private lateinit var floatingSwitch: Switch
    private lateinit var notificationSwitch: Switch
    private var isUpdatingSwitches = false
    private var pendingOverlayEnable = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = AppPrefs(applicationContext)
        val volumeController = VolumeController(applicationContext)
        val volumePanelView = findViewById<VolumePanelView>(R.id.volume_panel_view)
        volumePanelView.bind(volumeController, showCloseButton = false)

        floatingSwitch = findViewById(R.id.switch_floating_button)
        notificationSwitch = findViewById(R.id.switch_persistent_notification)

        floatingSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingSwitches) return@setOnCheckedChangeListener
            if (isChecked && !Settings.canDrawOverlays(this)) {
                pendingOverlayEnable = true
                setSwitchCheckedSilently(floatingSwitch, false)
                openOverlayPermissionSettings()
                return@setOnCheckedChangeListener
            }
            pendingOverlayEnable = false
            prefs.overlayEnabled = isChecked
            OverlayService.sync(applicationContext)
        }

        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingSwitches) return@setOnCheckedChangeListener
            prefs.notificationEnabled = isChecked
            OverlayService.sync(applicationContext)
        }
    }

    override fun onResume() {
        super.onResume()
        val hasOverlayPermission = Settings.canDrawOverlays(this)
        if (pendingOverlayEnable) {
            pendingOverlayEnable = false
            if (hasOverlayPermission) {
                prefs.overlayEnabled = true
            }
        }
        isUpdatingSwitches = true
        floatingSwitch.isChecked = prefs.overlayEnabled && hasOverlayPermission
        notificationSwitch.isChecked = prefs.notificationEnabled
        isUpdatingSwitches = false
        OverlayService.sync(applicationContext)
    }

    private fun setSwitchCheckedSilently(target: Switch, checked: Boolean) {
        isUpdatingSwitches = true
        target.isChecked = checked
        isUpdatingSwitches = false
    }

    private fun openOverlayPermissionSettings() {
        Toast.makeText(this, R.string.overlay_permission_hint, Toast.LENGTH_LONG).show()
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.overlay_settings_unavailable, Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, R.string.overlay_settings_unavailable, Toast.LENGTH_SHORT).show()
        }
    }
}
