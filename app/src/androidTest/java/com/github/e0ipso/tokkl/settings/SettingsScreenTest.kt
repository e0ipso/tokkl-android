package com.github.e0ipso.tokkl.settings

import android.os.Build
import android.view.KeyEvent
import androidx.annotation.StringRes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.github.e0ipso.tokkl.MainActivity
import com.github.e0ipso.tokkl.SessionRule
import com.github.e0ipso.tokkl.TokklApplication
import com.github.e0ipso.tokkl.awaitText
import com.github.e0ipso.tokkl.awaitTimerPage
import com.github.e0ipso.tokkl.components.chimeSettings
import com.github.e0ipso.tokkl.components.reminderSettings
import com.github.e0ipso.tokkl.feature.settings.R
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.preferences.ReminderPreferences
import com.github.e0ipso.tokkl.reminder.ReminderNotifier
import com.github.e0ipso.tokkl.reminder.ReminderTimer
import com.github.e0ipso.tokkl.session.Session
import com.github.e0ipso.tokkl.ui.theme.ThemeMode
import com.github.e0ipso.tokkl.ui.theme.TokklDarkColorScheme
import com.github.e0ipso.tokkl.ui.theme.TokklLightColorScheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.GlobalContext
import com.github.e0ipso.tokkl.core.ui.R as UiR
import com.github.e0ipso.tokkl.feature.signin.R as SigninR

/** The settings screen in the real activity, reached from the bottom bar. */
class SettingsScreenTest {
    @get:Rule(order = 0)
    val session = SessionRule()

    @get:Rule(order = 1)
    val themeSettings = DefaultThemeSettings()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun followsTheSystemWithTokklsPaletteByDefault() {
        composeRule.openSettings()

        mode(R.string.settings_theme_system).assertIsSelected()
        mode(R.string.settings_theme_light).assertIsNotSelected()
        mode(R.string.settings_theme_dark).assertIsNotSelected()
        wallpaperColours().assertIsDisplayed().assertIsOff()
        val activity = composeRule.activity
        assertEquals(tokklTheme(dark = systemIsDark(activity)), composeRule.shownTheme(activity))
    }

    /**
     * Every choice shows at once, in the same activity, without leaving the settings screen. Going
     * back to the system's mode waits for Android to hand it back.
     */
    @Test
    fun eachThemeModeAppliesAtOnce() {
        composeRule.openSettings()
        val activity = composeRule.activity
        val systemDark = systemIsDark(activity)
        // Each step changes the colours, whichever mode the system is in.
        val (same, opposite) = if (systemDark) ThemeMode.DARK to ThemeMode.LIGHT else ThemeMode.LIGHT to ThemeMode.DARK

        for (choice in listOf(opposite, same, opposite, ThemeMode.SYSTEM)) {
            mode(THEME_MODE_LABELS.getValue(choice)).performClick().assertIsSelected()
            composeRule.awaitNightModeFor(choice, activity, systemDark)

            assertEquals("$choice", tokklTheme(dark = choice.isDark(systemDark)), composeRule.shownTheme(activity))
            assertSame("the activity restarted for $choice", activity, composeRule.activity)
            settingsHeading().assertIsDisplayed()
        }
    }

    /** With the switch on, the chosen mode takes the wallpaper's colours instead of Tokkl's. */
    @Test
    fun wallpaperColoursReplaceTokklsPaletteUntilTurnedOff() {
        composeRule.openSettings()
        val activity = composeRule.activity
        mode(R.string.settings_theme_light).performClick()

        wallpaperColours().performClick().assertIsOn()
        val wallpaperLight = dynamicLightColorScheme(activity).background
        assertNotEquals("the wallpaper's light background is Tokkl's", TokklLightColorScheme.background, wallpaperLight)
        assertEquals("light", expectedTheme(wallpaperLight, dark = false), composeRule.shownTheme(activity))

        mode(R.string.settings_theme_dark).performClick()
        val wallpaperDark = dynamicDarkColorScheme(activity).background
        assertEquals("dark", expectedTheme(wallpaperDark, dark = true), composeRule.shownTheme(activity))

        wallpaperColours().performClick().assertIsOff()
        assertEquals("Tokkl's dark", tokklTheme(dark = true), composeRule.shownTheme(activity))
    }

