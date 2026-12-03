package com.github.e0ipso.tokkl

import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.github.e0ipso.tokkl.navigation.topLevelPages
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.concurrent.thread
import com.github.e0ipso.tokkl.core.ui.R as UiR
import com.github.e0ipso.tokkl.feature.timer.R as TimerR

/**
 * Waits until a node with [text] exists. The first screen appears only after
 * the app has read the stored session off the main thread, which the compose
 * rule's idle check does not wait for. Cold starts and recreation can temporarily leave
 * no Compose root, which these wait predicates treat as not ready.
 */
fun ComposeTestRule.awaitText(text: String, timeoutMillis: Long = START_TIMEOUT_MS) {
    waitUntil(
        "\"$text\" shows",
        timeoutMillis,
    ) { onAllNodesWithText(text).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
}

/**
 * Waits until the Timer page shows, the first page of a signed-in session: the bottom bar marks
 * its Timer item as selected.
 */
fun ComposeTestRule.awaitTimerPage(timeoutMillis: Long = START_TIMEOUT_MS) {
    val timer = InstrumentationRegistry.getInstrumentation().targetContext.getString(TimerR.string.nav_timer)
    waitUntil("the Timer page shows", timeoutMillis) {
        onAllNodes(hasText(timer) and isSelected()).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    }
}

/**
 * Waits until the bar offers Pomodoro. It does so only once the server's refresh has found the
 * timer API, which the first Timer page does not wait for.
 */
fun ComposeTestRule.awaitPomodoroOffered(timeoutMillis: Long = START_TIMEOUT_MS) {
    waitUntil("the bar offers Pomodoro", timeoutMillis) {
        onAllNodes(
            bottomBarItem(UiR.string.pomodoro_title),
        ).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    }
}

/**
 * The bottom bar's item named [label], found by its tab role. Text and a click action alone also
 * match every cached history row whose description is that text, since each row is clickable.
 */
fun bottomBarItem(@StringRes label: Int): SemanticsMatcher {
    val text = InstrumentationRegistry.getInstrumentation().targetContext.getString(label)
    return hasText(text) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
}

/** Opens a top-level page, using More for pages that live on its sheet. */
fun ComposeTestRule.openBarPage(@StringRes label: Int, timeoutMillis: Long = START_TIMEOUT_MS) {
    if (topLevelPages.all.any { it.label == label && it.inMore }) {
        openMorePage(label, timeoutMillis)
        return
    }
    val item = bottomBarItem(label)
    waitUntil(
        "the bar item shows",
        timeoutMillis,
    ) { onAllNodes(item).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
    onNode(item).performClick()
}

/** Opens [label] through More and waits until the sheet has closed. Works with bar and rail. */
fun ComposeTestRule.openMorePage(@StringRes label: Int, timeoutMillis: Long = START_TIMEOUT_MS) {
    openBarPage(R.string.nav_more, timeoutMillis)
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    val choice = hasText(context.getString(label)) and isSelectable()
    waitUntil(
        "the More choice shows",
        timeoutMillis,
    ) { onAllNodes(choice).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
    onNode(choice).performScrollTo().performClick()
    val sheet = hasText(context.getString(R.string.nav_more)) and isHeading()
    waitUntil(
        "the More sheet closes",
        timeoutMillis,
    ) { onAllNodes(sheet).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty() }
}

/**
 * Taps [node] with a real touch once it is wholly in view and has kept still for [STILL_MS].
 * Typing opens the keyboard, and while it slides in, a scrolling screen shrinks above it frame by
 * frame. A control scrolled into view before the slide ends can then lie under the keyboard, where
 * a tap reaches nothing, or move, so a tap aimed at where it was lands beside it. A control the
 * keyboard covers is scrolled into view again.
 */
fun ComposeTestRule.tapWhenStill(node: SemanticsNodeInteraction, timeoutMillis: Long = KEYBOARD_TIMEOUT_MS) {
    node.performScrollTo()
    var bounds: Rect? = null
    var since = SystemClock.uptimeMillis()
    waitUntil("the control is in view and keeps still", timeoutMillis) {
        val semantics = node.fetchSemanticsNode()
        val now = semantics.boundsInRoot
        val wholly = now.width > 0 && now.height > 0 &&
            now.width >= semantics.size.width && now.height >= semantics.size.height
        if (!wholly) {
            node.performScrollTo()
            bounds = null
            since = SystemClock.uptimeMillis()
        } else if (now != bounds) {
            bounds = now
            since = SystemClock.uptimeMillis()
        }
        wholly && SystemClock.uptimeMillis() - since >= STILL_MS
    }
    node.performClick()
}

/**
 * Waits until the soft keyboard shows. Typing in a field asks for it, but the keyboard runs in a
 * process of its own and can slide in two seconds later, after Compose has gone idle. Until then the
 * screen keeps its full height, so a control that [tapWhenStill] finds in view and still can end up
 * under the keyboard before the tap reaches it. The test emulators show the soft keyboard even with
 * a hardware one, so it always comes.
 */
fun ComposeTestRule.awaitKeyboardShown(timeoutMillis: Long = KEYBOARD_TIMEOUT_MS) {
    val view = (onRoot().fetchSemanticsNode().root as ViewRootForTest).view
    waitUntil("the keyboard shows", timeoutMillis) {
        var shown = false
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            shown = ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        shown
    }
}

/**
 * Runs [block] on a thread of its own and fails when it has not returned after [timeoutMillis].
 * ActivityScenario's close() and onActivity() start with Instrumentation.waitForIdleSync(), which
 * has no timeout, so a main thread that never goes idle would hang the whole run instead of
 * failing one test. The thread of a block that timed out stays blocked until the test process ends.
 */
fun <T> finishWithin(what: String, timeoutMillis: Long = SCENARIO_TIMEOUT_MS, block: () -> T): T {
    val task = FutureTask(block)
    thread(isDaemon = true, name = "finish-within") { task.run() }
    return try {
        task.get(timeoutMillis, TimeUnit.MILLISECONDS)
    } catch (e: TimeoutException) {
        throw AssertionError("$what took more than $timeoutMillis ms; the app's main thread never went idle", e)
    } catch (e: ExecutionException) {
        throw e.cause ?: e
    }
}

private const val START_TIMEOUT_MS = 5_000L

private const val KEYBOARD_TIMEOUT_MS = 10_000L

/** How long a control keeps still before [tapWhenStill] taps it, longer than the keyboard takes to slide. */
private const val STILL_MS = 500L

/** ActivityScenario's own limit for an activity to reach a lifecycle state. */
private const val SCENARIO_TIMEOUT_MS = 45_000L
