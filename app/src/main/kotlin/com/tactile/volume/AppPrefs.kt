package com.tactile.volume

import android.content.Context
import android.content.SharedPreferences
import kotlin.math.roundToInt

/**
 * Lightweight SharedPreferences-backed settings storage.
 */
class AppPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var notificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATION_ENABLED, value).apply()

    var overlayEnabled: Boolean
        get() = prefs.getBoolean(KEY_OVERLAY_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_OVERLAY_ENABLED, value).apply()

    var autoStartEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_START_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_START_ENABLED, value).apply()

    var overlayEdgeSide: EdgeSide
        get() {
            val raw = prefs.getString(KEY_OVERLAY_EDGE_SIDE, EdgeSide.RIGHT.name)
            return if (raw == EdgeSide.LEFT.name) EdgeSide.LEFT else EdgeSide.RIGHT
        }
        set(value) = prefs.edit().putString(KEY_OVERLAY_EDGE_SIDE, value.name).apply()

    var overlayYRatio: Float
        get() = prefs.getFloat(KEY_OVERLAY_Y_RATIO, DEFAULT_OVERLAY_Y_RATIO).coerceIn(0f, 1f)
        set(value) = prefs.edit().putFloat(KEY_OVERLAY_Y_RATIO, value.coerceIn(0f, 1f)).apply()

    var buttonSizeDp: Int
        get() = prefs.getInt(KEY_BUTTON_SIZE_DP, DEFAULT_BUTTON_SIZE_DP)
            .coerceIn(MIN_BUTTON_SIZE_DP, MAX_BUTTON_SIZE_DP)
        set(value) = prefs.edit()
            .putInt(KEY_BUTTON_SIZE_DP, value.coerceIn(MIN_BUTTON_SIZE_DP, MAX_BUTTON_SIZE_DP))
            .apply()

    var buttonIdleAlpha: Float
        get() = prefs.getFloat(KEY_BUTTON_IDLE_ALPHA, DEFAULT_BUTTON_IDLE_ALPHA)
            .coerceIn(MIN_BUTTON_IDLE_ALPHA, MAX_BUTTON_IDLE_ALPHA)
        set(value) = prefs.edit()
            .putFloat(
                KEY_BUTTON_IDLE_ALPHA,
                value.coerceIn(MIN_BUTTON_IDLE_ALPHA, MAX_BUTTON_IDLE_ALPHA)
            )
            .apply()

    companion object {
        private const val PREFS_NAME = "tactile_volume_prefs"
        private const val KEY_NOTIFICATION_ENABLED = "notification_enabled"
        private const val KEY_OVERLAY_ENABLED = "overlay_enabled"
        private const val KEY_AUTO_START_ENABLED = "auto_start_enabled"
        private const val KEY_OVERLAY_EDGE_SIDE = "overlay_edge_side"
        private const val KEY_OVERLAY_Y_RATIO = "overlay_y_ratio"
        private const val KEY_BUTTON_SIZE_DP = "button_size_dp"
        private const val KEY_BUTTON_IDLE_ALPHA = "button_idle_alpha"

        const val DEFAULT_OVERLAY_Y_RATIO = 0.45f
        const val MIN_BUTTON_SIZE_DP = 40
        const val MAX_BUTTON_SIZE_DP = 72
        const val DEFAULT_BUTTON_SIZE_DP = 52
        const val SIZE_SEEK_MAX = MAX_BUTTON_SIZE_DP - MIN_BUTTON_SIZE_DP

        const val MIN_BUTTON_IDLE_ALPHA = 0.20f
        const val MAX_BUTTON_IDLE_ALPHA = 1.00f
        const val DEFAULT_BUTTON_IDLE_ALPHA = 0.45f
        const val MIN_IDLE_ALPHA_PERCENT = 20
        const val MAX_IDLE_ALPHA_PERCENT = 100
        const val ALPHA_SEEK_MAX = MAX_IDLE_ALPHA_PERCENT - MIN_IDLE_ALPHA_PERCENT

        fun sizeProgressToDp(progress: Int): Int =
            (MIN_BUTTON_SIZE_DP + progress).coerceIn(MIN_BUTTON_SIZE_DP, MAX_BUTTON_SIZE_DP)

        fun dpToSizeProgress(sizeDp: Int): Int =
            (sizeDp.coerceIn(MIN_BUTTON_SIZE_DP, MAX_BUTTON_SIZE_DP) - MIN_BUTTON_SIZE_DP)

        fun alphaProgressToFloat(progress: Int): Float {
            val percent = (MIN_IDLE_ALPHA_PERCENT + progress)
                .coerceIn(MIN_IDLE_ALPHA_PERCENT, MAX_IDLE_ALPHA_PERCENT)
            return percent / 100f
        }

        fun floatToAlphaProgress(alpha: Float): Int {
            val percent = (alpha.coerceIn(MIN_BUTTON_IDLE_ALPHA, MAX_BUTTON_IDLE_ALPHA) * 100f)
                .roundToInt()
                .coerceIn(MIN_IDLE_ALPHA_PERCENT, MAX_IDLE_ALPHA_PERCENT)
            return percent - MIN_IDLE_ALPHA_PERCENT
        }
    }
}
