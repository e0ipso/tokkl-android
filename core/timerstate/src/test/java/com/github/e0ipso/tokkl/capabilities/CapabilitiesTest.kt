package com.github.e0ipso.tokkl.capabilities

import com.github.e0ipso.tokkl.api.ApiCredentials
import com.github.e0ipso.tokkl.api.InMemoryServerTrust
import com.github.e0ipso.tokkl.api.Me
import com.github.e0ipso.tokkl.api.ServerUrl
import com.github.e0ipso.tokkl.api.TestApi
import com.github.e0ipso.tokkl.api.TokklApi
import com.github.e0ipso.tokkl.cache.CurrentEntryCache
import com.github.e0ipso.tokkl.cache.RunningCheckStart
import com.github.e0ipso.tokkl.cache.RunningCheckWrites
import com.github.e0ipso.tokkl.model.Capabilities
import com.github.e0ipso.tokkl.model.EntryWithSendState
import com.github.e0ipso.tokkl.model.TimeEntry
import com.github.e0ipso.tokkl.storage.InMemoryValueStore
import com.github.e0ipso.tokkl.storage.ValueStore
import com.github.e0ipso.tokkl.timerstate.TimerStateSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.Clock

/** The capability flags from `/me`, the trash probe and the timer state probe, against a MockWebServer. */
class CapabilitiesTest {

    private val testApi = TestApi(null)

    private val server = MockWebServer()
    private lateinit var client: TokklApi
    private val answers = mutableMapOf<String, MockResponse>()
    private val saved = mutableListOf<Capabilities>()
    private val timerStates = TimerStateSource(
        initial = null,
        store = {},
        cache = EmptyCache,
        clock = Clock.systemUTC(),
        runningEnded = {},
        sentAfter = { emptySet() },
    )

