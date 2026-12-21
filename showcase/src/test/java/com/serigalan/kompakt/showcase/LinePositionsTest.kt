package com.serigalan.kompakt.showcase

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import com.serigalan.kompakt.kit.KitType
import com.serigalan.kompakt.kit.KompaktTheme
import com.serigalan.kompakt.kit.LinePositions
import com.serigalan.kompakt.kit.typeset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** In a justified line every space is stretched alike, also when the line ends with a hyphen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w320dp-h533dp-hdpi")
class LinePositionsTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val text = "Jede Bildschirmaktualisierung kostet Zeit und hinterlässt leichte Geisterbilder. " +
        "Wer auf einem solchen Bildschirm scrollt, sieht ein Flimmern, das ermüdet."

    @Test fun lettersFillTheLine() {
        lateinit var layout: TextLayoutResult
        lateinit var width: (String) -> Float
        rule.runOnUiThread {
            rule.activity.setContentView(
                ComposeView(rule.activity).apply {
                    setContent {
                        KompaktTheme {
                            val measurer = rememberTextMeasurer()
                            val style = KitType.Body.typeset(lang = "de")
                            width = { measurer.measure(it, style.copy(textAlign = TextAlign.Start)).getLineRight(0) }
                            layout = measurer.measure(text, style, constraints = Constraints(maxWidth = 387))
                        }
                    }
                },
            )
        }
        rule.waitForIdle()
        val positions = LinePositions(layout, width)
        var hyphenated = 0
        for (line in 0 until layout.lineCount - 1) {
            val end = layout.getLineEnd(line, visibleEnd = true)
            val broken = text[layout.getLineEnd(line) - 1].isLetter()
            if (broken) hyphenated++
            // The last letter, and the hyphen if there is one, ends at the right edge.
            val right = positions.x(end - 1, line) + width(text[end - 1] + if (broken) "-" else "")
            assertEquals("line $line", 387f, right, 2f)
        }
        assertTrue(hyphenated > 0)
    }
}
