package com.github.e0ipso.tokkl.timerstate

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.github.e0ipso.tokkl.AirplaneMode
import com.github.e0ipso.tokkl.MainActivity
import com.github.e0ipso.tokkl.SessionRule
import com.github.e0ipso.tokkl.TimerActionToasts
import com.github.e0ipso.tokkl.api.HttpMethod
import com.github.e0ipso.tokkl.api.TimerState
import com.github.e0ipso.tokkl.api.api
import com.github.e0ipso.tokkl.api.app
import com.github.e0ipso.tokkl.awaitControls
import com.github.e0ipso.tokkl.awaitTimerPage
import com.github.e0ipso.tokkl.components.changes
import com.github.e0ipso.tokkl.components.heldTimerState
import com.github.e0ipso.tokkl.components.timerActions
import com.github.e0ipso.tokkl.components.timerControls
import com.github.e0ipso.tokkl.core.ui.R
import com.github.e0ipso.tokkl.model.PauseChain
import com.github.e0ipso.tokkl.notification.RunningNotifications
import com.github.e0ipso.tokkl.notification.action
import com.github.e0ipso.tokkl.notification.stopAction
import com.github.e0ipso.tokkl.orFail
import com.github.e0ipso.tokkl.pomodoro.PomodoroRingObservation
import com.github.e0ipso.tokkl.timer.TimerAcceptanceFixture
import com.github.e0ipso.tokkl.timerstate.HeldTimerState
import com.github.e0ipso.tokkl.timerstate.held
import com.github.e0ipso.tokkl.widget.NativeWidget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import java.time.Instant
import java.time.temporal.ChronoUnit
import com.github.e0ipso.tokkl.core.timersync.R as TimerNoticeR
import com.github.e0ipso.tokkl.feature.notification.R as NotificationR
import com.github.e0ipso.tokkl.feature.timer.R as TimerR
import com.github.e0ipso.tokkl.feature.widget.R as WidgetR

/**
 * Without a connection, each of the six timer actions that need the server, Pause, Resume and
 * Discard of the pause chain and Start, Next phase and End of a Pomodoro session, fails with the
 * offline message on the surfaces the user taps it on, and leaves the phone as it was: the same
 * held timer state and nothing queued. The surfaces here are the app's Timer and Pomodoro pages,
 * the running notification, the widget, the session notification, the ringing notification and
 * the full-screen alarm; the tile and the reminder are covered by RunningTileServerTest and
 * ReminderServerTest. Ordinary Start and Stop, a resumed clone's Stop among them, still change
 * the phone at once and go through the queue to the real server.
 *
 * The phone runs in airplane mode, so no request reaches the server. Another device of the same
 * user sets up and reads the server's timer, as the web app would.
 */
class TimerActionsOfflineServerTest {
    private val compose = createEmptyComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(SessionRule()).around(compose)
    private val fixture = TimerAcceptanceFixture()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val app get() = fixture.app
    private val device = UiDevice.getInstance(instrumentation)
    private val other get() = fixture.account.otherDevice
    private val offline get() = context.getString(TimerNoticeR.string.timer_action_offline)

    @Before
    fun prepare() {
        fixture.prepare()
        RunningNotifications.allow()
    }

    @After
    fun cleanup() {
        try {
            TimerSurfaces.closeAlarms()
            AirplaneMode.set(false, fixture.account.client)
            val left = other.timerState()
            if (left.pomodoro != null) postTimer("pomodoro", "end", revision = left.revision)
            if (left.pause?.paused == true) postTimer("timer", "discard", revision = left.revision)
            // Read it at once rather than wait for the stream to reconnect after airplane mode.
            runBlocking { app.timerActions.read() }
            PomodoroRingObservation.await("the ringing service ended", 15_000) { !it.serviceRunning }
        } finally {
            fixture.cleanup()
        }
    }