    @Before
    fun setUp() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                answers[request.url.encodedPath] ?: MockResponse.Builder().code(404).body("\"Not found\"").build()
        }
        server.start()
        val configured = ServerUrl.parse(server.url("/").toString())!!
        testApi.stored = configured
        testApi.trust = InMemoryServerTrust(configured)
        client = testApi.api(configured, ApiCredentials.ApiToken("tok-123"))
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun timeResolutionIsFalseWhenMeLacksTimeResolutionMinutes() = runTest {
        answers[TRASH] = json("[]")

        val capabilities = source().refresh(client, me(TOGGL_ME))

        assertFalse(capabilities.timeResolution)
    }

    /** Tokkl 2.8.0 sends the resolution in `/me/preferences` only, so the flag follows the stored one. */
    @Test
    fun timeResolutionFollowsTheStoredResolutionWhenMeLacksIt() = runTest {
        answers[TRASH] = json("[]")
        val tokkl28 = me("""{"id":1,"timezone":"UTC","beginning_of_week":1,"role":"user"}""")

        assertTrue(source().refresh(client, tokkl28, timeResolutionMinutes = 15.0).timeResolution)
        assertFalse(source().refresh(client, tokkl28, timeResolutionMinutes = null).timeResolution)
    }

    @Test
    fun favoritesAreFalseWhenMeLacksRole() = runTest {
        answers[TRASH] = json("[]")

        val capabilities = source().refresh(
            client,
            me("""{"id":1,"timezone":"UTC","beginning_of_week":1,"time_resolution_minutes":5}"""),
        )

        assertFalse(capabilities.favorites)
        assertFalse("Toggl Track's Reports API v3 has no exclude fields", capabilities.negatedFilters)
        assertEquals("Toggl Track has no summary CSV route", false, capabilities.summaryCsv)
        assertEquals("Toggl Track has no detailed CSV route", false, capabilities.detailedCsv)
        assertFalse("Toggl Track answers 404 to /api/app/timer", capabilities.timerState)
        assertEquals("Toggl Track has no no-time entries", false, capabilities.allDay)
        assertTrue(capabilities.timeResolution)
    }

    /** A Tokkl before 1.11.0 sent an entry without `all_day`, so later refreshes keep it off. */
    @Test
    fun aRecordedMissingAllDayStaysOffAcrossRefreshes() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)
        val source = source(initial = ALL.copy(allDay = false))

        assertEquals(false, source.refresh(client, me(TOKKL_ME)).allDay)
        assertEquals(false, source.refresh(client, me(TOKKL_ME)).allDay)
    }

    @Test
    fun aMissingAllDayTurnsTheFlagOffAndStoresItOnce() = runTest {
        val source = source(initial = ALL)

        source.allDayMissing()
        source.allDayMissing()

        val expected = ALL.copy(allDay = false)
        assertEquals(expected, source.state.value)
        assertEquals("one write", listOf(expected), saved)
    }

    /** Before the first refresh, or after a sign-out, nothing is offered and nothing is written. */
    @Test
    fun aMissingAllDayWritesNothingWhenTheFlagIsNotOn() = runTest {
        val source = source()

        source.allDayMissing()

        assertEquals(Capabilities.NONE, source.state.value)
        assertTrue("nothing was written", saved.isEmpty())
    }

    @Test
    fun allFlagsAreTrueOnTokkl() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)

        val capabilities = source().refresh(client, me(TOKKL_ME))

        assertEquals(ALL, capabilities)
        assertEquals("the flags are stored", listOf(ALL), saved)
    }

    @Test
    fun trashAndRestoreAreFalseWhenTheTrashAnswers404() = runTest {
        val capabilities = source(initial = ALL).refresh(client, me(TOKKL_ME))

        assertFalse(capabilities.trash)
        assertFalse(capabilities.restore)
        assertEquals(listOf(ALL.copy(trash = false, restore = false, timerState = false)), saved)
    }

    /** Such as a proxy's HTML page in front of a server without the trash. */
    @Test
    fun aTrashAnswerThatIsNotAListHidesTrashAndRestore() = runTest {
        answers[TRASH] = MockResponse.Builder().code(
            200,
        ).addHeader("Content-Type", "text/html").body("<html></html>").build()

        val capabilities = source(initial = ALL).refresh(client, me(TOKKL_ME))

        assertFalse(capabilities.trash)
        assertFalse(capabilities.restore)
    }

    @Test
    fun aProbeWithoutAClearAnswerKeepsTheTrashFlags() = runTest {
        answers[TRASH] = MockResponse.Builder().code(503).build()
        answers[TIMER] = json(TIMER_STATE)

        val capabilities = source(initial = ALL).refresh(client, me(TOKKL_ME))

        assertEquals(ALL, capabilities)
        assertEquals("nothing changed, so nothing was written", emptyList<Capabilities>(), saved)
    }

    /** The probe never makes up an entry id to try the restore endpoint. */
    @Test
    fun theOnlyProbesAreOneGetOfTheTrashAndOneOfTheTimer() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)

        source().refresh(client, me(TOKKL_ME))

        assertEquals("no second timer read to seed the holder, and no /me", 2, server.requestCount)
        val requests = listOf(server.takeRequest(), server.takeRequest())
        assertEquals(listOf("GET", "GET"), requests.map { it.method })
        assertEquals(listOf(TRASH, TIMER), requests.map { it.url.encodedPath })
    }

    @Test
    fun aFailedWriteKeepsTheNewFlagsAndTheNextRefreshWritesAgain() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)
        var failWrites = true
        val source = CapabilitiesSource(
            InMemoryValueStore<Capabilities>(null) {
                if (failWrites) throw IOException("disk full")
                saved += it
            },
            CoroutineScope(Dispatchers.Unconfined),
            Dispatchers.Unconfined,
        )

        assertEquals(ALL, source.refresh(client, me(TOKKL_ME)))
        assertEquals(ALL, source.state.value)
        failWrites = false
        source.refresh(client, me(TOKKL_ME))

        assertEquals(listOf(ALL), saved)
    }

    /** The trash page's own 404 hides the trash and restore, and stores that, as the probe would. */
    @Test
    fun aMissingTrashTurnsTrashAndRestoreOffAndStoresThem() = runTest {
        val source = source(initial = ALL)

        source.trashMissing()

        val expected = ALL.copy(trash = false, restore = false)
        assertEquals(expected, source.state.value)
        assertEquals(listOf(expected), saved)
    }

    @Test
    fun aMissingTrashWritesNothingWhenTheFlagsAlreadySaySo() = runTest {
        val source = source()

        source.trashMissing()

        assertEquals(Capabilities.NONE, source.state.value)
        assertTrue("nothing was written", saved.isEmpty())
    }

    @Test
    fun aTimerStateMeansPresentAndSeedsTheHolderFromTheSameRequest() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)

        val capabilities = source().refresh(client, me(TOKKL_ME))

        assertTrue(capabilities.timerState)
        assertEquals(3L, timerStates.state.value?.revision)
        assertEquals(1, server.requests().count { it == TIMER })
    }

    @Test
    fun aMissingTimerRouteMeansAbsentAndTurnsAPresentFlagOff() = runTest {
        answers[TRASH] = json("[]")

        val capabilities = source(initial = ALL).refresh(client, me(TOKKL_ME))

        assertFalse(capabilities.timerState)
        assertTrue("the other flags stay on", capabilities.trash && capabilities.favorites)
        assertNull(timerStates.state.value)
    }

    /** Such as a proxy's page in front of a server without the timer API. */
    @Test
    fun aSuccessfulAnswerThatIsNotATimerStateMeansAbsent() = runTest {
        answers[TRASH] = json("[]")
        val bodies = listOf(
            """["x"]""",
            """{"revision":3}""",
            TIMER_STATE.replace("2026-10-28T08:13:05.120Z", "yesterday"),
        )
        for (body in bodies) {
            answers[TIMER] = json(body)

            assertFalse(body, source(initial = ALL).refresh(client, me(TOKKL_ME)).timerState)
        }
        answers[TIMER] = MockResponse.Builder().code(
            200,
        ).addHeader("Content-Type", "text/html").body("<html></html>").build()
        assertFalse(source(initial = ALL).refresh(client, me(TOKKL_ME)).timerState)
        assertNull("none of them seeded the holder", timerStates.state.value)
    }

    @Test
    fun anAnswerWithoutAClearVerdictKeepsTheFlagAndSeedsNothing() = runTest {
        answers[TRASH] = json("[]")
        for (status in listOf(403, 429, 500, 503)) {
            answers[TIMER] = MockResponse.Builder().code(status).build()

            assertTrue("status $status", source(initial = ALL).refresh(client, me(TOKKL_ME)).timerState)
            assertFalse("status $status", source().refresh(client, me(TOKKL_ME)).timerState)
        }
        assertNull(timerStates.state.value)
    }

    @Test
    fun anUnreachableServerKeepsAPresentFlagForAnOfflinePhone() = runTest {
        val unreachable = ServerUrl.parse("http://127.0.0.1:1/")!!
        testApi.trust = InMemoryServerTrust(unreachable)
        val offline = testApi.api(unreachable, ApiCredentials.ApiToken("tok-123"))

        assertTrue(source(initial = ALL).refresh(offline, me(TOKKL_ME)).timerState)
    }

    @Test
    fun theFlagIsStoredWithTheOthersAndSurvivesARestart() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)
        source().refresh(client, me(TOKKL_ME))
        assertTrue(saved.single().timerState)

        // A new process starts from the stored flags and hears nothing clear from the server.
        answers[TIMER] = MockResponse.Builder().code(503).build()
        val restarted = source(initial = saved.single())
        assertTrue(restarted.state.value.timerState)
        assertTrue(restarted.refresh(client, me(TOKKL_ME)).timerState)
    }

    @Test
    fun signOutForgetsTheFlagAndALateRefreshOfTheOldAccountSeedsNothing() = runTest {
        answers[TRASH] = json("[]")
        answers[TIMER] = json(TIMER_STATE)
        val capabilities = source(initial = ALL)

        capabilities.forget()
        assertEquals(Capabilities.NONE, capabilities.state.value)
        assertFalse(capabilities.state.value.timerState)

        timerStates.retire()
        capabilities.refresh(client, me(TOKKL_ME))
        assertNull("a retired holder takes no state", timerStates.state.value)
    }

    /** A receiver at process start asks before the flags have loaded: it gets the stored ones. */
    @Test
    fun aReaderBeforeTheLoadEndsGetsTheStoredFlags() = runTest {
        val disk = CompletableDeferred<Capabilities>()
        val loading = CapabilitiesSource(
            object : ValueStore<Capabilities> {
                override suspend fun load(): Capabilities = disk.await()

                override suspend fun save(value: Capabilities) = Unit
            },
            CoroutineScope(Dispatchers.Unconfined),
            Dispatchers.Unconfined,
        )
        val timerApi = async(Dispatchers.Unconfined) { loading.offersTimerApi() }
        assertFalse("still loading", timerApi.isCompleted)
        assertEquals(Capabilities.NONE, loading.state.value)

        disk.complete(ALL)

        assertTrue(timerApi.await())
        assertEquals(ALL, loading.state.value)
    }

    /** A refresh whose stored resolution is [timeResolutionMinutes], `/me`'s own unless a test says otherwise. */
    private fun CapabilitiesSource.refresh(
        api: TokklApi,
        me: Me,
        timeResolutionMinutes: Double? = me.timeResolutionMinutes,
    ) = runBlocking { refresh(api, me, timeResolutionMinutes, timerStates) }

    private fun MockWebServer.requests(): List<String> = List(requestCount) { takeRequest().url.encodedPath }

    private fun source(initial: Capabilities? = null) = CapabilitiesSource(
        InMemoryValueStore(initial) { saved += it },
        CoroutineScope(Dispatchers.Unconfined),
        Dispatchers.Unconfined,
    )

    private fun me(body: String): Me = Json { ignoreUnknownKeys = true }.decodeFromString(Me.serializer(), body)

    private fun json(body: String) = MockResponse.Builder()
        .code(200)
        .addHeader("Content-Type", "application/json")
        .body(body)
        .build()

    private companion object {
        const val TRASH = "/api/app/trash"
        const val TIMER = "/api/app/timer"
        const val TIMER_STATE =
            """{"revision":3,"server_time":"2026-10-28T08:13:05.120Z","running_entry":null,"pause":null,"pomodoro":null,"discarded_pomodoro":null}"""
        const val TOKKL_ME = """{"id":1,"timezone":"UTC","beginning_of_week":1""" +
            ""","role":"user","time_resolution_minutes":5}"""
        const val TOGGL_ME = """{"id":1,"timezone":"UTC","beginning_of_week":1}"""
        val ALL = Capabilities(
            trash = true,
            restore = true,
            favorites = true,
            timeResolution = true,
            negatedFilters = true,
            summaryCsv = true,
            detailedCsv = true,
            timerState = true,
            allDay = true,
        )
    }

    /** No running entry in the cache, which is all these timer states carry. */
    private object EmptyCache : CurrentEntryCache {
        override fun latestRunning(): EntryWithSendState? = null

        override fun runningCheckStart() = RunningCheckStart(emptyList())

        override fun checkedRunning(before: RunningCheckStart, server: TimeEntry?): RunningCheckWrites? = null
    }
}
