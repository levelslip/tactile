package com.tactile.volume

import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeControllerTest {

    private class FakeAudioBackend : AudioBackend {
        var volume = 8
        var min = 0
        var max = 15
        var throwSecurity = false
        var lastStreamType = -1
        var lastDirection = -999
        var lastFlags = -1
        var adjustCount = 0

        override fun adjustStreamVolume(streamType: Int, direction: Int, flags: Int) {
            lastStreamType = streamType
            lastDirection = direction
            lastFlags = flags
            adjustCount++
            if (throwSecurity) {
                throw SecurityException("Blocked by policy")
            }
            when (direction) {
                AudioManager.ADJUST_RAISE -> volume = (volume + 1).coerceIn(min, max)
                AudioManager.ADJUST_LOWER -> volume = (volume - 1).coerceIn(min, max)
                AudioManager.ADJUST_SAME -> Unit
            }
        }

        override fun getStreamVolume(streamType: Int): Int = volume
        override fun getStreamMinVolume(streamType: Int): Int = min
        override fun getStreamMaxVolume(streamType: Int): Int = max
    }

    @Test
    fun `volumeUp adjusts STREAM_MUSIC up and requests system UI`() {
        val backend = FakeAudioBackend()
        val controller = VolumeController(backend)

        val result = controller.volumeUp()

        assertEquals(VolumeTriggerResult.Success, result)
        assertEquals(AudioManager.STREAM_MUSIC, backend.lastStreamType)
        assertEquals(AudioManager.ADJUST_RAISE, backend.lastDirection)
        assertEquals(AudioManager.FLAG_SHOW_UI, backend.lastFlags)
        assertEquals(9, backend.volume)
    }

    @Test
    fun `volumeDown adjusts STREAM_MUSIC down and requests system UI`() {
        val backend = FakeAudioBackend()
        val controller = VolumeController(backend)

        val result = controller.volumeDown()

        assertEquals(VolumeTriggerResult.Success, result)
        assertEquals(AudioManager.STREAM_MUSIC, backend.lastStreamType)
        assertEquals(AudioManager.ADJUST_LOWER, backend.lastDirection)
        assertEquals(AudioManager.FLAG_SHOW_UI, backend.lastFlags)
        assertEquals(7, backend.volume)
    }

    @Test
    fun `volumeDown without system UI passes zero flags`() {
        val backend = FakeAudioBackend()
        val controller = VolumeController(backend)

        val result = controller.volumeDown(showSystemUi = false)

        assertEquals(VolumeTriggerResult.Success, result)
        assertEquals(0, backend.lastFlags)
        assertEquals(7, backend.volume)
    }

    @Test
    fun `showSystemSlider sends ADJUST_SAME with FLAG_SHOW_UI without changing volume`() {
        val backend = FakeAudioBackend()
        val controller = VolumeController(backend)

        val result = controller.showSystemSlider()

        assertEquals(VolumeTriggerResult.Success, result)
        assertEquals(AudioManager.STREAM_MUSIC, backend.lastStreamType)
        assertEquals(AudioManager.ADJUST_SAME, backend.lastDirection)
        assertEquals(AudioManager.FLAG_SHOW_UI, backend.lastFlags)
        assertEquals(8, backend.volume)
    }

    @Test
    fun `getMediaVolumeInfo reads dynamic bounds from backend`() {
        val backend = FakeAudioBackend().apply {
            min = 0
            max = 100
            volume = 42
        }
        val controller = VolumeController(backend)

        val info = controller.getMediaVolumeInfo()

        assertEquals(MediaVolumeInfo(current = 42, min = 0, max = 100), info)
    }

    @Test
    fun `security exception returns SecurityBlocked instead of crashing`() {
        val backend = FakeAudioBackend().apply { throwSecurity = true }
        val controller = VolumeController(backend)

        val result = controller.volumeUp()

        assertTrue(result is VolumeTriggerResult.SecurityBlocked)
        assertEquals(1, backend.adjustCount)
    }
}
