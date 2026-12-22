package com.serigalan.kompakt.showcase

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import com.serigalan.kompakt.kit.ActionRow
import com.serigalan.kompakt.kit.AppFrame
import com.serigalan.kompakt.kit.Ask
import com.serigalan.kompakt.kit.ChoiceRow
import com.serigalan.kompakt.kit.EntryRow
import com.serigalan.kompakt.kit.HoldMessages
import com.serigalan.kompakt.kit.InfoSheet
import com.serigalan.kompakt.kit.InputField
import com.serigalan.kompakt.kit.InputRow
import com.serigalan.kompakt.kit.KeyTurns
import com.serigalan.kompakt.kit.KompaktTheme
import com.serigalan.kompakt.kit.MenuRow
import com.serigalan.kompakt.kit.Overlays
import com.serigalan.kompakt.kit.PagedList
import com.serigalan.kompakt.kit.PagedRows
import com.serigalan.kompakt.kit.PagedState
import com.serigalan.kompakt.kit.RowList
import com.serigalan.kompakt.kit.RowPagerState
import com.serigalan.kompakt.kit.SecondaryButton
import com.serigalan.kompakt.kit.SectionHeading
import com.serigalan.kompakt.kit.SwitchRow
import com.serigalan.kompakt.kit.acrossPage
import com.serigalan.kompakt.kit.rememberAsk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Forms and long lists on pages, with the room the keyboard leaves. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w320dp-h533dp-hdpi")
class FormTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun theFieldBeingEditedStaysInViewAndNextReachesOtherPages() {
        val state = PagedState()
        val values = mutableStateListOf("a", "b", "c", "d", "e")
        var room by mutableIntStateOf(500)
        rule.runOnUiThread {
            rule.activity.setContent {
                KompaktTheme {
                    Box(Modifier.height(room.dp)) {
                        PagedList(state, inset = false) {
                            values.forEachIndexed { i, value -> InputField("Feld $i", value, { values[i] = it }) }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(1, state.count)
        rule.onNodeWithText("c").performClick()
        rule.waitForIdle()
        // The keyboard comes up and leaves room for two fields.
        room = 180
        rule.waitForIdle()
        assertTrue(state.count > 1)
        assertEquals(1, state.page)
        rule.onNodeWithText("c").assertIsFocused()
        // "Next" goes on to a field of the next page.
        rule.onNodeWithText("c").performImeAction()
        rule.onNodeWithText("d").assertIsFocused().performImeAction()
        rule.waitForIdle()
        rule.onNode(hasText("e") and hasSetTextAction()).assertIsFocused()
        assertEquals(2, state.page)
        // The keyboard goes: one page again.
        room = 500
        rule.waitForIdle()
        assertEquals(1, state.count)
        assertEquals(0, state.page)
    }

    @Test fun rowsOpenAtARowAndAHeadingDoesNotEndAPage() {
        val state = RowPagerState().apply { showRow(9) }
        var headings by mutableStateOf(setOf(3))
        rule.runOnUiThread {
            rule.activity.setContent {
                KompaktTheme {
                    // Room for four rows of 100 dp.
                    Box(Modifier.height(410.dp)) {
                        PagedRows(12, rowHeight = 100.dp, state = state, heading = { it in headings }) { i ->
                            if (i in headings) SectionHeading("Gruppe") else EntryRow("Zeile $i", "Text")
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        // Pages 0-2, 3-6, 7-10, 11.
        assertEquals(4, state.count)
        assertEquals(2, state.page)
        rule.onNodeWithText("Zeile 9").assertExists()
        rule.runOnUiThread { state.turn(false) }
        rule.waitForIdle()
        rule.onNodeWithText("Gruppe").assertExists()
        headings = emptySet()
        rule.waitForIdle()
        assertEquals(3, state.count)
    }

    @Test fun allRowsOfAPageAreEquallyHigh() {
        val state = RowPagerState()
        val heights = HashMap<Int, Int>()
        var count by mutableIntStateOf(12)
        rule.runOnUiThread {
            rule.activity.setContent {
                KompaktTheme {
                    // Four rows to a page, and pixels left over.
                    with(LocalDensity.current) {
                        Box(Modifier.height(403.toDp())) {
                            PagedRows(count, rowHeight = 100.toDp(), state = state) { i ->
                                Box(Modifier.fillMaxSize().onSizeChanged { heights[i] = it.height })
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        // A page is filled, and none of its rows is more than a pixel higher than another.
        assertEquals(listOf(100, 101, 101, 101), (0..3).map { heights[it] })
        // The last page leaves the pixels free, and so does the only one.
        rule.runOnUiThread { state.showRow(8) }
        rule.waitForIdle()
        assertEquals(List(4) { 100 }, (8..11).map { heights[it] })
        heights.clear()
        count = 4
        rule.waitForIdle()
        assertEquals(List(4) { 100 }, (0..3).map { heights[it] })
    }

    @Test fun aPageHoldsExactlyTheNumberOfRowsAskedFor() {
        val state = RowPagerState()
        val heights = HashMap<Int, Int>()
        var count by mutableIntStateOf(6)
        var room by mutableIntStateOf(695)
        var least by mutableStateOf(72.dp)
        rule.runOnUiThread {
            rule.activity.setContent {
                KompaktTheme {
                    with(LocalDensity.current) {
                        Box(Modifier.height(room.toDp())) {
                            PagedRows(count, rowHeight = least, state = state, rows = 6) { i ->
                                Box(Modifier.fillMaxSize().onSizeChanged { heights[i] = it.height })
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        // Six rows are one page, filled to the last pixel.
        assertEquals(1, state.count)
        assertEquals(695, (0..5).sumOf { heights.getValue(it) })
        assertTrue(heights.values.max() - heights.values.min() <= 1)
        // A short list keeps the height; a longer one goes on to the next page.
        count = 2
        rule.waitForIdle()
        assertEquals(listOf(115, 115), (0..1).map { heights[it] })
        count = 13
        rule.waitForIdle()
        assertEquals(3, state.count)
        // The keyboard leaves room for fewer: 56 dp is 84 px here.
        room = 270
        rule.waitForIdle()
        assertEquals(5, state.count)
        // Rows of one line may be lower, and then all six fit where 56 dp would be too much.
        room = 470
        rule.waitForIdle()
        assertEquals(3, state.count)
        assertEquals(94, heights[0])
        least = 48.dp
        rule.waitForIdle()
        assertEquals(3, state.count)
        assertEquals(78, heights[0])
    }

    @Test fun rowsOfAllKindsAreEquallyHighAndComeAndGoBelowTheirSwitch() {
        var on by mutableStateOf(false)
        rule.runOnUiThread {
            rule.activity.setContent {
                KompaktTheme {
                    Box(Modifier.height(463.dp)) {
                        RowList {
                            row("way") { MenuRow("Ton", {}, "Standard") }
                            row("plain") { MenuRow("Profil", {}) }
                            row("switch") { SwitchRow("Verschwindende Nachrichten nach einiger Zeit", on, { on = it }) }
                            if (on) row("time") { MenuRow("Dauer", {}, "4 Wochen") }
                            row("choice") { ChoiceRow("Leicht", true, {}) }
                            heading("more") { "Mehr" }
                            row("action") { ActionRow("Löschen", {}) }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        fun rows() = rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.boundsInRoot }
        val before = rows()
        assertEquals(5, before.size)
        assertEquals(before.toString(), 1, before.map { it.height }.toSet().size)
        rule.onNodeWithText("Verschwindende", substring = true).performClick()
        rule.waitForIdle()
        val after = rows()
        assertEquals(6, after.size)
        assertEquals(before.map { it.height }.toSet(), after.map { it.height }.toSet())
        // What lies above has not moved, and the new row is right below the switch.
        assertEquals(before.take(3), after.take(3))
        rule.onNodeWithText("Dauer").assertExists()
        assertEquals(before[3], after[3])
    }

    @Test fun turningOnFromTheEndsOpensWhatLiesBeyond() {
        val state = RowPagerState()
        val opened = ArrayList<String>()
        var more by mutableStateOf(true)
        rule.runOnUiThread {
            rule.activity.setContent {
                KompaktTheme {
                    Box(Modifier.height(410.dp)) {
                        PagedRows(
                            8, rowHeight = 100.dp, state = state,
                            onBefore = if (more) ({ opened += "before" }) else null, onAfter = if (more) ({ opened += "after" }) else null,
                        ) { EntryRow("Zeile $it") }
                    }
                }
            }
        }
        rule.waitForIdle()
        val turn = { forward: Boolean -> rule.runOnUiThread { KeyTurns.target!!(forward) }; rule.waitForIdle() }
        turn(true)
        assertEquals(1, state.page)
        assertEquals(emptyList<String>(), opened)
        turn(true)
        turn(false)
        assertEquals(0, state.page)
        assertEquals(listOf("after"), opened)
        rule.onNodeWithText("Zeile 1").performTouchInput { swipeDown() }
        rule.waitForIdle()
        assertEquals(listOf("after", "before"), opened)
        // With nothing there, the ends are the ends.
        more = false
        rule.waitForIdle()
        turn(false)
        assertEquals(0, state.page)
        assertEquals(2, opened.size)
    }

    private fun show(content: @Composable () -> Unit) {
        rule.runOnUiThread { rule.activity.setContent { KompaktTheme(content) } }
        rule.waitForIdle()
    }

    private fun field(text: String) = rule.onNode(hasText(text) and hasSetTextAction())

    @Test fun fieldsSideBySideAreOneEntryOfAForm() {
        val state = PagedState()
        var room by mutableIntStateOf(500)
        show {
            Box(Modifier.height(room.dp)) {
                PagedList(state, inset = false) {
                    repeat(4) { InputField("Feld $it", "$it", {}) }
                    InputRow {
                        InputField("PLZ", "10115", {}, Modifier.weight(1f))
                        InputField("Ort", "Berlin", {}, Modifier.weight(1f))
                    }
                }
            }
        }
        // The same margins as the fields that have the page to themselves, and 16 dp between the two.
        val whole = field("0").fetchSemanticsNode().boundsInRoot
        val left = field("10115").fetchSemanticsNode().boundsInRoot
        val right = field("Berlin").fetchSemanticsNode().boundsInRoot
        val margin = with(rule.density) { 16.dp.toPx() }
        assertEquals(whole.left, left.left, 1f)
        assertEquals(whole.right, right.right, 1f)
        assertEquals(margin, right.left - left.right, 1f)
        assertEquals(left.width, right.width, 1f)
        // The keyboard leaves room for two entries: the page is that of the field being edited.
        field("Berlin").performClick()
        room = 180
        rule.waitForIdle()
        assertTrue(state.count > 1)
        assertEquals(state.count - 1, state.page)
        field("Berlin").assertIsFocused()
    }

    @Test fun aLongLineGoesOnBelowAndStaysOneLine() {
        var text by mutableStateOf("ada")
        show { InputField("E-Mail", text, { text = it }, wrap = true) }
        val short = field("ada").fetchSemanticsNode().size.height
        field("ada").performTextReplacement("ada.lovelace@analytical-engine.example")
        rule.waitForIdle()
        assertTrue(field(text).fetchSemanticsNode().size.height > short)
        field(text).performTextReplacement("Weg 1\nHof")
        rule.waitForIdle()
        assertEquals("Weg 1 Hof", text)
    }

    @Test fun aFieldCanStartWithTheCursorOnAnotherPageToo() {
        val state = PagedState()
        show {
            Box(Modifier.height(180.dp)) {
                PagedList(state, inset = false) { repeat(5) { InputField("Feld $it", "$it", {}, autoFocus = it == 4) } }
            }
        }
        field("4").assertIsFocused()
        assertEquals(state.count - 1, state.page)
        assertTrue(state.count > 1)
    }

    @Test fun aQuestionInOneCall() {
        val overlays = Overlays()
        val answers = ArrayList<String>()
        var here by mutableStateOf(true)
        lateinit var ask: Ask
        show { AppFrame(overlays = overlays) { if (here) ask = rememberAsk() } }
        val question = { rule.runOnUiThread { ask("Entwurf löschen?", "Löschen") { answers += if (overlays.sheetShown) "verdeckt" else "frei" } }; rule.waitForIdle() }
        question()
        rule.onNodeWithText("Abbrechen").performClick()
        rule.onNodeWithText("Entwurf löschen?").assertDoesNotExist()
        assertEquals(emptyList<String>(), answers)
        // The sheet is gone before the answer has its effect.
        question()
        rule.onNodeWithText("Löschen").performClick()
        rule.waitForIdle()
        assertEquals(listOf("frei"), answers)
        // The question goes with its screen, but takes nothing along that came after it.
        question()
        here = false
        rule.waitForIdle()
        rule.onNodeWithText("Entwurf löschen?").assertDoesNotExist()
        here = true
        rule.waitForIdle()
        question()
        rule.runOnUiThread { overlays.show { InfoSheet("Anruf", null, overlays::dismiss) } }
        here = false
        rule.waitForIdle()
        rule.onNodeWithText("Anruf").assertExists()
    }

    @Test fun aButtonAcrossAPageKeepsTheMarginsOfItsRows() {
        show {
            Box(Modifier.height(400.dp)) {
                PagedList(PagedState(), inset = false) { SecondaryButton("Löschen", {}, Modifier.acrossPage()) }
            }
        }
        val button = rule.onNodeWithText("Löschen").fetchSemanticsNode().boundsInRoot
        with(rule.density) {
            assertEquals(16.dp.toPx(), button.left, 1f)
            assertEquals(304.dp.toPx(), button.right, 1f)
            // Not right below the header, although nothing lies above it.
            assertEquals(12.dp.toPx(), button.top, 1f)
        }
    }

    @Test fun messagesWaitForWhatAsksAtTheFoot() {
        val overlays = Overlays()
        var asking by mutableStateOf(true)
        rule.runOnUiThread {
            rule.activity.setContent { KompaktTheme { AppFrame(overlays = overlays) { if (asking) HoldMessages() } } }
        }
        rule.waitForIdle()
        rule.runOnUiThread { overlays.tell("Eins"); overlays.tell("Zwei"); overlays.tell("Dazu", waits = false) }
        rule.waitForIdle()
        // Only what is about the question itself is shown beside it.
        rule.onNodeWithText("Dazu").assertExists().performClick()
        rule.onNodeWithText("Eins").assertDoesNotExist()
        rule.runOnUiThread { asking = false; overlays.show { InfoSheet("Frage", null, overlays::dismiss) } }
        rule.waitForIdle()
        rule.onNodeWithText("Eins").assertDoesNotExist()
        rule.runOnUiThread { overlays.dismiss() }
        rule.waitForIdle()
        // Then one after the other.
        rule.onNodeWithText("Eins").assertExists()
        rule.onNodeWithText("Zwei").assertDoesNotExist()
        rule.mainClock.advanceTimeBy(4_100)
        rule.waitForIdle()
        rule.onNodeWithText("Eins").assertDoesNotExist()
        rule.onNodeWithText("Zwei").assertExists()
    }
}
