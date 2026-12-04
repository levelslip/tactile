package com.tactile.volume

import android.content.Context
import android.media.AudioManager

/**
 * Result of a volume trigger attempt so system permission errors never crash the app.
 */
sealed class VolumeTriggerResult {
    data object Success : VolumeTriggerResult()
    data class SecurityBlocked(val message: String) : VolumeTriggerResult()
    data class Error(val message: String) : VolumeTriggerResult()
}

/**
 * Actual system media volume range (never hardcoded).
 */
data class MediaVolumeInfo(
    val current: Int,
    val min: Int,
    val max: Int
)

/**
 * Internal AudioManager abstraction allowing pure JVM unit tests without mocking libraries.
 */
interface AudioBackend {
    fun adjustStreamVolume(streamType: Int, direction: Int, flags: Int)
    fun getStreamVolume(streamType: Int): Int
    fun getStreamMinVolume(streamType: Int): Int
    fun getStreamMaxVolume(streamType: Int): Int
}

/**
 * The only class in the entire app that touches AudioManager directly.
 */
class AndroidAudioBackend(context: Context) : AudioBackend {
    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override fun adjustStreamVolume(streamType: Int, direction: Int, flags: Int) {
        audioManager.adjustStreamVolume(streamType, direction, flags)
    }

    override fun getStreamVolume(streamType: Int): Int =
        audioManager.getStreamVolume(streamType)

    override fun getStreamMinVolume(streamType: Int): Int =
        audioManager.getStreamMinVolume(streamType)

    override fun getStreamMaxVolume(streamType: Int): Int =
        audioManager.getStreamMaxVolume(streamType)
}

/**
 * Triggers Media (STREAM_MUSIC) volume changes using Android's native system slider (FLAG_SHOW_UI).
 */
class VolumeController(
    private val backend: AudioBackend
) {
    constructor(context: Context) : this(AndroidAudioBackend(context))

    fun volumeUp(showSystemUi: Boolean = true): VolumeTriggerResult =
        adjustMedia(AudioManager.ADJUST_RAISE, showSystemUi)

    fun volumeDown(showSystemUi: Boolean = true): VolumeTriggerResult =
        adjustMedia(AudioManager.ADJUST_LOWER, showSystemUi)

    /**
     * Shows Android's native media volume slider without changing the current volume level.
     */
    fun showSystemSlider(): VolumeTriggerResult =
        adjustMedia(AudioManager.ADJUST_SAME, showSystemUi = true)

    fun getMediaVolumeInfo(): MediaVolumeInfo {
        val min = backend.getStreamMinVolume(AudioManager.STREAM_MUSIC)
        val max = backend.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(min)
        val current = backend.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(min, max)
        return MediaVolumeInfo(current = current, min = min, max = max)
    }

    private fun adjustMedia(direction: Int, showSystemUi: Boolean): VolumeTriggerResult {
        val flags = if (showSystemUi) AudioManager.FLAG_SHOW_UI else 0
        return try {
            backend.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, flags)
            VolumeTriggerResult.Success
        } catch (e: SecurityException) {
            VolumeTriggerResult.SecurityBlocked(e.message ?: "Volume change blocked by system")
        } catch (e: RuntimeException) {
            VolumeTriggerResult.Error(e.message ?: "Failed to adjust volume")
        }
    }
}
