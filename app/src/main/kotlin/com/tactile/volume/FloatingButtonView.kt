package com.tactile.volume

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.ImageView
import kotlin.math.hypot

/**
 * Circular floating overlay button (AssistiveTouch style) supporting drag,
 * tap detection, and event-driven one-shot idle fade.
 */
@SuppressLint("ViewConstructor")
class FloatingButtonView(
    context: Context,
    private val getCurrentWindowPos: () -> OverlayPosition,
    private val onTap: () -> Unit,
    private val onDragStart: () -> Unit,
    private val onDragMove: (rawX: Int, rawY: Int) -> Unit,
    private val onDragEnd: (finalX: Int, finalY: Int) -> Unit
) : FrameLayout(context) {

    private val iconView = ImageView(context)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    private var idleAlpha: Float = AppPrefs.DEFAULT_BUTTON_IDLE_ALPHA
    private var keepAwake: Boolean = false

    private var downRawX = 0f
    private var downRawY = 0f
    private var startWindowX = 0
    private var startWindowY = 0
    private var lastAppliedX = 0
    private var lastAppliedY = 0
    private var isDragging = false

    private val fadeOutRunnable = Runnable {
        if (!keepAwake) {
            animate()
                .alpha(idleAlpha)
                .setDuration(FADE_ANIM_DURATION_MS)
                .start()
        }
    }

    init {
        isClickable = true
        isFocusable = false
        contentDescription = context.getString(R.string.floating_button_desc)
        setBackgroundResource(R.drawable.bg_floating_button)

        iconView.setImageResource(R.drawable.ic_tile_volume)
        iconView.imageTintList =
            ColorStateList.valueOf(context.getColor(R.color.tactile_text_primary))
        iconView.scaleType = ImageView.ScaleType.FIT_CENTER
        addView(
            iconView,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)
        )
        scheduleIdleFade()
    }

    fun applyAppearance(sizePx: Int, alpha: Float) {
        idleAlpha = alpha.coerceIn(AppPrefs.MIN_BUTTON_IDLE_ALPHA, AppPrefs.MAX_BUTTON_IDLE_ALPHA)
        val iconPadding = (sizePx * ICON_PADDING_RATIO).toInt().coerceAtLeast(1)
        iconView.setPadding(iconPadding, iconPadding, iconPadding, iconPadding)
        if (!keepAwake) {
            scheduleIdleFade()
        }
    }

    fun setPanelOpen(isOpen: Boolean) {
        keepAwake = isOpen
        if (isOpen) {
            cancelIdleFade()
            alpha = 1f
        } else {
            scheduleIdleFade()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                cancelIdleFade()
                alpha = 1f
                downRawX = event.rawX
                downRawY = event.rawY
                val current = getCurrentWindowPos()
                startWindowX = current.x
                startWindowY = current.y
                lastAppliedX = current.x
                lastAppliedY = current.y
                isDragging = false
                isPressed = true
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - downRawX
                val dy = event.rawY - downRawY
                if (!isDragging && hypot(dx.toDouble(), dy.toDouble()) > touchSlop) {
                    isDragging = true
                    isPressed = false
                    onDragStart()
                }
                if (isDragging) {
                    lastAppliedX = startWindowX + dx.toInt()
                    lastAppliedY = startWindowY + dy.toInt()
                    onDragMove(lastAppliedX, lastAppliedY)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                isPressed = false
                if (isDragging) {
                    isDragging = false
                    onDragEnd(lastAppliedX, lastAppliedY)
                } else {
                    performClick()
                    onTap()
                }
                scheduleIdleFade()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                if (isDragging) {
                    isDragging = false
                    onDragEnd(lastAppliedX, lastAppliedY)
                }
                scheduleIdleFade()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDetachedFromWindow() {
        cleanup()
        super.onDetachedFromWindow()
    }

    fun cleanup() {
        cancelIdleFade()
        animate().cancel()
    }

    private fun cancelIdleFade() {
        mainHandler.removeCallbacks(fadeOutRunnable)
        animate().cancel()
    }

    private fun scheduleIdleFade() {
        mainHandler.removeCallbacks(fadeOutRunnable)
        if (!keepAwake) {
            mainHandler.postDelayed(fadeOutRunnable, IDLE_FADE_DELAY_MS)
        }
    }

    companion object {
        private const val IDLE_FADE_DELAY_MS = 2200L
        private const val FADE_ANIM_DURATION_MS = 250L
        private const val ICON_PADDING_RATIO = 0.27f
    }
}