    /**
     * Pause offline on the Timer page and the running notification, then Resume and Discard of a
     * chain the other device paused, on the Timer page, the running notification and the widget.
     */
    @Test
    fun pauseResumeAndDiscardFailOfflineOnThePageTheNotificationAndTheWidget() {
        val entry = otherStarts("Offline chain")
        fixture.refresh()
        var pausedOffline: Snapshot? = null
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.awaitTimerPage()
            app.awaitControls<TimerControls.Running>(
                "the other device's entry",
            ) { it.entry.id.value == entry && it.pausable }
            AirplaneMode.set(true, fixture.account.client)
            val running = snapshot()

            tapOnTheTimerPage(R.string.timer_pause_spoken)
            awaitNotice()
            assertUnchanged("Pause on the Timer page", running)
            toast(
                "Pause on the notification",
            ) {
                TimerSurfaces.runningNotification(
                    ongoing = true,
                ).action(NotificationR.string.notification_pause).actionIntent.send()
            }
            assertUnchanged("Pause on the notification", running)
            assertEquals(entry, (shown() as TimerControls.Running).entry.id.value)

            // The other device pauses; the phone learns of it once it is back online.
            AirplaneMode.set(false, fixture.account.client)
            val pausedThere = postTimer("timer", "pause")
            app.awaitControls<TimerControls.Paused>(
                "the other device's Pause",
            ) { it.target.revision == pausedThere.revision }
            AirplaneMode.set(true, fixture.account.client)
            val paused = snapshot()
            pausedOffline = paused

            tapOnTheTimerPage(R.string.timer_resume_spoken)
            awaitNotice()
            assertUnchanged("Resume on the Timer page", paused)
            tapOnTheTimerPage(R.string.timer_stop_spoken)
            awaitNotice()
            assertUnchanged("Stop while paused on the Timer page", paused)
            toast(
                "Resume on the notification",
            ) {
                TimerSurfaces.runningNotification(
                    ongoing = false,
                ).action(NotificationR.string.notification_resume).actionIntent.send()
            }
            assertUnchanged("Resume on the notification", paused)
            toast(
                "Stop while paused on the notification",
            ) { TimerSurfaces.runningNotification(ongoing = false).stopAction().actionIntent.send() }
            assertUnchanged("Stop while paused on the notification", paused)
        }

        val paused = checkNotNull(pausedOffline)
        NativeWidget().use { widget ->
            widget.awaitDescription(context.getString(WidgetR.string.widget_resume_description))
            toast("Resume on the widget") { widget.click(context.getString(WidgetR.string.widget_resume_description)) }
            assertUnchanged("Resume on the widget", paused)
            toast(
                "Stop while paused on the widget",
            ) { widget.click(context.getString(WidgetR.string.widget_stop_description)) }
            assertUnchanged("Stop while paused on the widget", paused)
            widget.awaitDescription(context.getString(WidgetR.string.widget_resume_description))
        }

