package com.github.e0ipso.tokkl.chime

import com.github.e0ipso.tokkl.cache.AccountCache
import com.github.e0ipso.tokkl.model.EntryId
import com.github.e0ipso.tokkl.model.TimeEntry
import com.github.e0ipso.tokkl.platform.AppHook
import com.github.e0ipso.tokkl.platform.collectDurably
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.preferences.ChimeSetting
import com.github.e0ipso.tokkl.session.AccountDataOwner
import com.github.e0ipso.tokkl.session.SignOutPhase
import com.github.e0ipso.tokkl.storage.ValueStore
import com.github.e0ipso.tokkl.timerstate.AccountTimerStates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import kotlin.coroutines.CoroutineContext

/**
 * The timer the chime follows, and the last chime heard for it. Its identity is the running
 * entry's [id] plus its [start] in epoch seconds, as for the reminder. [index] is the last chime
 * heard, counted every [minutes] minutes of displayed time.
 */
data class ChimeTimer(val id: Long, val start: Long, val index: Long, val minutes: Int)

/**
 * What the chime reads for the signed-in account: the [running] entry, or null while none runs;
 * whether it [qualifies] for chimes; the [seconds] its clock shows at the phone's [now]; the
 * account's [preferences]; and whether the phone is [signedIn].
 */
data class ChimeInput(
    val running: TimeEntry?,
    val qualifies: Boolean,
    val seconds: Long,
    val now: Instant,
    val preferences: ChimePreferences,
    val signedIn: Boolean,
)

/** The one alarm at the next chime. A new [schedule] replaces the old alarm. */
interface ChimeAlarms {

    /** Sets the alarm at [atMillis], in epoch milliseconds on the phone's clock. */
    fun schedule(atMillis: Long)

    fun cancel()

    /**
     * Sets the alarm again after a reboot, an app update or a clock change while [enabled]. It
     * follows the account and the setting, never one timer: each change makes Android reset the
     * app's home screen widgets.
     */
    fun keepAcrossRestarts(enabled: Boolean)
}

/** The chime's notification, such as [ChimeNotifier] posts. */
interface ChimeNotice {

    /** Plays the chime for a timer at [seconds] of displayed time. */
    fun post(seconds: Long)

    fun remove()
}

/** What the chime reads for the signed-in account. [AccountChime] reads it there; the unit tests answer in memory. */
interface ChimeAccount {

    suspend fun input(): ChimeInput
}

/**
 * Chimes every N minutes of a running timer's displayed time, from the running entry, the held
 * timer state and the chime setting. One alarm waits for the next chime, and no work runs between
 * chimes. The last chime heard is persisted before the chime plays, so process death, a reboot or
 * a second delivery never plays a chime twice.
 *
 * - [reconcile] never plays a chime. A new timer, a timer with nothing stored and a new interval
 *   record the chime the clock has reached as heard, so none of them chimes at once. A resumed
 *   chain is a new timer whose clock counts the chain's stored seconds, so its next chime comes
 *   at the next multiple of the chain's time.
 * - [fire] plays the latest chime the clock has reached, once, when it is newer than the one
 *   heard for the same timer and interval. A late alarm thus plays one chime, never several.
 * - A chime that came due before its alarm went off stays due. A reconcile that runs first, as
 *   at the start of the process the alarm wakes or after a reboot, sets the alarm at once.
 *
 * Both read the input again under one lock, so an alarm for a timer no longer running, or one
 * that arrives after the cancel, plays nothing.
 */
class ChimeSync(
    private val account: ChimeAccount,
    private val currentId: suspend (EntryId) -> EntryId,
    private val timers: ValueStore<ChimeTimer?>,
    private val alarms: ChimeAlarms,
    private val notice: ChimeNotice,
) : AccountDataOwner {

    override val signOutPhase = SignOutPhase.CLEAR_DATA

    override suspend fun forgetAccount() = forget()

    private val lock = Mutex()

    /** A failed read of the changes or a failed reconcile tries again after a wait, as [collectDurably] does. */
    fun follow(changes: Flow<*>, scope: CoroutineScope, io: CoroutineContext) = scope.launch(io) {
        changes.collectDurably("ChimeSync") { reconcile() }
    }

    /** Sets or cancels the alarm for the timer now. It never plays a chime. */
    suspend fun reconcile(): Unit = lock.withLock { update(account.input(), fired = false) }

    /** The alarm went off: plays the chime the clock has reached, if it is new, and sets the next alarm. */
    suspend fun fire(): Unit = lock.withLock { update(account.input(), fired = true) }

    suspend fun forget(): Unit = lock.withLock {
        silence()
        alarms.keepAcrossRestarts(false)
    }

    private suspend fun update(input: ChimeInput, fired: Boolean) {
        val entry = input.running
        val preferences = input.preferences.clamped()
        alarms.keepAcrossRestarts(input.signedIn && preferences.enabled)
        if (entry == null || !input.qualifies || !preferences.enabled) return silence()
        val minutes = preferences.minutes
        val reached = chimeIndex(input.seconds, minutes, qualifies = true)
        val stored = timers.load()
        val previous = stored?.takeIf {
            it.minutes == minutes && it.start == entry.start.epochSecond && currentId(EntryId(it.id)) == entry.id
        }
        val chime = fired && previous != null && reached > previous.index
        val timer = when {
            previous == null -> ChimeTimer(entry.id.value, entry.start.epochSecond, reached, minutes)
            chime -> previous.copy(id = entry.id.value, index = reached)
            else -> previous.copy(id = entry.id.value)
        }
        // Persist first, so another process or a second delivery never plays it twice.
        if (timer != stored) timers.save(timer)
        if (chime) notice.post(input.seconds)
        val wait = secondsUntilChime(input.seconds, minutes, timer.index)
        alarms.schedule(input.now.plusSeconds(wait).toEpochMilli())
    }

    private suspend fun silence() {
        alarms.cancel()
        notice.remove()
        if (timers.load() != null) timers.save(null)
    }
}

/**
 * Follows the chime from process start. The cache's running entry, the timer controls, which
 * change when a timer pauses, resumes or a Pomodoro session starts or ends, and the chime
 * setting each reconcile it.
 */
class ChimeHook(
    private val chime: Lazy<ChimeSync>,
    private val setting: Lazy<ChimeSetting>,
    private val cache: Lazy<AccountCache>,
    private val timerStates: Lazy<AccountTimerStates>,
    private val scope: CoroutineScope,
    private val io: CoroutineContext,
) : AppHook {
    override fun processStart() {
        chime.value.follow(
            combine(cache.value.running, timerStates.value.controls, setting.value.loaded, ::Triple),
            scope,
            io,
        )
    }
}
