package com.github.e0ipso.tokkl.chime

import com.github.e0ipso.tokkl.timerstate.TimerControls
import com.github.e0ipso.tokkl.timerstate.seconds
import java.time.Instant

/**
 * What the chime reads from the timer: whether it [qualifies] for chimes, and the [seconds] its
 * clock shows. A timer that does not qualify shows 0.
 */
data class ChimeClock(val qualifies: Boolean, val seconds: Long)

/**
 * The chime clock for [controls] at the phone's [now]. Only a running timer qualifies, and not
 * while [pomodoroHeld] says the server holds a Pomodoro session. A resumed chain counts its
 * stored seconds, so Resume does not restart the cycle.
 */
fun chimeClock(controls: TimerControls, pomodoroHeld: Boolean, now: Instant): ChimeClock =
    if (controls is TimerControls.Running && !pomodoroHeld) {
        ChimeClock(qualifies = true, seconds = controls.seconds(now))
    } else {
        ChimeClock(qualifies = false, seconds = 0)
    }

/**
 * The latest chime the clock's [seconds] have reached, every [minutes] minutes: the highest k ≥ 1
 * with seconds ≥ k × minutes × 60, or 0 before the first chime or when the timer does not
 * [qualify][qualifies]. A late wakeup thus gives one index, never several. The caller passes
 * [minutes] already clamped to the setting's range. Negative seconds count as 0.
 */
fun chimeIndex(seconds: Long, minutes: Int, qualifies: Boolean): Long {
    if (!qualifies) return 0
    return seconds.coerceAtLeast(0) / interval(minutes)
}

/**
 * The seconds from the clock's [seconds] until chime [index] + 1, every [minutes] minutes, never
 * negative. The caller passes [minutes] already clamped to the setting's range. Negative seconds
 * count as 0.
 */
fun secondsUntilChime(seconds: Long, minutes: Int, index: Long): Long =
    ((index + 1) * interval(minutes) - seconds.coerceAtLeast(0)).coerceAtLeast(0)

private fun interval(minutes: Int): Long = minutes * SECONDS_PER_MINUTE

private const val SECONDS_PER_MINUTE = 60L
