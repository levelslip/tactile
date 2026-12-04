package com.tactile.volume

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Manages the low-priority silent notification channel and persistent Down / Up notification.
 */
object NotificationController {

    const val CHANNEL_ID = "tactile_volume_controls"
    const val NOTIFICATION_ID = 1001

    private const val REQ_CONTENT = 10
    private const val REQ_DOWN = 11
    private const val REQ_UP = 12

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notif_channel_description)
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            setShowBadge(false)
        }
        if (existing == null || existing.name != channel.name) {
            manager.createNotificationChannel(channel)
        }
    }

    fun buildNotification(context: Context): Notification {
        ensureChannel(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            REQ_CONTENT,
            Intent(context, SettingsActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val downIntent = PendingIntent.getForegroundService(
            context,
            REQ_DOWN,
            OverlayService.actionIntent(context, OverlayService.ACTION_VOLUME_DOWN),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val upIntent = PendingIntent.getForegroundService(
            context,
            REQ_UP,
            OverlayService.actionIntent(context, OverlayService.ACTION_VOLUME_UP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val downAction = Notification.Action.Builder(
            null,
            context.getString(R.string.notif_action_down),
            downIntent
        ).build()

        val upAction = Notification.Action.Builder(
            null,
            context.getString(R.string.notif_action_up),
            upIntent
        ).build()

        return Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_volume)
            .setContentTitle(context.getString(R.string.notif_title))
            .setContentText(context.getString(R.string.notif_text))
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(downAction)
            .addAction(upAction)
            .build()
    }
}
