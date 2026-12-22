package com.serigalan.kompakt.showcase

import android.graphics.Bitmap
import android.view.KeyEvent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import com.serigalan.kompakt.kit.VolumeKeys
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Drives the showcase on a Kompakt-sized screen (480 × 800 px, hdpi) in German and saves a
 * screenshot of every building block to build/shots.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w320dp-h533dp-hdpi")
class ShowcaseTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val activity get() = rule.activity

    private fun settle() {
        repeat(3) {
            rule.waitForIdle()
            Thread.sleep(30)
        }
        rule.waitForIdle()
    }

    private fun str(id: Int, vararg args: Any): String = activity.getString(id, *args)

    private fun shot(name: String) {
        settle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/shots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun press(keyCode: Int) {
        rule.runOnUiThread {
            activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
        settle()
    }

    private fun click(text: String) {
        rule.onNodeWithText(text).performClick()
        settle()
    }

    private fun clickDescription(description: String) {
        rule.onNodeWithContentDescription(description).performClick()
        settle()
    }

    /** As in Messages, the icon in the header leads from the conversations to the settings. */
    private fun settings() = clickDescription(str(R.string.settings))

    private fun back() {
        clickDescription(str(com.serigalan.kompakt.kit.R.string.kit_back))
    }

    private fun exists(text: String) = rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun shown(text: String) = rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    @Test fun chats() {
        shot("01-chats")
        // A long press opens what can be done with a conversation, on a page of its own.
        rule.onNodeWithText("Ben").performTouchInput { longClick() }
        settle()
        shot("02-chat-actions")
        click(str(R.string.delete))
        shot("03-confirm-sheet")
        // The sheet lies over the page of actions, which has a row of the same name.
        rule.onAllNodesWithText(str(R.string.delete)).onLast().performClick()
        settle()
        shot("04-message-bar")
        assertTrue(!shown("Ben"))
        click(str(R.string.undo))
        assertTrue(shown("Ben"))

        // Pinning moves a conversation up, above the solid line.
        rule.onNodeWithText("Familie").performTouchInput { longClick() }
        settle()
        click(str(R.string.pin))
        assertTrue(exists("Familie"))

        // The status line goes once it is tapped.
        click(str(R.string.status_offline))
        assertTrue(!exists(str(R.string.status_offline)))
        // The message lies over the page bar until it is tapped.
        click(str(R.string.connected))
        assertTrue(!exists(str(R.string.connected)))

        // The archive is the last row of the last page.
        rule.onNodeWithContentDescription(str(com.serigalan.kompakt.kit.R.string.kit_page_next)).performTouchInput { longClick() }
        settle()
        shot("05-chats-last-page")
        click(str(R.string.archived))
        shot("06-archive")
        back()

        clickDescription(str(R.string.search))
        rule.onNode(hasSetTextAction()).performTextInput("Ter")
        settle()
        shot("07-search")
    }

    @Test fun reading() {
        settings()
        click(str(R.string.page_reading))
        shot("08-reading")
        assertTrue(rule.onAllNodesWithContentDescription(str(com.serigalan.kompakt.kit.R.string.kit_page_next)).fetchSemanticsNodes().isNotEmpty())
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("09-reading-page-2")
        clickDescription(str(R.string.chapter_next))
        shot("10-reading-chapter-2")

        // With the volume keys switched off they change the volume and leave the page alone.
        rule.runOnUiThread { activity.settings.volume = VolumeKeys.OFF }
        clickDescription(str(R.string.chapter_previous))
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        assertTrue(exists("Ein E-Ink-Bildschirm leuchtet nicht"))
    }

    @Test fun calendar() {
        settings()
        click(str(R.string.page_calendar))
        shot("11-calendar-month")
        click(str(R.string.tab_day))
        shot("12-calendar-day")
        click(str(R.string.tab_agenda))
        shot("13-calendar-list")
    }

    @Test fun blocks() {
        settings()
        shot("14-settings")
        click(str(R.string.section_controls))
        shot("15-controls")
        // Without syncing, "only on Wi-Fi" cannot be used and is grey.
        click(str(R.string.sync))
        shot("15-controls-disabled")
        click(str(R.string.sync))
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("16-controls-page-2")
        press(KeyEvent.KEYCODE_VOLUME_UP)
        // The row says how it is set; its page has a switch, and the rest only while that is on.
        assertTrue(shown("10 Min. vorher"))
        click(str(R.string.reminder))
        shot("16-reminder")
        click("1 Std. vorher")
        click(str(R.string.remind))
        assertEquals(false, shown("1 Std. vorher"))
        back()
        assertTrue(shown(str(R.string.off)))
        click(str(R.string.reminder))
        click(str(R.string.remind))
        back()
        assertTrue(shown("1 Std. vorher"))
        back()
        click(str(R.string.section_buttons))
        shot("17-buttons")
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("17-buttons-page-2")
        back()
        click(str(R.string.section_input))
        shot("18-input")
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("18-input-page-2")
        back()
        click(str(R.string.section_date))
        shot("19-date")
        click(str(R.string.ready))
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("14-settings-page-2")
        click(str(R.string.section_time))
        shot("20-time")
        clickDescription(activity.getString(com.serigalan.kompakt.kit.R.string.kit_later, activity.getString(com.serigalan.kompakt.kit.R.string.kit_minute)))
        rule.onNode(hasSetTextAction() and hasText("45")).assertExists()
        click(str(R.string.ready))
        click(str(R.string.section_dialogs))
        // The answer that changes nothing says so, and the question is gone.
        click(str(R.string.show_confirm))
        click(str(R.string.keep))
        assertEquals(false, exists(str(R.string.discard_text)))
        click(str(R.string.show_info))
        shot("21-info-sheet")
        clickDescription(str(R.string.close))
        assertEquals(false, exists(str(R.string.info_text)))
        back()
        click(str(R.string.section_empty))
        shot("23-empty")
        back()
        click(str(R.string.section_type))
        shot("24-type")
        back()
        click(str(R.string.section_glyphs))
        shot("25-glyphs")
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("25-glyphs-page-2")
        back()
        press(KeyEvent.KEYCODE_VOLUME_UP)
        click(str(R.string.section_general))
        shot("26-general")
        click("English")
        assertTrue(exists("General"))
        shot("27-general-english")
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        shot("28-general-page-2")
    }
}