        AirplaneMode.set(false, fixture.account.client)
        val server = other.timerState()
        assertEquals("no action reached the server", paused.state?.revision, server.revision)
        assertTrue("the chain is still paused there", server.pause?.paused == true)
    }

    /**
     * Stop of a running clone is the ordinary Stop: offline it changes the phone at once and
     * queues a v9 stop, and once sent the server ends the chain. Plain Start and Stop offline do
     * the same.
     */
    @Test
    fun aClonesStopAndPlainStartAndStopChangeThePhoneAtOnceAndGoThroughTheQueue() {
        val first = otherStarts("Chain to stop")
        fixture.refresh()
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.awaitTimerPage()
            app.awaitControls<TimerControls.Running>(
                "the other device's entry",
            ) { it.entry.id.value == first && it.pausable }
            tapOnTheTimerPage(R.string.timer_pause_spoken)
            val paused = app.awaitControls<TimerControls.Paused>("the phone's Pause")
            val resumed = postTimer("timer", "resume", revision = other.timerState().revision)
            val clone = checkNotNull(resumed.pause?.cloneEntryId)
            app.awaitControls<TimerControls.Running>(
                "the clone",
            ) { it.entry.id.value == clone && it.accumulatedSeconds == paused.seconds }
            assertEquals(0, unsent())

            AirplaneMode.set(true, fixture.account.client)
            tapOnTheTimerPage(R.string.timer_stop_spoken)
            app.awaitControls<TimerControls.Idle>("the clone's Stop, at once", timeoutMs = AT_ONCE_MS)
            assertEquals("the Stop waits in the queue", 1, unsent())
            val heldClone = (held()?.pause as? PauseChain.Resumed)?.cloneEntryId
            assertEquals("the server has not heard of it", clone, heldClone?.value)
            assertNoNotice()

            // Only the queue sends: the tap sent nothing, as the phone was offline. Its v9 stop
            // stops the clone, and the server ends the chain with it.
            AirplaneMode.set(false, fixture.account.client)
            fixture.drain()
            val server = other.timerState()
            assertNull("the server ended the chain", server.pause)
            assertNull("the clone no longer runs there", server.runningEntry)
            assertEquals(TimerControls.Idle, shown())

            AirplaneMode.set(true, fixture.account.client)
            tapOnTheTimerPage(TimerR.string.timer_start_spoken)
            val started = app.awaitControls<TimerControls.Running>("Start, at once", timeoutMs = AT_ONCE_MS)
            assertEquals(1, unsent())
            assertFalse("a local entry is no clone", started.entry.id.value == clone)
            tapOnTheTimerPage(R.string.timer_stop_spoken)
            app.awaitControls<TimerControls.Idle>("Stop, at once", timeoutMs = AT_ONCE_MS)
            assertEquals(2, unsent())
            assertNoNotice()
            AirplaneMode.set(false, fixture.account.client)
            fixture.drain()
            assertNull("the offline Stop reached the server", other.timerState().runningEntry)
        }
    }

    /** What the offline actions must leave as it is: the held state, its clock aside, and the queue. */
    private data class Snapshot(val state: HeldTimerState?, val unsent: Int)

    private fun snapshot() = Snapshot(held()?.withoutClock(), unsent())

    private fun assertUnchanged(what: String, before: Snapshot) {
        assertEquals("$what: the phone holds the same timer", before.state, held()?.withoutClock())
        assertEquals("$what: nothing was queued", before.unsent, unsent())
    }

    private fun HeldTimerState.withoutClock() = copy(serverTime = Instant.EPOCH, receivedAt = Instant.EPOCH)

    private fun held(): HeldTimerState? = app.heldTimerState

    private fun shown(): TimerControls = runBlocking { app.timerControls.first() }

    private fun unsent(): Int = runBlocking { app.changes.unsentCount.first() }

    /** The other device starts [description] ten minutes ago. Returns its id. */
    private fun otherStarts(description: String): Long {
        val workspace = fixture.account.workspaceId
        return runBlocking {
            other.send(
                HttpMethod.POST,
                other.server.api("workspaces", "$workspace", "time_entries"),
                buildJsonObject {
                    put("workspace_id", workspace)
                    put("created_with", "tokkl-android tests, another device")
                    put("description", description)
                    put("start", Instant.now().minusSeconds(600).truncatedTo(ChronoUnit.SECONDS).toString())
                    put("duration", -1)
                },
                JsonObject.serializer(),
            )
        }.orFail("POST a running entry").getValue("id").jsonPrimitive.long
    }

    private fun tapOnTheTimerPage(spoken: Int) {
        val button = hasContentDescription(context.getString(spoken)) and hasClickAction()
        compose.waitUntil(
            "the Timer page offers ${context.getString(spoken)}",
            5_000,
        ) { compose.onAllNodes(button).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(button).performClick()
    }

    /** Waits until the Timer page's notice says the phone is offline, then until it has gone. */
    private fun awaitNotice() {
        compose.waitUntil(
            "the offline notice shows",
            10_000,
        ) { compose.onAllNodesWithText(offline).fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(
            "the offline notice goes",
            15_000,
        ) { compose.onAllNodesWithText(offline).fetchSemanticsNodes().isEmpty() }
    }

    private fun assertNoNotice() {
        compose.waitForIdle()
        assertTrue("an ordinary Stop says nothing", compose.onAllNodesWithText(offline).fetchSemanticsNodes().isEmpty())
    }

    private fun toast(what: String, action: () -> Unit) {
        try {
            TimerActionToasts.await(TimerNoticeR.string.timer_action_offline, action)
        } catch (e: AssertionError) {
            throw AssertionError("$what: ${e.message}", e)
        }
    }

    /** A timer action from the other device, which must succeed. */
    private fun postTimer(vararg path: String, revision: Long? = null): TimerState = runBlocking {
        other.send(
            HttpMethod.POST,
            other.server.app(*path),
            buildJsonObject { if (revision != null) put("revision", revision) },
            TimerState.serializer(),
        )
    }
        .orFail("POST /api/app/${path.joinToString("/")}")

    private fun com.github.e0ipso.tokkl.api.TogglApiClient.timerState(): TimerState =
        runBlocking { get(server.app("timer"), TimerState.serializer()) }.orFail("GET /api/app/timer")

    private companion object {
        /** A Start or Stop shows on the phone without waiting for any network. */
        const val AT_ONCE_MS = 1_000L
    }
}
