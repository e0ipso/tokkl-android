package com.github.e0ipso.tokkl.chime

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import com.github.e0ipso.tokkl.platform.IoDispatcher
import com.github.e0ipso.tokkl.platform.finishOnce
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.IOException

/**
 * The one alarm at the next chime. It wakes the phone from idle with
 * [AlarmManager.setExactAndAllowWhileIdle], and shows no alarm icon. API 31 and 32 let the user
 * revoke exact alarms; without them it sets [AlarmManager.setAndAllowWhileIdle], which Android
 * may deliver late. A late alarm still plays one chime, as [ChimeSync] says.
 *
 * One [PendingIntent] holds the alarm, so a new [schedule] replaces the old one.
 * [keepAcrossRestarts] enables [ChimeRearmReceiver], so a reboot or a clock change sets the alarm
 * again. The manifest leaves it disabled, so a reboot while signed out or with the chime off does
 * not start the app.
 */
class ChimeAlarm(context: Context) : ChimeAlarms {
    private val context = context.applicationContext
    private val manager = this.context.getSystemService(AlarmManager::class.java)

    override fun schedule(atMillis: Long) {
        val operation = operation()
        if (manager.canScheduleExactAlarms()) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, operation)
                return
            } catch (_: SecurityException) {
                // Revoked between the check and the call. The permission broadcast reconciles again.
            }
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, operation)
    }

    override fun cancel() {
        manager.cancel(operation())
    }

    /** Changes the receiver's state only when it differs, because each change resets the widgets. */
    override fun keepAcrossRestarts(enabled: Boolean) {
        val component = ComponentName(context, ChimeRearmReceiver::class.java)
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        val packages = context.packageManager
        if (packages.getComponentEnabledSetting(component) == state) return
        packages.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
    }

    private fun operation(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST,
        Intent(context, ChimeAlarmReceiver::class.java).setAction(ChimeAlarmReceiver.ACTION_FIRE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private companion object {
        const val REQUEST = 1
    }
}

/**
 * The chime alarm. Not exported: only [ChimeAlarm]'s own [PendingIntent] reaches it. It hands
 * the wakeup to [ChimeSync.fire], which plays the chime the clock has reached, if it is new.
 */
class ChimeAlarmReceiver :
    BroadcastReceiver(),
    KoinComponent {
    private val chime: ChimeSync by inject()
    private val scope: CoroutineScope by inject()
    private val io: CoroutineDispatcher by inject(IoDispatcher)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val finish = goAsync().finishOnce()
        scope.launch(io) {
            try {
                chime.fire()
            } catch (failure: IOException) {
                logStoreFailure(failure)
            } finally {
                finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "com.github.e0ipso.tokkl.chime.FIRE"
    }
}

/**
 * Sets the chime alarm again after boot, an app update, a clock or timezone change, or a grant
 * of the exact-alarm permission, through [ChimeSync.reconcile], which never plays a chime.
 *
 * Declared disabled. [ChimeAlarm] enables it while the phone is signed in with the chime on. The
 * system sends these protected broadcasts, so the receiver is exported.
 */
class ChimeRearmReceiver :
    BroadcastReceiver(),
    KoinComponent {
    private val chime: ChimeSync by inject()
    private val scope: CoroutineScope by inject()
    private val io: CoroutineDispatcher by inject(IoDispatcher)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        val finish = goAsync().finishOnce()
        scope.launch(io) {
            try {
                chime.reconcile()
            } catch (failure: IOException) {
                logStoreFailure(failure)
            } finally {
                finish()
            }
        }
    }

    companion object {
        val ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}

/**
 * The chime could not read or write its store, as on a full disk. Nothing plays, since the chime
 * saves its index before it plays, and the next change of the timer or the setting sets the alarm
 * again. The failure goes to the phone's log, which stays on the phone, instead of ending the app.
 */
private fun logStoreFailure(failure: IOException) {
    Log.e("Tokkl", "The running timer chime could not use its store", failure)
}
