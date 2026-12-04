package com.tactile.volume

import android.content.Context
import android.media.AudioManager

/**
 * Hasil eksekusi pemicu volume agar kegagalan izin sistem tidak pernah menyebabkan crash.
 */
sealed class VolumeTriggerResult {
    data object Success : VolumeTriggerResult()
    data class SecurityBlocked(val message: String) : VolumeTriggerResult()
    data class Error(val message: String) : VolumeTriggerResult()
}

/**
 * Informasi rentang volume media aktual dari sistem (tidak di-hardcode).
 */
data class MediaVolumeInfo(
    val current: Int,
    val min: Int,
    val max: Int
)

/**
 * Abstraksi internal AudioManager agar logika VolumeController dapat diuji di JVM
 * tanpa library mock pihak ketiga.
 */
interface AudioBackend {
    fun adjustStreamVolume(streamType: Int, direction: Int, flags: Int)
    fun getStreamVolume(streamType: Int): Int
    fun getStreamMinVolume(streamType: Int): Int
    fun getStreamMaxVolume(streamType: Int): Int
}

/**
 * Satu-satunya kelas di seluruh aplikasi yang menyentuh AudioManager secara langsung.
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
 * Pemicu volume Media (STREAM_MUSIC) yang memanfaatkan slider bawaan Android (FLAG_SHOW_UI).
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
     * Memunculkan slider volume media bawaan Android tanpa mengubah level volume.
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
            VolumeTriggerResult.SecurityBlocked(e.message ?: "Perubahan volume ditolak sistem")
        } catch (e: RuntimeException) {
            VolumeTriggerResult.Error(e.message ?: "Gagal memicu volume")
        }
    }
}
