package com.github.e0ipso.tokkl.settings

import android.app.NotificationManager
import org.junit.Assert.assertEquals
import org.junit.Test

class ChimeAudibilityTest {

    @Test
    fun missingPermissionOnAndroid13AndLaterComesBeforeAMutedChannel() {
        val audibility = chimeAudibility(
            sdk = 33,
            permissionGranted = { false },
            notificationsEnabled = { false },
            channelImportance = { NotificationManager.IMPORTANCE_NONE },
        )

        assertEquals(ChimeAudibility.NEEDS_PERMISSION, audibility)
    }

    /** Android 12 has no runtime permission: the app's switch in system settings decides. */
    @Test
    fun notificationsTurnedOffBeforeAndroid13NeedTheSettingsPage() {
        val audibility = chimeAudibility(
            sdk = 31,
            permissionGranted = { false },
            notificationsEnabled = { false },
            channelImportance = { null },
        )

        assertEquals(ChimeAudibility.MUTED, audibility)
    }

    @Test
    fun onlyAChannelWithImportanceNoneIsMuted() {
        fun with(importance: Int?) = chimeAudibility(
            sdk = 36,
            permissionGranted = { true },
            notificationsEnabled = { true },
            channelImportance = { importance },
        )

        assertEquals(ChimeAudibility.MUTED, with(NotificationManager.IMPORTANCE_NONE))
        assertEquals(ChimeAudibility.AUDIBLE, with(NotificationManager.IMPORTANCE_MIN))
        // The notifier makes the channel at the first chime, so a missing one is not muted.
        assertEquals(ChimeAudibility.AUDIBLE, with(null))
    }
}
