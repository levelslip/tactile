package com.tactile.volume

enum class EdgeSide {
    LEFT,
    RIGHT
}

data class OverlaySafeBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
)

data class OverlayPosition(
    val x: Int,
    val y: Int
)

/**
 * Pure geometry helpers for clamping, edge-snapping, rotation-safe positioning,
 * and placing the replacement + / - mini-panel inside screen safe bounds.
 */
object OverlayLayoutMath {

    fun computeButtonPosition(
        bounds: OverlaySafeBounds,
        buttonSizePx: Int,
        edgeSide: EdgeSide,
        yRatio: Float
    ): OverlayPosition {
        val minX = bounds.left
        val maxX = (bounds.right - buttonSizePx).coerceAtLeast(minX)
        val minY = bounds.top
        val maxY = (bounds.bottom - buttonSizePx).coerceAtLeast(minY)
        val usableHeight = (maxY - minY).coerceAtLeast(0)
        val x = if (edgeSide == EdgeSide.LEFT) minX else maxX
        val y = minY + (usableHeight * yRatio.coerceIn(0f, 1f)).toInt()
        return OverlayPosition(x = x, y = y)
    }

    fun clampButtonPosition(
        bounds: OverlaySafeBounds,
        buttonSizePx: Int,
        x: Int,
        y: Int
    ): OverlayPosition {
        val minX = bounds.left
        val maxX = (bounds.right - buttonSizePx).coerceAtLeast(minX)
        val minY = bounds.top
        val maxY = (bounds.bottom - buttonSizePx).coerceAtLeast(minY)
        return OverlayPosition(
            x = x.coerceIn(minX, maxX),
            y = y.coerceIn(minY, maxY)
        )
    }

    fun snapToEdge(
        bounds: OverlaySafeBounds,
        buttonSizePx: Int,
        currentX: Int,
        currentY: Int
    ): Pair<EdgeSide, Float> {
        val buttonCenterX = currentX + buttonSizePx / 2f
        val boundsCenterX = (bounds.left + bounds.right) / 2f
        val side = if (buttonCenterX < boundsCenterX) EdgeSide.LEFT else EdgeSide.RIGHT

        val minY = bounds.top
        val maxY = (bounds.bottom - buttonSizePx).coerceAtLeast(minY)
        val usableHeight = (maxY - minY).coerceAtLeast(0)
        val yRatio = if (usableHeight == 0) {
            0f
        } else {
            ((currentY.coerceIn(minY, maxY) - minY).toFloat() / usableHeight).coerceIn(0f, 1f)
        }
        return side to yRatio
    }

    /**
     * Places the + / - mini-panel directly on the snapped edge in place of the hidden button,
     * aligned vertically with the button center and clamped to safe screen bounds.
     */
    fun computePanelPosition(
        bounds: OverlaySafeBounds,
        buttonPos: OverlayPosition,
        buttonSizePx: Int,
        panelWidthPx: Int,
        panelHeightPx: Int
    ): OverlayPosition {
        val buttonCenterX = buttonPos.x + buttonSizePx / 2f
        val boundsCenterX = (bounds.left + bounds.right) / 2f
        val minX = bounds.left
        val maxX = (bounds.right - panelWidthPx).coerceAtLeast(minX)
        val x = if (buttonCenterX < boundsCenterX) minX else maxX

        val rawY = buttonPos.y + buttonSizePx / 2 - panelHeightPx / 2
        val minY = bounds.top
        val maxY = (bounds.bottom - panelHeightPx).coerceAtLeast(minY)
        val y = rawY.coerceIn(minY, maxY)

        return OverlayPosition(x = x, y = y)
    }
}
