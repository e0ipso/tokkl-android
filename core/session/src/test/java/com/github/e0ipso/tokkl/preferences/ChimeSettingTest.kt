package com.github.e0ipso.tokkl.preferences

import com.github.e0ipso.tokkl.api.ApiCredentials
import com.github.e0ipso.tokkl.api.InMemoryServerTrust
import com.github.e0ipso.tokkl.api.ServerUrl
import com.github.e0ipso.tokkl.api.TestApi
import com.github.e0ipso.tokkl.api.TokklApi
import com.github.e0ipso.tokkl.api.mePreferences
import com.github.e0ipso.tokkl.session.CurrentAccount
import com.github.e0ipso.tokkl.storage.InMemoryValueStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

class ChimeSettingTest {

    private val testApi = TestApi(null)
    private val server = MockWebServer()
    private val saved = mutableListOf<StoredChimePreferences>()
    private lateinit var client: TokklApi

    @Before fun setUp() {
        server.start()
        val url = ServerUrl.parse(server.url("/").toString())!!
        testApi.stored = url
        testApi.trust = InMemoryServerTrust(url)
        client = testApi.api(url, ApiCredentials.ApiToken("test"))
    }

    @After fun cleanUp() {
        server.close()
        testApi.stored = null
        testApi.trust = InMemoryServerTrust()
    }
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    private val account = CurrentAccount(scope)

    private fun setting(initial: StoredChimePreferences? = null) = ChimeSetting(
        InMemoryValueStore(initial) { saved += it },
        { client },
        account,
        scope,
        Dispatchers.Unconfined,
    )
    private fun prefs(body: String = """{"running_timer_chime_enabled":true,"running_timer_chime_minutes":30}""") =
        mePreferences(body)

    @Test fun readsBothExactKeysAndPostsOnlyThem() = runTest {
        val setting = setting()
        setting.refreshed(prefs(), true)
        assertEquals(ChimePreferences(true, 30), setting.state.value)
        server.enqueue(MockResponse.Builder().code(200).body("{}").build())
        setting.change(ChimePreferences(false, 45))
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v9/me/preferences", request.target)
        assertEquals(
            """{"running_timer_chime_enabled":false,"running_timer_chime_minutes":45}""",
            request.body!!.utf8(),
        )
        assertFalse(saved.last().unsent)
    }

    @Test fun serversWithoutBothKeysKeepDefaultsAndChangesOnThePhone() = runTest {
        val bodies = listOf("{}", """{"running_timer_chime_enabled":false}""", """{"running_timer_chime_minutes":30}""")
        for (body in bodies) {
            for (tokkl in listOf(true, false)) {
                val setting = setting()
                setting.refreshed(prefs(body), tokkl)
                assertEquals(ChimePreferences(enabled = true, minutes = 15), setting.state.value)
                setting.change(ChimePreferences(false, 10))
                setting.refreshed(prefs(body), tokkl)
                assertEquals(ChimePreferences(false, 10), setting.state.value)
                assertFalse(saved.last().shared)
            }
        }
        assertEquals(0, server.requestCount)
    }

    @Test fun rangesRejectMalformedServerValuesAndClampLocalValues() = runTest {
        for (minutes in listOf("4", "121", "15.5", "null", "true", "\"30\"", "{}")) {
            assertEquals(
                ChimePreferences(),
                prefs("""{"running_timer_chime_enabled":"false","running_timer_chime_minutes":$minutes}""")
                    .chimePreferences(),
            )
        }
        assertEquals(ChimePreferences(), prefs("{}").chimePreferences())
        val setting = setting()
        setting.change(ChimePreferences(minutes = 4))
        assertEquals(5, setting.state.value.minutes)
        setting.change(ChimePreferences(minutes = 121))
        assertEquals(120, setting.state.value.minutes)
        assertEquals(0, server.requestCount)
    }
}
