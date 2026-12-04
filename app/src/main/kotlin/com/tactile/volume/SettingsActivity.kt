package com.tactile.volume

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * Single-screen settings activity for entry-point toggles, floating button customization,
 * permission status checks, auto-start configuration, and ColorOS 11.1 guidance.
 */
class SettingsActivity : Activity() {
    private lateinit var prefs: AppPrefs
    private lateinit var floatingSwitch: Switch
    private lateinit var notificationSwitch: Switch
    private lateinit var autoStartSwitch: Switch
    private lateinit var sizeSeekBar: SeekBar
    private lateinit var alphaSeekBar: SeekBar
    private lateinit var sizeValueText: TextView
    private lateinit var alphaValueText: TextView
    private lateinit var overlayStatusBadge: TextView
    private lateinit var batteryStatusBadge: TextView

    private var isProgrammaticUiUpdate = false
    private var pendingOverlayEnable = false
    private val deferredServiceSync = Runnable {
        if (!isFinishing && !isDestroyed) {
            OverlayService.sync(applicationContext)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = AppPrefs(applicationContext)
        val volumeController = VolumeController(applicationContext)
        val volumePanelView = findViewById<VolumePanelView>(R.id.volume_panel_view)
        volumePanelView.bind(volumeController, showCloseButton = false, showLabels = true)

        floatingSwitch = findViewById(R.id.switch_floating_button)
        notificationSwitch = findViewById(R.id.switch_persistent_notification)
        autoStartSwitch = findViewById(R.id.switch_auto_start)
        sizeSeekBar = findViewById(R.id.seek_button_size)
        alphaSeekBar = findViewById(R.id.seek_button_alpha)
        sizeValueText = findViewById(R.id.tv_button_size_value)
        alphaValueText = findViewById(R.id.tv_button_alpha_value)
        overlayStatusBadge = findViewById(R.id.tv_overlay_status)
        batteryStatusBadge = findViewById(R.id.tv_battery_status)

        sizeSeekBar.max = AppPrefs.SIZE_SEEK_MAX
        alphaSeekBar.max = AppPrefs.ALPHA_SEEK_MAX

        bindEntryPointListeners()
        bindAppearanceListeners()
        bindNavigationButtons()
    }

    override fun onResume() {
        super.onResume()
        val hasOverlayPermission = ColorOsNavigator.canDrawOverlays(this)
        if (pendingOverlayEnable) {
            pendingOverlayEnable = false
            if (hasOverlayPermission) {
                prefs.overlayEnabled = true
            }
        }
        refreshUi(hasOverlayPermission)
        // Defer service sync until after the first frame so startup rendering is unblocked.
        window.decorView.removeCallbacks(deferredServiceSync)
        window.decorView.post(deferredServiceSync)
    }

    override fun onDestroy() {
        window.decorView.removeCallbacks(deferredServiceSync)
        super.onDestroy()
    }

    private fun bindEntryPointListeners() {
        floatingSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isProgrammaticUiUpdate) return@setOnCheckedChangeListener
            if (isChecked && !ColorOsNavigator.canDrawOverlays(this)) {
                pendingOverlayEnable = true
                setSwitchSilently(floatingSwitch, false)
                ColorOsNavigator.openOverlaySettings(this)
                return@setOnCheckedChangeListener
            }
            pendingOverlayEnable = false
            prefs.overlayEnabled = isChecked
            OverlayService.sync(applicationContext)
        }

        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isProgrammaticUiUpdate) return@setOnCheckedChangeListener
            prefs.notificationEnabled = isChecked
            OverlayService.sync(applicationContext)
        }

        autoStartSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isProgrammaticUiUpdate) return@setOnCheckedChangeListener
            prefs.autoStartEnabled = isChecked
        }
    }

    private fun bindAppearanceListeners() {
        sizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || isProgrammaticUiUpdate) return
                val sizeDp = AppPrefs.sizeProgressToDp(progress)
                prefs.buttonSizeDp = sizeDp
                sizeValueText.text = getString(R.string.format_dp, sizeDp)
                if (prefs.overlayEnabled && ColorOsNavigator.canDrawOverlays(this@SettingsActivity)) {
                    OverlayService.sync(applicationContext)
                }
            }

            override fun onStartTrackingTouch(bar: SeekBar) = Unit
            override fun onStopTrackingTouch(bar: SeekBar) = Unit
        })

        alphaSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || isProgrammaticUiUpdate) return
                val alpha = AppPrefs.alphaProgressToFloat(progress)
                prefs.buttonIdleAlpha = alpha
                alphaValueText.text = getString(R.string.format_percent, (alpha * 100f).roundToInt())
                if (prefs.overlayEnabled && ColorOsNavigator.canDrawOverlays(this@SettingsActivity)) {
                    OverlayService.sync(applicationContext)
                }
            }

            override fun onStartTrackingTouch(bar: SeekBar) = Unit
            override fun onStopTrackingTouch(bar: SeekBar) = Unit
        })
    }

    private fun bindNavigationButtons() {
        findViewById<Button>(R.id.btn_open_overlay_settings).setOnClickListener {
            ColorOsNavigator.openOverlaySettings(this)
        }
        findViewById<Button>(R.id.btn_open_battery_settings).setOnClickListener {
            ColorOsNavigator.openBatteryOptimizationSettings(this)
        }
    }

    private fun refreshUi(hasOverlayPermission: Boolean) {
        val batteryUnrestricted = ColorOsNavigator.isIgnoringBatteryOptimizations(this)
        val sizeDp = prefs.buttonSizeDp
        val alpha = prefs.buttonIdleAlpha

        isProgrammaticUiUpdate = true
        try {
            floatingSwitch.isChecked = prefs.overlayEnabled && hasOverlayPermission
            notificationSwitch.isChecked = prefs.notificationEnabled
            autoStartSwitch.isChecked = prefs.autoStartEnabled
            sizeSeekBar.progress = AppPrefs.dpToSizeProgress(sizeDp)
            alphaSeekBar.progress = AppPrefs.floatToAlphaProgress(alpha)
        } finally {
            isProgrammaticUiUpdate = false
        }

        sizeValueText.text = getString(R.string.format_dp, sizeDp)
        alphaValueText.text = getString(R.string.format_percent, (alpha * 100f).roundToInt())

        applyStatusBadge(
            badge = overlayStatusBadge,
            isOk = hasOverlayPermission,
            okTextRes = R.string.status_granted,
            warnTextRes = R.string.status_required
        )
        applyStatusBadge(
            badge = batteryStatusBadge,
            isOk = batteryUnrestricted,
            okTextRes = R.string.status_unrestricted,
            warnTextRes = R.string.status_optimized
        )
    }

    private fun applyStatusBadge(
        badge: TextView,
        isOk: Boolean,
        okTextRes: Int,
        warnTextRes: Int
    ) {
        badge.setText(if (isOk) okTextRes else warnTextRes)
        badge.setBackgroundResource(if (isOk) R.drawable.bg_pill_ok else R.drawable.bg_pill_warn)
        badge.setTextColor(
            getColor(if (isOk) R.color.tactile_ok_text else R.color.tactile_warn_text)
        )
    }

    private fun setSwitchSilently(target: Switch, checked: Boolean) {
        isProgrammaticUiUpdate = true
        target.isChecked = checked
        isProgrammaticUiUpdate = false
    }
}
