package com.tactile.volume

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast

/**
 * Mini-panel ringkas berisi tombol Volume Naik dan Volume Turun untuk memicu
 * kontrol volume Media sekaligus memunculkan slider bawaan Android.
 */
class VolumePanelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private var controller: VolumeController? = null
    private var onRequestClose: (() -> Unit)? = null
    private var onVolumeAdjusted: (() -> Unit)? = null

    private val headerRow: View
    private val closeButton: ImageButton
    private val volumeUpButton: View
    private val volumeDownButton: View

    init {
        orientation = VERTICAL
        LayoutInflater.from(context).inflate(R.layout.view_volume_panel, this, true)

        headerRow = findViewById(R.id.layout_panel_header)
        closeButton = findViewById(R.id.btn_panel_close)
        volumeUpButton = findViewById(R.id.btn_volume_up)
        volumeDownButton = findViewById(R.id.btn_volume_down)

        closeButton.setOnClickListener {
            onRequestClose?.invoke()
        }

        volumeUpButton.setOnClickListener {
            val ctrl = controller ?: return@setOnClickListener
            handleResult(ctrl.volumeUp(showSystemUi = true))
        }

        volumeDownButton.setOnClickListener {
            val ctrl = controller ?: return@setOnClickListener
            handleResult(ctrl.volumeDown(showSystemUi = true))
        }
    }

    fun bind(
        volumeController: VolumeController,
        showCloseButton: Boolean = false,
        onClose: (() -> Unit)? = null,
        onAdjusted: (() -> Unit)? = null
    ) {
        controller = volumeController
        onRequestClose = onClose
        onVolumeAdjusted = onAdjusted
        val showHeader = showCloseButton && onClose != null
        headerRow.visibility = if (showHeader) VISIBLE else GONE
        closeButton.visibility = if (showHeader) VISIBLE else GONE
    }

    private fun handleResult(result: VolumeTriggerResult) {
        when (result) {
            is VolumeTriggerResult.Success -> onVolumeAdjusted?.invoke()
            is VolumeTriggerResult.SecurityBlocked ->
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
            is VolumeTriggerResult.Error ->
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
        }
    }
}
