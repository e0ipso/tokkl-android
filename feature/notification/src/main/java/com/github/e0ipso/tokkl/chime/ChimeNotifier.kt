package com.github.e0ipso.tokkl.chime

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import com.github.e0ipso.tokkl.feature.notification.R
import com.github.e0ipso.tokkl.navigation.PageTap
import com.github.e0ipso.tokkl.platform.ChimeChannel
import com.github.e0ipso.tokkl.platform.mainActivityIntent
import com.github.e0ipso.tokkl.time.formatDurationWithoutSeconds
import com.github.e0ipso.tokkl.core.ui.R as UiR

/**
 * Plays the running timer chime: one short notification on its own channel, whose sound is
 * `res/raw/running_timer_chime.wav`. Do Not Disturb, silent mode and the user's channel settings
 * decide whether it is heard. A channel's sound is fixed when Android creates the channel, so a
 * new sound needs a new channel id.
 */
class ChimeNotifier(context: Context) : ChimeNotice {
    private val context = context.applicationContext
    private val manager = this.context.getSystemService(NotificationManager::class.java)

    init {
        manager.createNotificationChannel(channel())
    }

    /**
     * Shows the chime for a timer at [seconds] of displayed time. It replaces the previous chime
     * and times out by itself. Without notification permission it posts nothing.
     */
    override fun post(seconds: Long) {
        if (!manager.areNotificationsEnabled()) return
        manager.notify(NOTIFICATION_ID, build(seconds))
    }

    override fun remove() = manager.cancel(NOTIFICATION_ID)

    private fun channel(): NotificationChannel = NotificationChannel(
        ChimeChannel.ID,
        context.getString(R.string.chime_channel),
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
        setSound(
            sound(),
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
    }

    /** `android.resource://<package>/raw/running_timer_chime`. */
    private fun sound(): Uri {
        val id = R.raw.running_timer_chime
        return Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .appendPath(context.resources.getResourceTypeName(id))
            .appendPath(context.resources.getResourceEntryName(id))
            .build()
    }

    private fun build(seconds: Long): Notification = Notification.Builder(context, ChimeChannel.ID)
        .setSmallIcon(UiR.drawable.ic_nav_timer)
        .setContentText(context.getString(R.string.chime_text, formatDurationWithoutSeconds(seconds)))
        .setCategory(Notification.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setTimeoutAfter(TIMEOUT_MILLIS)
        .setContentIntent(
            PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                PageTap.REMINDER.into(
                    mainActivityIntent(context).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                ),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            ),
        )
        .build()

    companion object {
        const val NOTIFICATION_ID = 5

        /** How long a chime stays on show. */
        const val TIMEOUT_MILLIS = 5_000L
    }
}
