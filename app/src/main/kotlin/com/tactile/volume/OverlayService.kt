package com.tactile.volume

import android.animation.ValueAnimator
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import kotlin.math.roundToInt

/**
 * Foreground service active only while Persistent Notification or Floating Overlay Button is enabled.
 * Hosts the TYPE_APPLICATION_OVERLAY floating button and replacement + / - mini-panel when permitted.
 */
class OverlayService : Service() {

    private lateinit var prefs: AppPrefs
    private lateinit var volumeController: VolumeController
    private lateinit var windowManager: WindowManager

    private var isForegroundActive = false
    private var floatingButtonView: FloatingButtonView? = null
    private var buttonParams: WindowManager.LayoutParams? = null
    private var panelWrapperView: FrameLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var snapAnimator: ValueAnimator? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val panelAutoHideRunnable = Runnable { hideMiniPanel() }

    override fun onCreate() {
        super.onCreate()
        prefs = AppPrefs(applicationContext)
        volumeController = VolumeController(applicationContext)
        windowManager = getSystemService(WindowManager::class.java)
        NotificationController.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_SYNC
        if (action == ACTION_STOP) {
            stopServiceCleanly()
            return START_NOT_STICKY
        }

        // Start foreground immediately to avoid ForegroundServiceDidNotStartInTimeException.
        ensureForeground()

        val hasOverlayPermission = Settings.canDrawOverlays(this)
        if (!shouldRun(prefs.notificationEnabled, prefs.overlayEnabled, hasOverlayPermission)) {
            stopServiceCleanly()
            return START_NOT_STICKY
        }

        syncOverlayViews(hasOverlayPermission)

        when (action) {
            ACTION_VOLUME_UP -> volumeController.volumeUp(showSystemUi = true)
            ACTION_VOLUME_DOWN -> volumeController.volumeDown(showSystemUi = true)
            ACTION_SYNC -> Unit
        }

        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!Settings.canDrawOverlays(this) || !prefs.overlayEnabled) {
            removeOverlayViews()
            if (!prefs.notificationEnabled) {
                stopServiceCleanly()
            }
            return
        }
        cancelSnapAnimation()
        applyButtonLayoutFromPrefs()
        repositionMiniPanelIfVisible()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        cancelSnapAnimation()
        removeOverlayViews()
        isForegroundActive = false
        super.onDestroy()
    }

    private fun ensureForeground() {
        val notification = NotificationController.buildNotification(this)
        startForeground(NotificationController.NOTIFICATION_ID, notification)
        isForegroundActive = true
    }

    private fun stopServiceCleanly() {
        cancelSnapAnimation()
        removeOverlayViews()
        if (isForegroundActive) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isForegroundActive = false
        }
        stopSelf()
    }

    private fun syncOverlayViews(hasOverlayPermission: Boolean) {
        if (prefs.overlayEnabled && hasOverlayPermission) {
            ensureFloatingButtonAttached()
        } else {
            removeOverlayViews()
        }
    }

    private fun ensureFloatingButtonAttached() {
        val sizePx = dpToPx(prefs.buttonSizeDp)
        val existingView = floatingButtonView
        val existingParams = buttonParams
        if (existingView != null && existingParams != null) {
            existingView.applyAppearance(sizePx, prefs.buttonIdleAlpha)
            applyButtonLayoutFromPrefs()
            repositionMiniPanelIfVisible()
            return
        }

        val safeBounds = currentSafeBounds()
        val initialPos = OverlayLayoutMath.computeButtonPosition(
            bounds = safeBounds,
            buttonSizePx = sizePx,
            edgeSide = prefs.overlayEdgeSide,
            yRatio = prefs.overlayYRatio
        )

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            x = initialPos.x
            y = initialPos.y
        }

        val buttonView = FloatingButtonView(
            context = this,
            getCurrentWindowPos = {
                val p = buttonParams
                if (p != null) OverlayPosition(p.x, p.y) else initialPos
            },
            onTap = { onFloatingButtonTapped() },
            onDragStart = {
                cancelSnapAnimation()
                hideMiniPanel()
            },
            onDragMove = { rawX, rawY -> updateFloatingButtonDuringDrag(rawX, rawY) },
            onDragEnd = { finalX, finalY -> snapFloatingButtonToEdge(finalX, finalY) }
        ).apply {
            applyAppearance(sizePx, prefs.buttonIdleAlpha)
        }

        try {
            windowManager.addView(buttonView, params)
            floatingButtonView = buttonView
            buttonParams = params
        } catch (_: RuntimeException) {
            buttonView.cleanup()
            removeOverlayViews()
            if (!prefs.notificationEnabled) {
                stopServiceCleanly()
            }
        }
    }

    private fun applyButtonLayoutFromPrefs() {
        val view = floatingButtonView ?: return
        val params = buttonParams ?: return
        val sizePx = dpToPx(prefs.buttonSizeDp)
        val pos = OverlayLayoutMath.computeButtonPosition(
            bounds = currentSafeBounds(),
            buttonSizePx = sizePx,
            edgeSide = prefs.overlayEdgeSide,
            yRatio = prefs.overlayYRatio
        )
        params.width = sizePx
        params.height = sizePx
        params.x = pos.x
        params.y = pos.y
        safeUpdateViewLayout(view, params)
    }

    private fun updateFloatingButtonDuringDrag(rawX: Int, rawY: Int) {
        val view = floatingButtonView ?: return
        val params = buttonParams ?: return
        val clamped = OverlayLayoutMath.clampButtonPosition(
            bounds = currentSafeBounds(),
            buttonSizePx = params.width,
            x = rawX,
            y = rawY
        )
        params.x = clamped.x
        params.y = clamped.y
        safeUpdateViewLayout(view, params)
    }

    private fun snapFloatingButtonToEdge(finalX: Int, finalY: Int) {
        val view = floatingButtonView ?: return
        val params = buttonParams ?: return
        val safeBounds = currentSafeBounds()
        val clamped = OverlayLayoutMath.clampButtonPosition(
            bounds = safeBounds,
            buttonSizePx = params.width,
            x = finalX,
            y = finalY
        )
        val (edgeSide, yRatio) = OverlayLayoutMath.snapToEdge(
            bounds = safeBounds,
            buttonSizePx = params.width,
            currentX = clamped.x,
            currentY = clamped.y
        )
        prefs.overlayEdgeSide = edgeSide
        prefs.overlayYRatio = yRatio

        val targetPos = OverlayLayoutMath.computeButtonPosition(
            bounds = safeBounds,
            buttonSizePx = params.width,
            edgeSide = edgeSide,
            yRatio = yRatio
        )

        cancelSnapAnimation()
        val startX = clamped.x
        params.y = targetPos.y
        if (startX == targetPos.x) {
            params.x = targetPos.x
            safeUpdateViewLayout(view, params)
            return
        }

        snapAnimator = ValueAnimator.ofInt(startX, targetPos.x).apply {
            duration = SNAP_ANIM_DURATION_MS
            interpolator = DecelerateInterpolator()
            addUpdateListener { animator ->
                val currentView = floatingButtonView ?: return@addUpdateListener
                val currentParams = buttonParams ?: return@addUpdateListener
                currentParams.x = animator.animatedValue as Int
                safeUpdateViewLayout(currentView, currentParams)
            }
            start()
        }
    }

    private fun onFloatingButtonTapped() {
        if (!Settings.canDrawOverlays(this)) {
            removeOverlayViews()
            if (!prefs.notificationEnabled) {
                stopServiceCleanly()
            }
            return
        }
        if (panelWrapperView != null) {
            hideMiniPanel()
            return
        }
        showMiniPanel()
    }

    private fun showMiniPanel() {
        val btnParams = buttonParams ?: return
        if (!Settings.canDrawOverlays(this)) return
        hideMiniPanel()

        val wrapper = object : FrameLayout(this) {
            override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
                if (ev.actionMasked == MotionEvent.ACTION_OUTSIDE) {
                    hideMiniPanel()
                    return true
                }
                return super.dispatchTouchEvent(ev)
            }
        }

        val panelView = VolumePanelView(this).apply {
            bind(
                volumeController = volumeController,
                showCloseButton = false,
                showLabels = false,
                onClose = { hideMiniPanel() },
                onAdjusted = { scheduleMiniPanelAutoHide() }
            )
        }
        wrapper.addView(
            panelView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )

        val safeBounds = currentSafeBounds()
        val maxW = (safeBounds.right - safeBounds.left).coerceAtLeast(1)
        val maxH = (safeBounds.bottom - safeBounds.top).coerceAtLeast(1)
        wrapper.measure(
            View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST)
        )

        val panelPos = OverlayLayoutMath.computePanelPosition(
            bounds = safeBounds,
            buttonPos = OverlayPosition(btnParams.x, btnParams.y),
            buttonSizePx = btnParams.width,
            panelWidthPx = wrapper.measuredWidth,
            panelHeightPx = wrapper.measuredHeight
        )

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            x = panelPos.x
            y = panelPos.y
        }

        try {
            windowManager.addView(wrapper, params)
            panelWrapperView = wrapper
            panelParams = params
            floatingButtonView?.apply {
                setPanelOpen(true)
                visibility = View.GONE
            }
            scheduleMiniPanelAutoHide()
        } catch (_: RuntimeException) {
            hideMiniPanel()
        }
    }

    private fun scheduleMiniPanelAutoHide() {
        mainHandler.removeCallbacks(panelAutoHideRunnable)
        if (panelWrapperView != null) {
            mainHandler.postDelayed(panelAutoHideRunnable, PANEL_AUTO_HIDE_DELAY_MS)
        }
    }

    private fun repositionMiniPanelIfVisible() {
        val wrapper = panelWrapperView ?: return
        val pParams = panelParams ?: return
        val bParams = buttonParams ?: return
        val safeBounds = currentSafeBounds()
        val pos = OverlayLayoutMath.computePanelPosition(
            bounds = safeBounds,
            buttonPos = OverlayPosition(bParams.x, bParams.y),
            buttonSizePx = bParams.width,
            panelWidthPx = wrapper.width.takeIf { it > 0 } ?: wrapper.measuredWidth,
            panelHeightPx = wrapper.height.takeIf { it > 0 } ?: wrapper.measuredHeight
        )
        pParams.x = pos.x
        pParams.y = pos.y
        safeUpdateViewLayout(wrapper, pParams)
    }

    private fun hideMiniPanel() {
        mainHandler.removeCallbacks(panelAutoHideRunnable)
        val wrapper = panelWrapperView
        panelWrapperView = null
        panelParams = null
        floatingButtonView?.apply {
            visibility = View.VISIBLE
            setPanelOpen(false)
        }
        if (wrapper != null) {
            safeRemoveView(wrapper)
        }
    }

    private fun removeFloatingButton() {
        val view = floatingButtonView
        floatingButtonView = null
        buttonParams = null
        if (view != null) {
            view.cleanup()
            safeRemoveView(view)
        }
    }

    private fun removeOverlayViews() {
        hideMiniPanel()
        removeFloatingButton()
    }

    private fun safeUpdateViewLayout(view: View, params: WindowManager.LayoutParams) {
        if (!Settings.canDrawOverlays(this)) {
            removeOverlayViews()
            if (!prefs.notificationEnabled) {
                stopServiceCleanly()
            }
            return
        }
        try {
            windowManager.updateViewLayout(view, params)
        } catch (_: RuntimeException) {
            removeOverlayViews()
            if (!prefs.notificationEnabled) {
                stopServiceCleanly()
            }
        }
    }

    private fun safeRemoveView(view: View) {
        try {
            if (view.isAttachedToWindow) {
                windowManager.removeViewImmediate(view)
            }
        } catch (_: RuntimeException) {
        }
    }

    private fun cancelSnapAnimation() {
        snapAnimator?.cancel()
        snapAnimator = null
    }

    private fun currentSafeBounds(): OverlaySafeBounds {
        val metrics = windowManager.currentWindowMetrics
        val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
            WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
        )
        val marginPx = dpToPx(EDGE_MARGIN_DP)
        val width = metrics.bounds.width()
        val height = metrics.bounds.height()
        val left = insets.left + marginPx
        val top = insets.top + marginPx
        val right = (width - insets.right - marginPx).coerceAtLeast(left + 1)
        val bottom = (height - insets.bottom - marginPx).coerceAtLeast(top + 1)
        return OverlaySafeBounds(left = left, top = top, right = right, bottom = bottom)
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).roundToInt().coerceAtLeast(1)

    companion object {
        const val ACTION_SYNC = "com.tactile.volume.action.SYNC"
        const val ACTION_STOP = "com.tactile.volume.action.STOP"
        const val ACTION_VOLUME_UP = "com.tactile.volume.action.VOLUME_UP"
        const val ACTION_VOLUME_DOWN = "com.tactile.volume.action.VOLUME_DOWN"

        private const val EDGE_MARGIN_DP = 8
        private const val SNAP_ANIM_DURATION_MS = 180L
        private const val PANEL_AUTO_HIDE_DELAY_MS = 3000L

        fun shouldRun(
            notificationEnabled: Boolean,
            overlayEnabled: Boolean,
            hasOverlayPermission: Boolean
        ): Boolean = notificationEnabled || (overlayEnabled && hasOverlayPermission)

        fun shouldAutoStartOnBoot(
            autoStartEnabled: Boolean,
            notificationEnabled: Boolean,
            overlayEnabled: Boolean,
            hasOverlayPermission: Boolean
        ): Boolean = autoStartEnabled && shouldRun(
            notificationEnabled = notificationEnabled,
            overlayEnabled = overlayEnabled,
            hasOverlayPermission = hasOverlayPermission
        )

        fun actionIntent(context: Context, action: String): Intent =
            Intent(context, OverlayService::class.java).apply {
                this.action = action
            }

        fun sync(context: Context) {
            val appCtx = context.applicationContext
            val prefs = AppPrefs(appCtx)
            val shouldRunNow = shouldRun(
                notificationEnabled = prefs.notificationEnabled,
                overlayEnabled = prefs.overlayEnabled,
                hasOverlayPermission = Settings.canDrawOverlays(appCtx)
            )
            if (shouldRunNow) {
                appCtx.startForegroundService(actionIntent(appCtx, ACTION_SYNC))
            } else {
                appCtx.stopService(Intent(appCtx, OverlayService::class.java))
            }
        }
    }
}