    /**
     * TalkBack reads a name for each control, and each says what kind of control it is. The chime
     * can sound here, so the count does not depend on the device's notification permission.
     */
    @Test
    fun everyControlHasATalkBackLabelAndRole() = withChimeAudibility({ ChimeAudibility.AUDIBLE }) {
        composeRule.openSettings()

        val controls = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        val labels = controls.map { node ->
            listOfNotNull(
                node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" "),
                node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text },
            ).joinToString(" ")
        }
        assertTrue("a control without a label among $labels", labels.none { it.isBlank() })
        // Theme modes, wallpaper, reminder and chime switches, reminder hours, chime minutes,
        // four Pomodoro defaults, Sign out, Licences and the bar.
        assertEquals(labels.toString(), 3 + 3 + 1 + 1 + 4 + 1 + 1 + 5, controls.size)
        assertEquals(3, composeRule.onAllNodes(hasRole(Role.RadioButton)).fetchSemanticsNodes().size)
        assertEquals(3, composeRule.onAllNodes(hasRole(Role.Switch)).fetchSemanticsNodes().size)
        val signOut = signOutRow().fetchSemanticsNode().config
        assertEquals(Role.Button, signOut.getOrNull(SemanticsProperties.Role))
        assertEquals(
            listOf(string(R.string.settings_sign_out)),
            signOut.getOrNull(SemanticsProperties.Text)?.map { it.text },
        )
    }

    /**
     * With nothing in the queue, Sign out asks nothing: it goes straight to sign-in, and the
     * phone holds no session. The row is at least 48dp tall, as Licences.
     */
    @Test
    fun signOutWithAnEmptyQueueGoesStraightToSignIn() {
        composeRule.openSettings()
        composeRule.onNode(
            hasText(string(R.string.settings_account)) and isHeading(),
        ).performScrollTo().assertIsDisplayed()
        val row = signOutRow().performScrollTo()
        val height = row.getUnclippedBoundsInRoot().let { it.bottom - it.top }
        assertTrue("the Sign out row is $height tall", height >= MIN_TOUCH_TARGET - SLACK)

        row.performClick()

        composeRule.awaitText(string(SigninR.string.sign_in_title))
        assertTrue(
            "no warning without unsent changes",
            composeRule.onAllNodes(hasText(string(R.string.settings_sign_out_title))).fetchSemanticsNodes().isEmpty(),
        )
        assertFalse(Session(InstrumentationRegistry.getInstrumentation().targetContext).isSignedIn())
    }

    /**
     * About's Licences row opens the Licences screen, and the screen's Back button and the system
     * Back key each return to Settings. TalkBack reads the row as a button named Licences, and the
     * row is at least 48dp tall, the smallest touch target Android's accessibility guidance allows.
     */
    @Test
    fun licencesRowOpensLicencesAndBackReturnsToSettings() {
        composeRule.openSettings()
        val row = licencesRow().performScrollTo()
        val config = row.fetchSemanticsNode().config
        assertEquals(Role.Button, config.getOrNull(SemanticsProperties.Role))
        assertEquals(listOf(string(R.string.licences)), config.getOrNull(SemanticsProperties.Text)?.map { it.text })
        val height = row.getUnclippedBoundsInRoot().let { it.bottom - it.top }
        assertTrue("the Licences row is $height tall", height >= MIN_TOUCH_TARGET - SLACK)

        row.performClick()
        composeRule.awaitText(string(R.string.licence_anybody_title))
        composeRule.onNodeWithContentDescription(string(UiR.string.back)).performClick()
        settingsHeading().assertIsDisplayed()

        licencesRow().performScrollTo().performClick()
        composeRule.awaitText(string(R.string.licence_anybody_title))
        composeRule.waitUntil("the app window has input focus", FOCUS_TIMEOUT_MS) {
            var focused = false
            composeRule.activityRule.scenario.onActivity { focused = it.hasWindowFocus() }
            focused
        }
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        settingsHeading().assertIsDisplayed()
        licencesRow().performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reminderSwitchAndHoursValidateAndApply() {
        composeRule.openSettings()
        val app = composeRule.activity.application as TokklApplication
        try {
            val toggle = composeRule.onNode(hasText(string(R.string.reminder_enabled)) and isToggleable())
            toggle.performScrollTo().assertIsOn().performClick().assertIsOff()
            assertFalse(app.reminderSettings.state.value.enabled)
            val hours = composeRule.onNode(
                hasText(
                    composeRule.activity.resources.getQuantityString(R.plurals.reminder_after_hours, 8, 8),
                ) and hasClickAction(),
            )
            hours.performScrollTo().performClick()
            val field = composeRule.onNode(hasSetTextAction())
            for (invalid in listOf("", "0", "169", "1.5")) {
                field.performTextReplacement(invalid)
                composeRule.onNodeWithText(string(R.string.reminder_save)).assertIsNotEnabled()
            }
            field.performTextReplacement("168")
            // No Back to close the keyboard first. A key goes to whichever window has input focus,
            // and whether that is the dialog, its keyboard or neither is up to the system. On the
            // API 36 CI emulator the keyboard never opened, so Back did not close a keyboard.
            composeRule.onNodeWithText(string(R.string.reminder_save)).performClick()
            composeRule.onNodeWithText(
                composeRule.activity.resources.getQuantityString(R.plurals.reminder_after_hours, 168, 168),
            ).assertIsDisplayed()
            assertEquals(ReminderPreferences(false, 168), app.reminderSettings.state.value)
        } finally {
            runBlocking { app.reminderSettings.change(ReminderPreferences()).join() }
        }
    }

    @Test
    fun chimeSwitchAndMinutesValidateAndApply() {
        val app = composeRule.activity.application as TokklApplication
        runBlocking { app.chimeSettings.change(ChimePreferences()).join() }
        composeRule.openSettings()
        try {
            chimeSwitch().performScrollTo().assertIsOn().performClick().assertIsOff()
            assertFalse(app.chimeSettings.state.value.enabled)
            for ((from, to) in listOf(15 to 5, 5 to 120)) {
                chimeMinutesRow(from).performScrollTo().performClick()
                val field = composeRule.onNode(hasSetTextAction())
                for (invalid in listOf("4", "121")) {
                    field.performTextReplacement(invalid)
                    composeRule.onNodeWithText(string(R.string.reminder_save)).assertIsNotEnabled()
                }
                composeRule.onNodeWithText(string(R.string.chime_minutes_range)).assertIsDisplayed()
                field.performTextReplacement("$to")
                composeRule.onNodeWithText(string(R.string.reminder_save)).assertIsEnabled().performClick()
                chimeMinutesRow(to).assertIsDisplayed()
                assertEquals(ChimePreferences(false, to), app.chimeSettings.state.value)
            }
        } finally {
            runBlocking { app.chimeSettings.change(ChimePreferences()).join() }
        }
    }

    /**
     * With the chime on and the platform saying it cannot sound, a note with one fix button shows.
     * Turning the chime off hides it, and the page reads the platform again when it resumes.
     * Before Android 13 there is no permission to request, so the button opens the chime's settings.
     */
    @Test
    fun chimeNoteFollowsTheSwitchAndIsCheckedAgainOnResume() {
        var answer = ChimeAudibility.NEEDS_PERMISSION
        val permissionFix = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            R.string.chime_allow
        } else {
            R.string.chime_open_settings
        }
        val app = composeRule.activity.application as TokklApplication
        withChimeAudibility({ answer }) {
            try {
                composeRule.openSettings()
                chimeFix(permissionFix).performScrollTo().assertIsDisplayed()
                composeRule.onNodeWithText(string(R.string.chime_needs_permission)).assertIsDisplayed()

                chimeSwitch().performScrollTo().performClick().assertIsOff()
                assertNoText(R.string.chime_needs_permission)
                assertNoText(permissionFix)
                chimeSwitch().performClick().assertIsOn()

                answer = ChimeAudibility.MUTED
                resumeAgain()
                chimeFix(R.string.chime_open_settings).performScrollTo().assertIsDisplayed()
                composeRule.onNodeWithText(string(R.string.chime_muted)).assertIsDisplayed()
                assertNoText(R.string.chime_allow)

                answer = ChimeAudibility.AUDIBLE
                resumeAgain()
                assertNoText(R.string.chime_muted)
                assertNoText(R.string.chime_open_settings)
            } finally {
                runBlocking { app.chimeSettings.change(ChimePreferences()).join() }
            }
        }
    }

    /** Runs [block] while the page reads [answer] as the chime's audibility, then restores the platform's. */
    private fun withChimeAudibility(answer: () -> ChimeAudibility, block: () -> Unit) {
        val koin = GlobalContext.get()
        val original = koin.get<ChimeAudibilityCheck>()
        koin.declare<ChimeAudibilityCheck>(ChimeAudibilityCheck { answer() }, allowOverride = true)
        try {
            block()
        } finally {
            koin.declare(original, allowOverride = true)
        }
    }

    @Test
    fun tappingTheReminderOpensTimerFromSettings() {
        composeRule.openSettings()
        val original = composeRule.activity
        val notification = ReminderNotifier(original).build(ReminderTimer(1, 1, 1), pausable = false)
        notification.contentIntent.send()
        composeRule.awaitTimerPage()
        assertSame("the tap reuses the existing activity", original, composeRule.activity)
    }

    private fun chimeSwitch(): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(R.string.chime_enabled)) and isToggleable())

    private fun chimeMinutesRow(minutes: Int): SemanticsNodeInteraction = composeRule.onNode(
        hasText(composeRule.activity.resources.getQuantityString(R.plurals.chime_every_minutes, minutes, minutes)) and
            hasClickAction(),
    )

    private fun chimeFix(@StringRes label: Int): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(label)) and hasClickAction())

    private fun assertNoText(@StringRes text: Int) {
        composeRule.waitForIdle()
        assertTrue(
            "${string(text)} still shows",
            composeRule.onAllNodes(hasText(string(text))).fetchSemanticsNodes().isEmpty(),
        )
    }

    /** Pauses and resumes the activity, as a trip to system settings and back does. */
    private fun resumeAgain() {
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.waitForIdle()
    }

    private fun mode(@StringRes label: Int): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(label)) and isSelectable())

    private fun wallpaperColours(): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(R.string.settings_dynamic_colour)) and isToggleable())

    private fun settingsHeading(): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(R.string.settings)) and isHeading())

    private fun licencesRow(): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(R.string.licences)) and hasClickAction())

    private fun signOutRow(): SemanticsNodeInteraction =
        composeRule.onNode(hasText(string(R.string.settings_sign_out)) and hasClickAction())

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    private fun tokklTheme(dark: Boolean): ShownTheme =
        expectedTheme(if (dark) TokklDarkColorScheme.background else TokklLightColorScheme.background, dark)

    private companion object {
        const val FOCUS_TIMEOUT_MS = 5_000L

        val MIN_TOUCH_TARGET = 48.dp

        /** Less than a pixel, for bounds that touch after rounding. */
        val SLACK = 0.5.dp
    }
}
