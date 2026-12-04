package com.tactile.volume

import android.app.Dialog
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.ViewGroup
import kotlin.math.roundToInt

/**
 * Quick Settings Tile entry point.
 * Does not start a foreground service; opens a lightweight mini-panel dialog on click.
 */
class VolumeTileService : TileService() {

    private var volumeController: VolumeController? = null
    private var activeDialog: Dialog? = null

    override fun onCreate() {
        super.onCreate()
        volumeController = VolumeController(applicationContext)
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        if (isLocked) {
            unlockAndRun { showVolumeDialog() }
        } else {
            showVolumeDialog()
        }
    }

    override fun onStopListening() {
        // Do not dismiss here: SystemUI invokes onStopListening when Quick Settings
        // collapses or yields focus to showDialog(dialog).
        super.onStopListening()
    }

    override fun onTileRemoved() {
        dismissActiveDialog()
        super.onTileRemoved()
    }

    override fun onDestroy() {
        dismissActiveDialog()
        volumeController = null
        super.onDestroy()
    }

    private fun showVolumeDialog() {
        val controller = volumeController ?: VolumeController(applicationContext).also {
            volumeController = it
        }
        dismissActiveDialog()

        val dialog = Dialog(this, R.style.Theme_Tactile_TileDialog)
        val panelView = VolumePanelView(this).apply {
            bind(
                volumeController = controller,
                showCloseButton = true,
                onClose = { dialog.dismiss() },
                onAdjusted = { updateTileState() }
            )
        }
        dialog.setContentView(
            panelView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        dialog.setCanceledOnTouchOutside(true)
        dialog.setOnDismissListener {
            if (activeDialog === dialog) {
                activeDialog = null
            }
        }

        activeDialog = dialog
        try {
            showDialog(dialog)
        } catch (_: RuntimeException) {
            // Guard against TileService detaching before showDialog executes
            dismissActiveDialog()
        }
    }

    private fun dismissActiveDialog() {
        val dialog = activeDialog ?: return
        activeDialog = null
        try {
            if (dialog.isShowing) {
                dialog.dismiss()
            }
        } catch (_: IllegalArgumentException) {
        }
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val controller = volumeController ?: return
        val info = controller.getMediaVolumeInfo()
        val span = (info.max - info.min).coerceAtLeast(1)
        val percent = (((info.current - info.min).toFloat() / span) * 100f)
            .roundToInt()
            .coerceIn(0, 100)

        tile.state = Tile.STATE_ACTIVE
        tile.label = getString(R.string.tile_label)
        tile.subtitle = "$percent%"
        tile.updateTile()
    }
}
