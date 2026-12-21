package com.serigalan.kompakt.kit

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

private val JUSTIFIED_BREAKS = LineBreak(
    strategy = LineBreak.Strategy.HighQuality,
    strictness = LineBreak.Strictness.Normal,
    wordBreak = LineBreak.WordBreak.Default,
)


/**
 * Running text set like a book: justified (spaces may be stretched or narrowed, the paragraph
 * is broken as a whole) and hyphenated with the patterns of [lang], each when switched on.
 */
fun TextStyle.typeset(justify: Boolean = true, hyphenate: Boolean = true, lang: String? = null): TextStyle = copy(
    textAlign = if (justify) TextAlign.Justify else TextAlign.Start,
    hyphens = if (hyphenate) Hyphens.Auto else Hyphens.None,
    lineBreak = if (justify) JUSTIFIED_BREAKS else LineBreak.Simple,
    localeList = if (lang != null) LocaleList(lang) else localeList,
)

/** Annotation tag of a link in the text of [PageText]; its item is the link target. */
const val LINK = "link"

/** Appends [text] as a link to [target]. */
fun AnnotatedString.Builder.appendLink(text: String, target: String) {
    pushStringAnnotation(LINK, target)
    append(text)
    pop()
}

/**
 * A paged text child. Its lines are reported to [Paged]; links are underlined with a dashed
 * line and a tap on one calls [onLink] with its target. The text must be the top of
 * its child.
 */
@Composable
fun PageText(
    text: AnnotatedString,
    style: TextStyle,
    modifier: Modifier = Modifier,
    heading: Boolean = false,
    before: Dp? = null,
    onLink: ((String) -> Unit)? = null,
    source: LineSource = remember { LineSource() },
    paged: Boolean = true,
) {
    val links = remember(text) { text.getStringAnnotations(LINK, 0, text.length).map { it.start until it.end } }
    val hasLinks = onLink != null && links.isNotEmpty()
    val measurer = rememberTextMeasurer(cacheSize = 1)
    val positions = remember { arrayOfNulls<LinePositions>(1) }
    val dashes = if (links.isNotEmpty()) Modifier.drawBehind { positions[0]?.let { dashedUnderlines(it, links) } } else Modifier
    val tap = if (hasLinks) {
        Modifier.pointerInput(text) {
            detectTapGestures { pos ->
                val offset = positions[0]?.offsetAt(pos) ?: -1
                if (offset < 0) return@detectTapGestures
                val hit = text.getStringAnnotations(LINK, offset, offset).firstOrNull()
                    ?: text.getStringAnnotations(LINK, (offset - 1).coerceAtLeast(0), offset).firstOrNull()
                if (hit != null) onLink?.invoke(hit.item)
            }
        }
    } else Modifier
    BasicText(
        text = text,
        modifier = (if (paged) modifier.pagedItem(source, heading, before) else modifier).then(dashes).then(tap),
        style = style,
        onTextLayout = {
            source.layout = it
            positions[0] = if (links.isNotEmpty()) LinePositions(it) { piece -> measurer.measure(piece, style.copy(textAlign = TextAlign.Start)).getLineRight(0) } else null
        },
    )
}

/**
 * Horizontal positions in laid-out text. In a justified line Android reports character positions
 * as if the line were not stretched; only the line ends are right. Here the width added to each
 * space is put back, so that underlines and taps meet the words on screen. [width] measures a
 * piece of text in the same style.
 */
class LinePositions(val layout: TextLayoutResult, width: (String) -> Float) {
    private val text = layout.layoutInput.text.text
    private val stretch = FloatArray(layout.lineCount)

    init {
        if (layout.layoutInput.style.textAlign == TextAlign.Justify) {
            // The last line of a paragraph is not stretched.
            for (line in 0 until layout.lineCount - 1) {
                val start = layout.getLineStart(line)
                val end = layout.getLineEnd(line, visibleEnd = true)
                val breakAt = layout.getLineEnd(line)
                if (end <= start || text[breakAt - 1] == '\n') continue
                val spaces = (start until end).count { text[it] == ' ' }
                if (spaces == 0) continue
                // A word broken inside gets a hyphen, which takes part of the line's width. Android then
                // gives the line's edge as the right side of the last letter, so that letter is measured.
                val hyphenated = breakAt < text.length && text[breakAt - 1].isLetterOrDigit() && text[breakAt].isLetterOrDigit()
                val last = layout.getBoundingBox(end - 1)
                val natural = (if (hyphenated) last.left + width(text[end - 1] + "-") else last.right) - layout.getLineLeft(line)
                val full = layout.getLineRight(line) - layout.getLineLeft(line)
                // Negative when the line breaker narrowed the spaces to fit one more word.
                stretch[line] = (full - natural) / spaces
            }
        }
    }

    /** Left edge of the character at [offset] on [line]. */
    fun x(offset: Int, line: Int): Float {
        val start = layout.getLineStart(line)
        val natural = if (offset > start) layout.getBoundingBox(offset - 1).right else layout.getLineLeft(line)
        if (stretch[line] == 0f) return natural
        var spaces = 0
        for (i in start until offset) if (text[i] == ' ') spaces++
        return natural + spaces * stretch[line]
    }

    /** Offset of the character under [position], or -1 beside the text. */
    fun offsetAt(position: Offset): Int {
        val line = layout.getLineForVerticalPosition(position.y)
        if (position.x < layout.getLineLeft(line) - 8 || position.x > layout.getLineRight(line) + 8) return -1
        if (stretch[line] == 0f) return layout.getOffsetForPosition(position)
        val start = layout.getLineStart(line)
        val end = layout.getLineEnd(line, visibleEnd = true)
        for (i in start until end) if (position.x < x(i + 1, line)) return i
        return (end - 1).coerceAtLeast(start)
    }
}

/** Dashed line under each link, split where the link wraps to the next line. */
private fun DrawScope.dashedUnderlines(positions: LinePositions, links: List<IntRange>) {
    val layout = positions.layout
    val stroke = 1.3.dp.toPx()
    val effect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx()))
    val below = 2.5.dp.toPx()
    val length = layout.layoutInput.text.length
    for (range in links) {
        if (range.isEmpty() || range.last >= length) continue
        val firstLine = layout.getLineForOffset(range.first)
        val lastLine = layout.getLineForOffset(range.last)
        for (line in firstLine..lastLine) {
            val lineEnd = layout.getLineEnd(line, visibleEnd = true)
            val start = max(range.first, layout.getLineStart(line))
            val end = min(range.last + 1, lineEnd)
            if (end <= start) continue
            val x1 = positions.x(start, line)
            val x2 = if (end >= lineEnd) layout.getLineRight(line) else positions.x(end, line)
            val y = layout.getLineBaseline(line) + below
            drawLine(Ink, Offset(min(x1, x2), y), Offset(max(x1, x2), y), stroke, pathEffect = effect)
        }
    }
}

/** A plain message line inside a paged list (loading, empty, error). */
@Composable
fun Note(text: String, modifier: Modifier = Modifier) {
    PageText(AnnotatedString(text), KitType.BodySmall, modifier)
}
