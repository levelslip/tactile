package com.tactile.volume

import org.junit.Assert.assertEquals
import org.junit.Test

class OverlayLayoutMathTest {

    private val portraitBounds = OverlaySafeBounds(left = 16, top = 64, right = 704, bottom = 1520)
    private val landscapeBounds = OverlaySafeBounds(left = 64, top = 16, right = 1520, bottom = 704)

    @Test
    fun `clampButtonPosition keeps floating button within safe screen bounds`() {
        val size = 104

        val topLeft = OverlayLayoutMath.clampButtonPosition(portraitBounds, size, -50, 0)
        assertEquals(OverlayPosition(16, 64), topLeft)

        val bottomRight = OverlayLayoutMath.clampButtonPosition(portraitBounds, size, 900, 1800)
        assertEquals(OverlayPosition(600, 1416), bottomRight)
    }

    @Test
    fun `snapToEdge snaps to nearest horizontal edge and preserves y ratio across rotation`() {
        val size = 104

        val (sideRight, ratio) = OverlayLayoutMath.snapToEdge(portraitBounds, size, 450, 740)
        assertEquals(EdgeSide.RIGHT, sideRight)

        val (sideLeft, _) = OverlayLayoutMath.snapToEdge(portraitBounds, size, 120, 740)
        assertEquals(EdgeSide.LEFT, sideLeft)

        val rotatedPos = OverlayLayoutMath.computeButtonPosition(landscapeBounds, size, sideRight, ratio)
        assertEquals(1520 - size, rotatedPos.x)
        val maxLandscapeY = 704 - size
        assertEquals(16 + ((maxLandscapeY - 16) * ratio).toInt(), rotatedPos.y)
    }

    @Test
    fun `computePanelPosition replaces button flush at snapped edge and stays within vertical bounds`() {
        val size = 104
        val panelW = 200
        val panelH = 260

        val rightButton = OverlayPosition(x = 600, y = 700)
        val panelAtRight = OverlayLayoutMath.computePanelPosition(
            portraitBounds, rightButton, size, panelW, panelH
        )
        assertEquals(portraitBounds.right - panelW, panelAtRight.x)
        assertEquals(700 + size / 2 - panelH / 2, panelAtRight.y)

        val leftButton = OverlayPosition(x = 16, y = 1410)
        val panelAtLeft = OverlayLayoutMath.computePanelPosition(
            portraitBounds, leftButton, size, panelW, panelH
        )
        assertEquals(portraitBounds.left, panelAtLeft.x)
        assertEquals(portraitBounds.bottom - panelH, panelAtLeft.y)
    }
}
