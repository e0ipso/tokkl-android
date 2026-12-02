package com.github.e0ipso.tokkl.chime

import com.github.e0ipso.tokkl.model.EntryFields
import com.github.e0ipso.tokkl.model.EntryId
import com.github.e0ipso.tokkl.model.EntryTiming
import com.github.e0ipso.tokkl.model.TimeEntry
import com.github.e0ipso.tokkl.model.WorkspaceId
import com.github.e0ipso.tokkl.timerstate.TimerControls
import com.github.e0ipso.tokkl.timerstate.TimerTarget
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.Instant

class ChimeIndexTest {
    private val now = Instant.parse("2026-12-02T12:00:00Z")

    private fun running(elapsed: Long, accumulated: Long = 0, offset: Duration = Duration.ZERO) = TimerControls.Running(
        entry = TimeEntry(
            EntryId(1), WorkspaceId(1), null, null, "Work",
            EntryTiming.Running(now.minusSeconds(elapsed)), false, emptyList(), emptyList(),
        ),
        unsent = false,
        accumulatedSeconds = accumulated,
        target = TimerTarget.Running(EntryId(1), "account"),
        clockOffset = offset,
    )

    @Test
    fun indexIsTheLatestChimeReached() {
        // seconds, minutes, qualifies -> index
        val cases = listOf(
            Triple(Triple(0L, 30, true), 0L, "start"),
            Triple(Triple(1_799L, 30, true), 0L, "below the first chime"),
            Triple(Triple(1_800L, 30, true), 1L, "exact first boundary"),
            Triple(Triple(3_599L, 30, true), 1L, "just below the second boundary"),
            Triple(Triple(3_600L, 30, true), 2L, "exact second boundary"),
            Triple(Triple(10 * 3_600L + 5, 30, true), 20L, "a large jump gives one latest index"),
            Triple(Triple(7_200L, 30, false), 0L, "not qualifying"),
            Triple(Triple(-60L, 5, true), 0L, "clock moved back"),
        )
        for ((input, expected, name) in cases) {
            val (seconds, minutes, qualifies) = input
            assertEquals(name, expected, chimeIndex(seconds, minutes, qualifies))
        }
    }

    @Test
    fun secondsUntilChimeCountsToTheNextIndex() {
        assertEquals("at start", 1_800L, secondsUntilChime(0, 30, 0))
        assertEquals("at a boundary", 1_800L, secondsUntilChime(1_800, 30, 1))
        assertEquals("between boundaries", 1L, secondsUntilChime(3_599, 30, 1))
        assertEquals("index already behind the clock", 0L, secondsUntilChime(4_000, 30, 1))
        assertEquals("clock moved back", 300L, secondsUntilChime(-60, 5, 0))
    }

    @Test
    fun onlyARunningTimerOutsideAPomodoroSessionQualifies() {
        val paused = TimerControls.Paused(
            seconds = 7_200,
            workspaceId = WorkspaceId(1),
            fields = EntryFields(),
            target = TimerTarget.Paused(3, "account"),
        )
        val none = ChimeClock(qualifies = false, seconds = 0)
        assertEquals(ChimeClock(qualifies = true, seconds = 600), chimeClock(running(600), pomodoroHeld = false, now))
        assertEquals(none, chimeClock(running(600), pomodoroHeld = true, now))
        assertEquals(none, chimeClock(paused, pomodoroHeld = false, now))
        assertEquals(none, chimeClock(TimerControls.Idle, pomodoroHeld = false, now))
    }

    @Test
    fun aResumedChainCountsItsStoredSecondsOnTheServerClock() {
        // 25 stored minutes plus 4 on the phone's clock, which runs 60 s behind the server's.
        val clock = chimeClock(running(240, accumulated = 1_500, offset = Duration.ofSeconds(60)), false, now)
        assertEquals(ChimeClock(qualifies = true, seconds = 1_800), clock)
        assertEquals(1L, chimeIndex(clock.seconds, 30, clock.qualifies))
    }
}
