package com.github.e0ipso.tokkl.chime

import com.github.e0ipso.tokkl.model.EntryWithSendState
import com.github.e0ipso.tokkl.model.TimeEntry
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.preferences.ChimeSetting
import com.github.e0ipso.tokkl.session.Session
import com.github.e0ipso.tokkl.timerstate.CurrentTimerState
import com.github.e0ipso.tokkl.timerstate.TimerControls
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.Instant

/**
 * The signed-in account's chime input, from the cache's running entry, the timer controls every
 * surface shows, the server's Pomodoro session, the phone's [clock] and [setting]. Call it off
 * the main thread: the first read of the held timer state loads it from disk.
 *
 * @param running the cache's running entry, or null while none runs.
 * @param timerApi whether the account's server offers the timer API. Without it, a held
 *   Pomodoro session counts for nothing, as for the timer controls.
 */
internal class AccountChime(
    private val session: Session,
    private val running: Flow<EntryWithSendState?>,
    private val setting: ChimeSetting,
    private val timerState: CurrentTimerState,
    private val timerApi: suspend () -> Boolean,
    private val clock: Clock,
) : ChimeAccount {

    override suspend fun input(): ChimeInput {
        val preferences = setting.current()
        val entry = running.first()?.entry?.takeIf { session.isSignedIn() }
        val controls = timerState.currentControls()
        val pomodoroHeld = timerState.heldNow()?.pomodoro != null && timerApi()
        return chimeInput(entry, controls, pomodoroHeld, clock.instant(), preferences)
    }
}

/**
 * The chime input for the [running] entry and the timer [controls] at the phone's [now]. The
 * timer qualifies only while the controls show [running] as a running timer outside a Pomodoro
 * session, which [pomodoroHeld] tells, and then counts the seconds the controls' clock shows.
 */
internal fun chimeInput(
    running: TimeEntry?,
    controls: TimerControls,
    pomodoroHeld: Boolean,
    now: Instant,
    preferences: ChimePreferences,
): ChimeInput {
    val entry = running?.takeIf { it.stop == null }
    val clock = chimeClock(controls, pomodoroHeld, now)
    val shown = entry != null && (controls as? TimerControls.Running)?.entry?.id == entry.id
    val qualifies = clock.qualifies && shown
    return ChimeInput(entry, qualifies, if (qualifies) clock.seconds else 0, now, preferences)
}
