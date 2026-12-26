@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)

package com.nuvio.tv.ui.screens.settings

import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** How the remote moves between settings rows and their "Applies to" buttons. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class ChoiceLineProbeTest {

    /** The test screen lives in a plain activity, which unit tests have to declare themselves. */
    @get:Rule(order = 0)
    val activity = object : ExternalResource() {
        override fun before() {
            val app = RuntimeEnvironment.getApplication()
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app.packageName, ComponentActivity::class.java.name))
        }
    }

    @get:Rule(order = 1)
    val compose = createComposeRule()

    private val start = FocusRequester()
    private var sliderChanges = 0

    /** A toggle, a slider, a greyed row, a row with no button, and another toggle. */
    private fun show(direction: LayoutDirection = LayoutDirection.Ltr) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Column(Modifier.width(600.dp)) {
                    line("first", Modifier.focusRequester(start))
                    line("slider", slider = true)
                    line("greyed", greyed = true)
                    Box(Modifier.fillMaxWidth().height(62.dp).testTag("plain").focusable())
                    line("last")
                }
            }
        }
        compose.runOnIdle { start.requestFocus() }
        focused("first")
    }

    @androidx.compose.runtime.Composable
    private fun line(name: String, modifier: Modifier = Modifier, slider: Boolean = false, greyed: Boolean = false) {
        ChoiceLine(
            gap = 8.dp,
            button = if (greyed) null else { buttonModifier ->
                Box(buttonModifier.size(90.dp, 62.dp).testTag("$name button").focusable())
            },
        ) {
            val toButton = LocalChoiceButtonJump.current
            var row = modifier.fillMaxWidth().height(62.dp).testTag(name)
            if (slider) row = row.onKeyEvent { event ->
                when {
                    event.key == Key.DirectionLeft || event.key == Key.DirectionRight -> {
                        if (event.type == KeyEventType.KeyDown) sliderChanges++
                        true
                    }
                    event.key == Key.DirectionCenter -> {
                        if (event.type == KeyEventType.KeyUp) toButton?.invoke()
                        true
                    }
                    else -> false
                }
            }
            Box(if (greyed) row else row.focusable())
        }
    }

    private fun press(key: Key) {
        compose.onRoot().performKeyInput { pressKey(key) }
        compose.waitForIdle()
    }

    private fun focused(tag: String) {
        compose.onNodeWithTag(tag).assertIsFocused()
    }

    private val log = mutableListOf<String>()

    @androidx.compose.runtime.Composable
    private fun probe(open: Boolean, group: Boolean) {
        val held = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
        var outer = Modifier.onFocusChanged { log.add("line active=${it.isFocused} has=${it.hasFocus}"); held.value = it.hasFocus }
        if (group) outer = outer.focusGroup()
        androidx.compose.foundation.layout.Row(outer) {
            Box(Modifier.weight(1f).height(62.dp).focusRequester(start).testTag("row").focusable())
            Box(
                Modifier.focusProperties { val can = open || held.value; log.add("ask=$can"); canFocus = can }
                    .size(90.dp, 62.dp).testTag("button").focusable()
            )
        }
    }

    private fun tryProbe(open: Boolean, group: Boolean) {
        compose.setContent { Column(Modifier.width(300.dp)) { probe(open, group) } }
        compose.runOnIdle { start.requestFocus() }
        compose.waitForIdle()
        log.add("-- right")
        press(Key.DirectionRight)
        val on = runCatching { focused("button") }.isSuccess
        org.junit.Assert.assertTrue("button=$on " + log.joinToString("; ").take(700), false)
    }

    @Test fun `probe plain`() = tryProbe(open = false, group = false)

    @Test fun `probe always open`() = tryProbe(open = true, group = false)

    @Test fun `probe group`() = tryProbe(open = false, group = true)
}
