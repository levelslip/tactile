package com.tactile.volume

import org.junit.Assert.assertEquals
import org.junit.Test

class AppPrefsMathTest {

    @Test
    fun `button size slider progress converts cleanly within bounds`() {
        assertEquals(40, AppPrefs.sizeProgressToDp(-5))
        assertEquals(52, AppPrefs.sizeProgressToDp(12))
        assertEquals(72, AppPrefs.sizeProgressToDp(99))

        assertEquals(0, AppPrefs.dpToSizeProgress(30))
        assertEquals(12, AppPrefs.dpToSizeProgress(52))
        assertEquals(32, AppPrefs.dpToSizeProgress(90))
    }

    @Test
    fun `button idle opacity slider progress converts cleanly within bounds`() {
        assertEquals(0.20f, AppPrefs.alphaProgressToFloat(-5), 0.001f)
        assertEquals(0.45f, AppPrefs.alphaProgressToFloat(25), 0.001f)
        assertEquals(1.00f, AppPrefs.alphaProgressToFloat(120), 0.001f)

        assertEquals(0, AppPrefs.floatToAlphaProgress(0.05f))
        assertEquals(25, AppPrefs.floatToAlphaProgress(0.45f))
        assertEquals(80, AppPrefs.floatToAlphaProgress(1.50f))
    }
}
