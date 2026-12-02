package com.github.e0ipso.tokkl.chime

import android.app.Notification
import android.app.NotificationManager
import android.media.AudioAttributes
import android.net.Uri
import android.service.notification.StatusBarNotification
import androidx.test.platform.app.InstrumentationRegistry
import com.github.e0ipso.tokkl.feature.notification.R
import com.github.e0ipso.tokkl.notification.RunningNotifications
import com.github.e0ipso.tokkl.platform.ChimeChannel
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

/** The chime's channel plays the chime WAV, and a posted chime shows and then times out. */
class ChimeNotifierTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val manager = context.getSystemService(NotificationManager::class.java)

    @After fun removeChime() = ChimeNotifier(context).remove()

    @Test fun channelPlaysTheWavAndAPostedChimeShowsThenTimesOut() {
        RunningNotifications.allow()
        val notifier = ChimeNotifier(context)

        val channel = checkNotNull(manager.getNotificationChannel(ChimeChannel.ID)) { "no chime channel" }
        val sound = Uri.parse("android.resource://${context.packageName}/raw/running_timer_chime")
        assertEquals(sound, channel.sound)
        assertEquals(AudioAttributes.USAGE_NOTIFICATION, channel.audioAttributes.usage)
        val played = context.contentResolver.openInputStream(sound)!!.use { it.readBytes() }
        val wav = context.resources.openRawResource(R.raw.running_timer_chime).use { it.readBytes() }
        assertArrayEquals(wav, played)

        notifier.post(15 * 60L)
        val shown = await("the posted chime") { it != null }
        assertEquals(ChimeChannel.ID, shown!!.notification.channelId)
        assertEquals(
            "Timer still running: 0:15",
            shown.notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString(),
        )
        await("the timed-out chime", ChimeNotifier.TIMEOUT_MILLIS + WAIT_MILLIS) { it == null }
    }

    private fun shown(): StatusBarNotification? = manager.activeNotifications.firstOrNull {
        it.id == ChimeNotifier.NOTIFICATION_ID && it.notification.flags and Notification.FLAG_GROUP_SUMMARY == 0
    }

    private fun await(
        what: String,
        millis: Long = WAIT_MILLIS,
        done: (StatusBarNotification?) -> Boolean,
    ): StatusBarNotification? {
        val deadline = System.nanoTime() + millis * 1_000_000
        while (true) {
            val now = shown()
            if (done(now)) return now
            if (System.nanoTime() > deadline) throw AssertionError("$what: shown ${now?.notification?.extras}")
            Thread.sleep(POLL_MILLIS)
        }
    }

    private companion object {
        const val WAIT_MILLIS = 10_000L
        const val POLL_MILLIS = 100L
    }
}
