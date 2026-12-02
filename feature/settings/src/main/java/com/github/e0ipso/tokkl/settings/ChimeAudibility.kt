package com.github.e0ipso.tokkl.settings

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import com.github.e0ipso.tokkl.platform.ChimeChannel

/** Whether the running timer chime can sound now, and what the user can do when it cannot. */
enum class ChimeAudibility {
    AUDIBLE,

    /** Android 13 or later without the notification permission. The app can ask for it. */
    NEEDS_PERMISSION,

    /** The app's notifications or the chime channel are off. Only system settings can turn them on. */
    MUTED,
}

/** Reads the platform's notification state each time Settings shows. */
fun interface ChimeAudibilityCheck {
    fun current(): ChimeAudibility
}

/** The check against [context]'s permission, the app's notification switch and the chime channel. */
fun platformChimeAudibility(context: Context) = ChimeAudibilityCheck {
    val notifications = NotificationManagerCompat.from(context)
    chimeAudibility(
        sdk = Build.VERSION.SDK_INT,
        permissionGranted = {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        },
        notificationsEnabled = notifications::areNotificationsEnabled,
        channelImportance = { notifications.getNotificationChannel(ChimeChannel.ID)?.importance },
    )
}

/**
 * A missing permission comes first, because only it has a request of its own. A channel that
 * does not exist yet counts as audible: the notifier makes it at the first chime.
 */
internal fun chimeAudibility(
    sdk: Int,
    permissionGranted: () -> Boolean,
    notificationsEnabled: () -> Boolean,
    channelImportance: () -> Int?,
): ChimeAudibility = when {
    sdk >= Build.VERSION_CODES.TIRAMISU && !permissionGranted() -> ChimeAudibility.NEEDS_PERMISSION
    !notificationsEnabled() -> ChimeAudibility.MUTED
    channelImportance() == NotificationManager.IMPORTANCE_NONE -> ChimeAudibility.MUTED
    else -> ChimeAudibility.AUDIBLE
}

/** The chime channel's page in system settings, which also holds the app's notification switch. */
fun chimeChannelSettingsIntent(context: Context): Intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    .putExtra(Settings.EXTRA_CHANNEL_ID, ChimeChannel.ID)

internal fun appNotificationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
