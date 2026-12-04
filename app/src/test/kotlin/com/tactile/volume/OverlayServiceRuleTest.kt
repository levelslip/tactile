package com.tactile.volume

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayServiceRuleTest {

    @Test
    fun `foreground service does not run when only Quick Settings tile is used`() {
        assertFalse(
            OverlayService.shouldRun(
                notificationEnabled = false,
                overlayEnabled = false,
                hasOverlayPermission = true
            )
        )
    }

    @Test
    fun `foreground service runs when persistent notification is enabled`() {
        assertTrue(
            OverlayService.shouldRun(
                notificationEnabled = true,
                overlayEnabled = false,
                hasOverlayPermission = false
            )
        )
    }

    @Test
    fun `foreground service does not run for overlay without overlay permission`() {
        assertFalse(
            OverlayService.shouldRun(
                notificationEnabled = false,
                overlayEnabled = true,
                hasOverlayPermission = false
            )
        )
    }

    @Test
    fun `foreground service runs when overlay is enabled and permitted`() {
        assertTrue(
            OverlayService.shouldRun(
                notificationEnabled = false,
                overlayEnabled = true,
                hasOverlayPermission = true
            )
        )
    }

    @Test
    fun `boot receiver skips service start when auto-start is disabled`() {
        assertFalse(
            OverlayService.shouldAutoStartOnBoot(
                autoStartEnabled = false,
                notificationEnabled = true,
                overlayEnabled = true,
                hasOverlayPermission = true
            )
        )
    }

    @Test
    fun `boot receiver skips service start when only Quick Settings tile is used`() {
        assertFalse(
            OverlayService.shouldAutoStartOnBoot(
                autoStartEnabled = true,
                notificationEnabled = false,
                overlayEnabled = false,
                hasOverlayPermission = true
            )
        )
    }

    @Test
    fun `boot receiver starts service when auto-start and active entry point are enabled`() {
        assertTrue(
            OverlayService.shouldAutoStartOnBoot(
                autoStartEnabled = true,
                notificationEnabled = false,
                overlayEnabled = true,
                hasOverlayPermission = true
            )
        )
    }
}
