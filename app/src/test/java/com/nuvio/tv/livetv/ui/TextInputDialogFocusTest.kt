@file:OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)

package com.nuvio.tv.livetv.ui

import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Where the highlight goes in a pop-up with a text box. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class TextInputDialogFocusTest {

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

    private var dismissed = 0

    private fun show() {
        compose.setContent {
            TextInputDialog(title = "Title", initial = "", hint = "Hint", confirmLabel = "Save", onDismiss = { dismissed++ }, onConfirm = {})
        }
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        assertEquals("on opening", "box", focused())
    }

    private fun box() = compose.onNode(hasSetTextAction())

    private fun focused(): String {
        compose.waitForIdle()
        fun has(node: SemanticsNodeInteraction) = runCatching { node.assert(isFocused()) }.isSuccess
        return when {
            has(box()) -> "box"
            has(compose.onNodeWithText("Save")) -> "Save"
            has(compose.onNodeWithText("Cancel")) -> "Cancel"
            else -> "nothing"
        }
    }

    private fun SemanticsNodeInteraction.assert(matcher: androidx.compose.ui.test.SemanticsMatcher) =
        fetchSemanticsNode().let { check(matcher.matches(it)) }

    @Test
    fun `down goes from the box to the confirm button`() {
        show()
        box().performKeyInput { pressKey(Key.DirectionDown) }
        assertEquals("Save", focused())
    }

    /** What the pop-up gets when the keyboard closes on Back and passes the press on. */
    @Test
    fun `back from the box never lands on cancel`() {
        show()
        box().performKeyInput { pressKey(Key.Back) }
        val after = focused()
        assertEquals("after Back ($after, closed $dismissed times)", true, after == "box" || after == "Save")
    }

    /** Whatever the TV does when its keyboard closes, the highlight can't be put on Cancel from the box. */
    @Test
    fun `cancel cannot take the highlight from the box`() {
        show()
        compose.onNodeWithText("Cancel").performSemanticsAction(SemanticsActions.RequestFocus)
        assertEquals("box", focused())
    }

    @Test
    fun `cancel is still reached from the confirm button`() {
        show()
        box().performKeyInput { pressKey(Key.DirectionDown) }
        compose.onNodeWithText("Save").performKeyInput { pressKey(Key.DirectionRight) }
        assertEquals("Cancel", focused())
        compose.onNodeWithText("Cancel").performKeyInput { pressKey(Key.DirectionLeft) }
        assertEquals("Save", focused())
        compose.onNodeWithText("Save").performKeyInput { pressKey(Key.DirectionRight) }
        compose.onNodeWithText("Cancel").performKeyInput { pressKey(Key.DirectionUp) }
        assertEquals("box", focused())
    }
}
