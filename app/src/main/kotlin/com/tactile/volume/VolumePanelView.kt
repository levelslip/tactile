package com.tactile.volume

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

/**
 * Compact mini-panel with Volume Up and Volume Down buttons that trigger Media volume
 * changes and surface Android's built-in system slider.
 */
class VolumePanelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private var controller: VolumeController? = null
    private var onRequestClose: (() -> Unit)? = null
    private var onVolumeAdjusted: (() -> Unit)? = null

    private val panelRoot: LinearLayout
    private val headerRow: View
    private val closeButton: ImageButton
    private val volumeUpButton: View
    private val volumeDownButton: View
    private val volumeUpLabel: TextView
    private val volumeDownLabel: TextView

    init {
        orientation = VERTICAL
        LayoutInflater.from(context).inflate(R.layout.view_volume_panel, this, true)

        panelRoot = findViewById(R.id.layout_panel_root)
        headerRow = findViewById(R.id.layout_panel_header)
        closeButton = findViewById(R.id.btn_panel_close)
        volumeUpButton = findViewById(R.id.btn_volume_up)
        volumeDownButton = findViewById(R.id.btn_volume_down)
        volumeUpLabel = findViewById(R.id.tv_volume_up)
        volumeDownLabel = findViewById(R.id.tv_volume_down)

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
        showLabels: Boolean = true,
        onClose: (() -> Unit)? = null,
        onAdjusted: (() -> Unit)? = null
    ) {
        controller = volumeController
        onRequestClose = onClose
        onVolumeAdjusted = onAdjusted
        val showHeader = showCloseButton && onClose != null
        headerRow.visibility = if (showHeader) VISIBLE else GONE
        closeButton.visibility = if (showHeader) VISIBLE else GONE

        val labelVisibility = if (showLabels) VISIBLE else GONE
        volumeUpLabel.visibility = labelVisibility
        volumeDownLabel.visibility = labelVisibility

        if (showLabels) {
            panelRoot.minimumWidth = dpToPx(STANDARD_MIN_WIDTH_DP)
            val pad = dpToPx(STANDARD_PADDING_DP)
            panelRoot.setPadding(pad, pad, pad, pad)
            updateButtonDimensions(volumeUpButton, LayoutParams.MATCH_PARENT, STANDARD_BTN_HEIGHT_DP, 0)
            updateButtonDimensions(volumeDownButton, LayoutParams.MATCH_PARENT, STANDARD_BTN_HEIGHT_DP, STANDARD_GAP_DP)
        } else {
            panelRoot.minimumWidth = 0
            val pad = dpToPx(COMPACT_PADDING_DP)
            panelRoot.setPadding(pad, pad, pad, pad)
            val compactSize = dpToPx(COMPACT_BTN_SIZE_DP)
            updateButtonDimensions(volumeUpButton, compactSize, COMPACT_BTN_SIZE_DP, 0)
            updateButtonDimensions(volumeDownButton, compactSize, COMPACT_BTN_SIZE_DP, COMPACT_GAP_DP)
        }
    }

    private fun updateButtonDimensions(
        button: View,
        widthPx: Int,
        heightDp: Int,
        topMarginDp: Int
    ) {
        val lp = (button.layoutParams as LayoutParams).apply {
            width = widthPx
            height = dpToPx(heightDp)
            topMargin = dpToPx(topMarginDp)
        }
        button.layoutParams = lp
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

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).roundToInt().coerceAtLeast(0)

    companion object {
        private const val STANDARD_MIN_WIDTH_DP = 148
        private const val STANDARD_PADDING_DP = 12
        private const val STANDARD_BTN_HEIGHT_DP = 56
        private const val STANDARD_GAP_DP = 10
        private const val COMPACT_PADDING_DP = 8
        private const val COMPACT_BTN_SIZE_DP = 52
        private const val COMPACT_GAP_DP = 8
    }
}
