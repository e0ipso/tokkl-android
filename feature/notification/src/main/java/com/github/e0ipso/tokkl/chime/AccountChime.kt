package com.github.e0ipso.tokkl.chime

import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.preferences.ChimeSetting
import com.github.e0ipso.tokkl.session.Session
import com.github.e0ipso.tokkl.timerstate.CurrentTimerState
import com.github.e0ipso.tokkl.timerstate.TimerControls
import java.time.Clock
import java.time.Instant

/**
 * The signed-in account's chime input, from the timer controls every surface shows, the server's
 * Pomodoro session, the phone's [clock] and [setting]. The running entry and its clock come from
 * the same read of the controls, so a queue send that gives an offline entry its server id between
 * two reads cannot make the timer look stopped. Call it off the main thread: the first read of the
 * held timer state loads it from disk.
 *
 * @param timerApi whether the account's server offers the timer API. Without it, a held
 *   Pomodoro session counts for nothing, as for the timer controls.
 */
internal class AccountChime(
    private val session: Session,
    private val setting: ChimeSetting,
    private val timerState: CurrentTimerState,
    private val timerApi: suspend () -> Boolean,
    private val clock: Clock,
) : ChimeAccount {

    override suspend fun input(): ChimeInput {
        val preferences = setting.current()
        val signedIn = session.isSignedIn()
        val controls = if (signedIn) timerState.currentControls() else TimerControls.Idle
        val pomodoroHeld = timerState.heldNow()?.pomodoro != null && timerApi()
        return chimeInput(controls, pomodoroHeld, clock.instant(), preferences, signedIn)
    }
}

/**
 * The chime input for the timer [controls] at the phone's [now], [signedIn] or not. The timer
 * qualifies only while the controls show a running entry outside a Pomodoro session, which
 * [pomodoroHeld] tells, and then counts the seconds the controls' clock shows.
 */
internal fun chimeInput(
    controls: TimerControls,
    pomodoroHeld: Boolean,
    now: Instant,
    preferences: ChimePreferences,
    signedIn: Boolean,
): ChimeInput {
    val running = (controls as? TimerControls.Running)?.entry?.takeIf { it.stop == null }
    val clock = chimeClock(controls, pomodoroHeld, now)
    val qualifies = clock.qualifies && running != null
    return ChimeInput(running, qualifies, if (qualifies) clock.seconds else 0, now, preferences, signedIn)
}
