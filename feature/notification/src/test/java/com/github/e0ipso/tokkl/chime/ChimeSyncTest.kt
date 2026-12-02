package com.github.e0ipso.tokkl.chime

import com.github.e0ipso.tokkl.model.EntryFields
import com.github.e0ipso.tokkl.model.EntryId
import com.github.e0ipso.tokkl.model.EntryTiming
import com.github.e0ipso.tokkl.model.TimeEntry
import com.github.e0ipso.tokkl.model.WorkspaceId
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.storage.valueStore
import com.github.e0ipso.tokkl.timerstate.TimerControls
import com.github.e0ipso.tokkl.timerstate.TimerTarget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import kotlin.coroutines.EmptyCoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class ChimeSyncTest {

    @Test fun chimesAtEachMultipleOfTheIntervalAndNeverBefore() = runTest {
        val phone = Phone(this)
        val changes = MutableStateFlow(0)
        phone.startProcess().follow(changes, backgroundScope, EmptyCoroutineContext)
        runCurrent()
        assertEquals("the first chime waits 15 minutes", phone.millisAt(900), phone.alarmAt)

        phone.at(600)
        changes.value++
        runCurrent()
        assertEquals("a change of the running entry moves nothing", phone.millisAt(900), phone.alarmAt)
        phone.atMillis(899_999)
        assertTrue(phone.chimes.isEmpty())

        phone.at(900)
        assertEquals(listOf(900L), phone.chimes)
        assertEquals(phone.millisAt(1_800), phone.alarmAt)
        phone.at(1_800)
        assertEquals(listOf(900L, 1_800L), phone.chimes)
        assertEquals(phone.millisAt(2_700), phone.alarmAt)
    }

    @Test fun aProcessRestartNeitherReplaysNorLosesAChime() = runTest {
        val phone = Phone(this)
        phone.startProcess().reconcile()
        phone.at(900)
        assertEquals(listOf(900L), phone.chimes)

        phone.at(1_200)
        phone.startProcess().reconcile()
        assertEquals("a restart partway through a cycle does not chime", listOf(900L), phone.chimes)
        assertEquals(phone.millisAt(1_800), phone.alarmAt)

        // The alarm at 1800 s comes late and starts a new process, whose own reconcile runs first.
        phone.dozeMillis = 2_000
        phone.sync.reconcile()
        phone.at(1_801)
        phone.startProcess().reconcile()
        runCurrent()
        assertEquals("the late chime still plays, once", listOf(900L, 1_801L), phone.chimes)
        phone.at(2_699)
        assertEquals(listOf(900L, 1_801L), phone.chimes)
        phone.at(2_700)
        assertEquals(listOf(900L, 1_801L, 2_700L), phone.chimes)
    }

    @Test fun aProcessKilledAsTheChimePlaysNeverReplaysIt() = runTest {
        val phone = Phone(this)
        phone.dozeMillis = 60_000
        phone.startProcess().reconcile()
        phone.at(900)
        phone.killedAsTheChimePlays = true
        assertTrue(runCatching { phone.sync.fire() }.isFailure)

        phone.startProcess().reconcile()
        phone.sync.fire()
        phone.at(1_000)
        assertEquals("the chime was heard before it played", listOf(900L), phone.chimes)
    }

    @Test fun aLateAlarmPlaysOneChimeForTheLatestIndex() = runTest {
        val phone = Phone(this)
        phone.dozeMillis = 1_500_000
        phone.startProcess().reconcile()
        phone.at(2_399)
        assertTrue(phone.chimes.isEmpty())

        phone.at(2_400)
        assertEquals("one chime for 2400 s, not one for 900 s and another for 1800 s", listOf(2_400L), phone.chimes)
        assertEquals(phone.millisAt(2_700), phone.alarmAt)
        phone.sync.fire()
        assertEquals("a second delivery plays nothing", listOf(2_400L), phone.chimes)
        phone.at(2_700)
        assertEquals(listOf(2_400L, 2_700L), phone.chimes)
    }

    @Test fun stopPausePomodoroSettingOffAndSignOutCancelTheChime() = runTest {
        suspend fun cancels(name: String, end: suspend Phone.() -> Unit) {
            val phone = Phone(this)
            phone.startProcess().reconcile()
            phone.at(300)

            phone.end()

            assertNull(name, phone.alarmAt)
            assertNull(name, phone.stored)
            assertEquals(name, 1, phone.removals)
            phone.sync.fire()
            phone.at(7_200)
            assertTrue("$name: an alarm after the cancel plays nothing", phone.chimes.isEmpty())
        }

        cancels("stop") {
            show(TimerControls.Idle)
            sync.reconcile()
        }
        cancels("pause") {
            show(paused(300))
            sync.reconcile()
        }
        cancels("Pomodoro start") {
            pomodoro = true
            show(runningControls(timer, pausable = false))
            sync.reconcile()
        }
        cancels("setting off") {
            preferences = ChimePreferences(enabled = false)
            sync.reconcile()
        }
        cancels("sign-out") {
            sync.forgetAccount()
            signedIn = false
            show(TimerControls.Idle)
        }
    }

    /** Each change to the restart receiver makes Android reset the app's widgets, so a timer never changes it. */
    @Test fun onlyTheSettingAndTheAccountKeepTheAlarmAcrossRestarts() = runTest {
        val phone = Phone(this)
        phone.startProcess().reconcile()
        assertTrue("signed in with the chime on", phone.keptAcrossRestarts)
        phone.at(300)
        for (shown in listOf(paused(300), TimerControls.Idle, runningControls(phone.timer))) {
            phone.show(shown)
            phone.sync.reconcile()
        }
        phone.at(900)
        assertEquals(listOf(900L), phone.chimes)
        assertEquals("pause, stop, start and a chime change nothing", 1, phone.restartChanges)

        phone.preferences = ChimePreferences(enabled = false)
        phone.sync.reconcile()
        assertFalse("the chime is off", phone.keptAcrossRestarts)
        phone.preferences = ChimePreferences()
        phone.sync.reconcile()
        assertTrue(phone.keptAcrossRestarts)

        phone.sync.forgetAccount()
        phone.signedIn = false
        phone.show(TimerControls.Idle)
        phone.sync.reconcile()
        assertFalse("signed out", phone.keptAcrossRestarts)
        assertEquals(4, phone.restartChanges)
    }

    @Test fun aNewTimerOrAResumedChainDoesNotChimeAtOnce() = runTest {
        val phone = Phone(this)
        phone.startProcess().reconcile()
        phone.at(600)
        // Another device started this timer 40 minutes ago: its clock shows 2400 s.
        val other = entry(2, START.minusSeconds(1_800))
        phone.show(runningControls(other))
        phone.sync.reconcile()
        assertTrue(phone.chimes.isEmpty())
        assertEquals("the next multiple of 900 s on its clock", phone.millisAt(900), phone.alarmAt)
        phone.at(900)
        assertEquals(listOf(2_700L), phone.chimes)

        phone.at(1_200)
        phone.show(paused(3_000))
        phone.sync.reconcile()
        phone.at(1_800)
        // Resume makes a clone that adds its time to the chain's 3000 s.
        val clone = entry(3, START.plusSeconds(1_800))
        phone.show(runningControls(clone, accumulated = 3_000))
        phone.sync.reconcile()
        assertEquals(listOf(2_700L), phone.chimes)
        assertEquals("the chain's next multiple, not 15 minutes after Resume", phone.millisAt(2_400), phone.alarmAt)
        phone.at(2_400)
        assertEquals(listOf(2_700L, 3_600L), phone.chimes)
    }

    @Test fun anIntervalChangeDoesNotChimeAtOnce() = runTest {
        val phone = Phone(this)
        phone.startProcess().reconcile()
        phone.at(720)
        phone.preferences = ChimePreferences(minutes = 5)
        phone.sync.reconcile()
        phone.sync.fire()
        assertTrue("720 s passed two 5-minute chimes, and neither plays", phone.chimes.isEmpty())
        assertEquals(phone.millisAt(900), phone.alarmAt)
        phone.at(900)
        assertEquals(listOf(900L), phone.chimes)

        phone.at(1_000)
        phone.preferences = ChimePreferences(minutes = 20)
        phone.sync.reconcile()
        assertEquals(listOf(900L), phone.chimes)
        assertEquals(phone.millisAt(1_200), phone.alarmAt)
        phone.at(1_200)
        assertEquals(listOf(900L, 1_200L), phone.chimes)
    }

    @Test fun aStaleAlarmPlaysNothingButAnAnsweredStartIsTheSameTimer() = runTest {
        val phone = Phone(this)
        val offline = entry(-1, START)
        phone.show(runningControls(offline))
        phone.startProcess().reconcile()
        phone.at(600)
        // The server answered the start made offline: the cache holds it under the server's id.
        phone.mappings[EntryId(-1)] = EntryId(1)
        phone.show(runningControls(phone.timer))
        phone.at(900)
        assertEquals(listOf(900L), phone.chimes)

        phone.at(1_000)
        // Another device switched timers while this process slept, so no reconcile ran.
        val other = entry(2, START.minusSeconds(850))
        phone.show(runningControls(other))
        phone.at(1_800)
        assertEquals("the alarm set for timer 1 plays nothing for timer 2", listOf(900L), phone.chimes)
        assertEquals(phone.millisAt(1_850), phone.alarmAt)
        phone.at(1_850)
        assertEquals(listOf(900L, 2_700L), phone.chimes)
    }

    /**
     * One phone in virtual time. Its clock reads the test scheduler, from [START]. Its one chime
     * alarm goes off when virtual time reaches it and calls the process's [sync]. Its store and
     * its alarm outlive a process, as on Android. The account shows [controls],
     * [pomodoro] and [preferences].
     */
    private class Phone(private val test: TestScope) {
        private val origin = test.testScheduler.currentTime
        private val now: Instant get() = START.plusMillis(test.testScheduler.currentTime - origin)

        val timer = entry(1, START)
        private var controls: TimerControls = runningControls(timer)
        var pomodoro = false
        var preferences = ChimePreferences()
        var signedIn = true
        val mappings = mutableMapOf<EntryId, EntryId>()

        var stored: ChimeTimer? = null
        val chimes = mutableListOf<Long>()
        var removals = 0

        /** When the alarm goes off on the phone's clock, or null while none is set. */
        var alarmAt: Long? = null

        /** Whether the alarm is set again after a reboot, and how often that changed. */
        var keptAcrossRestarts = false
        var restartChanges = 0

        /** The process dies as the next chime plays, after its sound has started. */
        var killedAsTheChimePlays = false

        /** How long Doze holds the next alarm past its time. */
        var dozeMillis = 0L
        private var alarm: Job? = null

        /** The process running now. */
        lateinit var sync: ChimeSync

        fun show(shown: TimerControls) {
            controls = shown
        }

        /** A process start: a new [ChimeSync] over the same store and alarm. */
        fun startProcess(): ChimeSync = ChimeSync(
            account = object : ChimeAccount {
                override suspend fun input() = chimeInput(controls, pomodoro, now, preferences, signedIn)
            },
            currentId = { mappings[it] ?: it },
            timers = valueStore(load = { stored }, save = { stored = it }),
            alarms = object : ChimeAlarms {
                override fun schedule(atMillis: Long) {
                    alarm?.cancel()
                    alarmAt = atMillis
                    val late = dozeMillis.also { dozeMillis = 0 }
                    alarm = test.backgroundScope.launch {
                        delay(atMillis + late - now.toEpochMilli())
                        alarm = null
                        alarmAt = null
                        sync.fire()
                    }
                }

                override fun cancel() {
                    alarm?.cancel()
                    alarm = null
                    alarmAt = null
                }

                override fun keepAcrossRestarts(enabled: Boolean) {
                    if (enabled == keptAcrossRestarts) return
                    keptAcrossRestarts = enabled
                    restartChanges++
                }
            },
            notice = object : ChimeNotice {
                override fun post(seconds: Long) {
                    chimes += seconds
                    if (killedAsTheChimePlays) {
                        killedAsTheChimePlays = false
                        throw IllegalStateException("the process was killed")
                    }
                }

                override fun remove() {
                    removals++
                }
            },
        ).also { sync = it }

        /** Lets virtual time run until the phone's clock is [seconds] past [START]. */
        fun at(seconds: Long) = atMillis(seconds * 1_000)

        fun atMillis(millis: Long) {
            test.advanceTimeBy(origin + millis - test.testScheduler.currentTime)
            test.runCurrent()
        }

        fun millisAt(seconds: Long) = START.plusSeconds(seconds).toEpochMilli()
    }

    private companion object {
        val START: Instant = Instant.parse("2026-12-02T09:00:00Z")

        fun entry(id: Long, start: Instant) = TimeEntry(
            EntryId(id), WorkspaceId(1), null, null, "Work",
            EntryTiming.Running(start), false, emptyList(), emptyList(),
        )

        fun runningControls(entry: TimeEntry, accumulated: Long = 0, pausable: Boolean = true) = TimerControls.Running(
            entry = entry,
            unsent = false,
            accumulatedSeconds = accumulated,
            target = TimerTarget.Running(entry.id, "account"),
            pausable = pausable,
        )

        fun paused(seconds: Long) = TimerControls.Paused(
            seconds = seconds,
            workspaceId = WorkspaceId(1),
            fields = EntryFields(),
            target = TimerTarget.Paused(1, "account"),
        )
    }
}
