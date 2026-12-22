package com.serigalan.kompakt.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.mudita.mmd.R as MmdR
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/** Position of the first line of a page: child index and character offset inside a text child. */
data class Anchor(val item: Int, val char: Int)

/** One line on the page: a text line, or a whole picture or button that cannot be split. */
class PageLine(val top: Int, val bottom: Int, val item: Int, val char: Int, val heading: Boolean)

class Pages(val tops: IntArray, val bottoms: IntArray, val first: IntArray) {
    val count: Int get() = tops.size
}

/**
 * Splits laid-out lines into pages, the way the Bible app for the Kompakt does it:
 * every page starts at the top of a line and takes lines while they fit completely; a page
 * never ends with a heading when more lines follow (the heading moves to the next page).
 * With an anchor, a page starts exactly at the anchor line and earlier pages are cut
 * backwards from it, so the reader keeps their place when the layout changes above. What fits
 * on one page is always one page.
 */
object Pagination {
    fun pages(lines: List<PageLine>, height: Int, anchorLine: Int = 0): Pages {
        if (lines.isEmpty()) return Pages(intArrayOf(0), intArrayOf(0), intArrayOf(0))
        val h = height.coerceAtLeast(1)
        val whole = lines.last().bottom - lines.first().top <= h
        val anchor = if (whole) 0 else anchorLine.coerceIn(0, lines.lastIndex)
        val starts = ArrayList<Int>()

        val back = ArrayList<Int>()
        var end = anchor
        while (end > 0) {
            var j = end - 1
            while (j > 0 && lines[end - 1].bottom - lines[j - 1].top <= h) j--
            back += j
            end = j
        }
        for (i in back.indices.reversed()) starts += back[i]

        var s = anchor
        while (s <= lines.lastIndex) {
            starts += s
            var e = s + 1
            while (e <= lines.lastIndex && lines[e].bottom - lines[s].top <= h) e++
            if (e <= lines.lastIndex) {
                var k = e
                while (k - 1 > s && lines[k - 1].heading) k--
                e = k
            }
            s = e
        }

        val tops = IntArray(starts.size) { lines[starts[it]].top }
        val bottoms = IntArray(starts.size) {
            val last = if (it + 1 < starts.size) starts[it + 1] - 1 else lines.lastIndex
            lines[last].bottom
        }
        return Pages(tops, bottoms, starts.toIntArray())
    }

    /** Index of the line that holds [anchor]: the last line not after it. */
    fun lineOf(lines: List<PageLine>, anchor: Anchor): Int {
        var found = 0
        for ((i, l) in lines.withIndex()) {
            if (l.item < anchor.item || (l.item == anchor.item && l.char <= anchor.char)) found = i else break
        }
        return found
    }
}

/** Anything shown one page at a time; [PageBar] and the page keys work on it. */
interface Pager {
    val page: Int
    val count: Int
    val canForward: Boolean get() = page < count - 1
    val canBack: Boolean get() = page > 0
    fun turn(forward: Boolean): Boolean

    /** Shows page [target], such as the first or the last after a long press on an arrow. */
    fun go(target: Int) {
        val goal = target.coerceIn(0, (count - 1).coerceAtLeast(0))
        while (page != goal && turn(goal > page)) Unit
    }
}

/** Page position of a [Paged] column; keeps the reading place when the layout changes. */
@Stable
class PagedState(initial: Anchor? = null, atEnd: Boolean = false) : Pager {
    override var page by mutableIntStateOf(0)
        private set
    override var count by mutableIntStateOf(1)
        private set

    /** First line of the current page; null until the first layout. */
    var anchor: Anchor? = initial
        private set

    internal var pages: Pages? = null
    internal var visibleHeight by mutableIntStateOf(Int.MAX_VALUE)
    internal var version by mutableIntStateOf(0)
    private var landAtEnd = atEnd
    private var lines: List<PageLine> = emptyList()
    private var signature: IntArray? = null

    override fun turn(forward: Boolean): Boolean {
        val p = pages ?: return false
        val target = page + if (forward) 1 else -1
        if (target !in 0 until p.count) return false
        page = target
        anchor = lines.getOrNull(p.first[target])?.let { Anchor(it.item, it.char) }
        return true
    }

    companion object {
        /** Keeps the reading place (the first line of the page) across screen changes and restarts. */
        val Saver: Saver<PagedState, IntArray> = Saver(
            save = { state -> state.anchor?.let { intArrayOf(it.item, it.char) } },
            restore = { saved -> PagedState(if (saved.size == 2) Anchor(saved[0], saved[1]) else null) },
        )
    }

    /** Shows the page that holds [target] (used to return to a chapter's button). */
    fun jumpTo(target: Anchor) {
        anchor = target
        landAtEnd = false
        signature = null
        version++
    }

    /**
     * Cuts the pages anew when something has changed. A [form], a column with text fields, is
     * always cut from its top, so that its pages are not shifted by the keyboard coming and
     * going, and the page of the item being typed into, [editing], is the one shown.
     */
    internal fun layout(newLines: List<PageLine>, height: Int, form: Boolean = false, editing: Int = -1) {
        val sig = IntArray(newLines.size * 2 + 2)
        sig[0] = height
        sig[1] = editing
        newLines.forEachIndexed { i, l -> sig[i * 2 + 2] = l.top; sig[i * 2 + 3] = l.bottom }
        if (signature?.contentEquals(sig) == true) return
        signature = sig
        lines = newLines
        val start = if (editing >= 0) Anchor(editing, 0) else anchor
        val anchorLine = if (!landAtEnd && start != null) Pagination.lineOf(newLines, start) else 0
        val p = Pagination.pages(newLines, height, if (form) 0 else anchorLine)
        pages = p
        val index = if (landAtEnd) p.count - 1 else p.first.indexOfLast { it <= anchorLine }.coerceAtLeast(0)
        landAtEnd = false
        if (count != p.count) count = p.count
        if (page != index) page = index
        newLines.getOrNull(p.first[index])?.let { anchor = Anchor(it.item, it.char) }
    }
}

/**
 * A [PagedState] that keeps its page while the screen is left and opened again (inside a
 * SaveableStateProvider of the screen) and across restarts; [inputs] start it afresh.
 */
@Composable
fun rememberPagedState(vararg inputs: Any?): PagedState =
    rememberSaveable(*inputs, saver = PagedState.Saver) { PagedState() }

/** Receives the text layout of a child so the pager can break pages between its lines. */
class LineSource {
    var layout: TextLayoutResult? = null
}

private class PagedItem(val heading: Boolean, val text: LineSource?, val before: Dp?, val editing: Boolean?) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = this@PagedItem
}

/**
 * Marks a direct child of [Paged]. [text] must belong to a text drawn at the child's top edge;
 * [heading] keeps the child together with the line after it; [before] overrides the gap above.
 * A child that can be typed into sets [editing], true while it has the focus: its page is then
 * shown, and the keyboard's "next" key reaches it from another page.
 */
fun Modifier.pagedItem(text: LineSource? = null, heading: Boolean = false, before: Dp? = null, editing: Boolean? = null): Modifier =
    this.then(PagedItem(heading, text, before, editing))

/**
 * A column of children that is shown one page at a time instead of scrolling. Children are
 * measured with unlimited height, split into pages at line boundaries, and the current page
 * is shown clipped below its last complete line. Swipes turn the page.
 */
@Composable
fun Paged(
    state: PagedState,
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    onTurn: (forward: Boolean) -> Unit = { state.turn(it) },
    content: @Composable () -> Unit,
) {
    val turn by rememberUpdatedState(onTurn)
    Layout(
        content = content,
        modifier = modifier
            .pointerInput(Unit) { detectPageSwipes { turn(it) } }
            .clipToBounds()
            .drawWithContent {
                clipRect(bottom = state.visibleHeight.toFloat().coerceAtMost(size.height)) {
                    this@drawWithContent.drawContent()
                }
            },
    ) { measurables, constraints ->
        state.version
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val child = Constraints(maxWidth = width)
        val placeables = ArrayList<Placeable>(measurables.size)
        val tops = IntArray(measurables.size)
        val lines = ArrayList<PageLine>()
        var y = 0
        var previousHeading = false
        var any = false
        var form = false
        var editing = -1
        measurables.forEachIndexed { i, m ->
            val p = m.measure(child)
            placeables += p
            val data = m.parentData as? PagedItem
            if (data?.editing != null) {
                form = true
                if (data.editing) editing = i
            }
            if (p.height > 0) {
                if (any) {
                    y += when {
                        previousHeading -> 6.dp.roundToPx()
                        data?.before != null -> data.before.roundToPx()
                        else -> gap.roundToPx()
                    }
                }
                tops[i] = y
                val text = data?.text?.layout
                if (text != null && text.lineCount > 0 && text.size.height <= p.height + 1) {
                    for (l in 0 until text.lineCount) {
                        lines += PageLine(
                            top = y + floor(text.getLineTop(l)).toInt(),
                            bottom = y + ceil(text.getLineBottom(l)).toInt(),
                            item = i,
                            char = text.getLineStart(l),
                            heading = data.heading,
                        )
                    }
                } else {
                    lines += PageLine(y, y + p.height, i, 0, data?.heading == true)
                }
                y += p.height
                previousHeading = data?.heading == true
                any = true
            } else {
                tops[i] = y
            }
        }
        state.layout(lines, height, form, editing)
        layout(width, height) {
            val pages = state.pages
            val page = state.page
            val top = pages?.tops?.getOrNull(page) ?: 0
            val bottom = pages?.bottoms?.getOrNull(page) ?: height
            state.visibleHeight = bottom - top
            placeables.forEachIndexed { i, p ->
                if (p.height > 0 && tops[i] < bottom && tops[i] + p.height > top) {
                    p.place(0, tops[i] - top)
                } else if ((measurables[i].parentData as? PagedItem)?.editing != null) {
                    // Only what is placed can take the focus: fields of other pages wait out of sight.
                    p.place(0, if (tops[i] >= bottom) maxOf(tops[i] - top, height) else tops[i] - top)
                }
            }
        }
    }
}

/**
 * Turns pages with a swipe of at least 24 dp: to the left or upwards goes forward. Once the
 * finger moves past the touch slop the gesture is consumed early, so a button or link under
 * the finger does not also fire.
 */
suspend fun PointerInputScope.detectPageSwipes(onTurn: (forward: Boolean) -> Unit) {
    val threshold = 24.dp.toPx()
    val slop = viewConfiguration.touchSlop
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var total = Offset.Zero
        var dragging = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            total += change.position - change.previousPosition
            if (!dragging && total.getDistance() > slop) dragging = true
            if (dragging) change.consume()
            if (!change.pressed) break
        }
        if (dragging) {
            val horizontal = abs(total.x) > abs(total.y)
            val amount = if (horizontal) total.x else total.y
            if (abs(amount) > threshold) onTurn(amount < 0)
        }
    }
}

/**
 * Scrollbar in the style of MMD's lists: filled arrows, dotted when there is no page in that
 * direction, and between them an outlined track whose thumb marks the current page.
 */
@Composable
fun PageBar(state: Pager, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(40.dp).fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Arrow(up = true, enabled = state.canBack, onClick = { state.turn(false) }, onLongClick = { state.go(0) })
        Canvas(
            Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
                .width(8.dp)
                .pointerInput(state) {
                    detectTapGestures { at -> state.go((at.y / size.height * state.count).toInt()) }
                },
        ) {
            val stroke = 1.dp.toPx()
            val radius = CornerRadius(4.dp.toPx())
            drawRoundRect(
                Ink,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = radius,
                style = Stroke(stroke),
            )
            val n = state.count.coerceAtLeast(1)
            val step = size.height / n
            drawRoundRect(Ink, topLeft = Offset(0f, step * state.page), size = Size(size.width, step), cornerRadius = radius)
        }
        Arrow(up = false, enabled = state.canForward, onClick = { state.turn(true) }, onLongClick = { state.go(state.count - 1) })
    }
}

/** Filled when there is a page that way, dotted when there is none; a long press goes to the first or last page. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Arrow(up: Boolean, enabled: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val description = stringResource(if (up) R.string.kit_page_previous else R.string.kit_page_next)
    val icon = when {
        up && enabled -> MmdR.drawable.chevron_filled_up
        up -> MmdR.drawable.chevron_dotted_up
        enabled -> MmdR.drawable.chevron_filled_down
        else -> MmdR.drawable.chevron_dotted_down
    }
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 44.dp)
            .semantics { contentDescription = description }
            .combinedClickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = null,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
    }
}

/**
 * Who turns pages with the volume and page keys: what was shown last, such as a list that lies
 * over the screen; once that is gone, the screen below it again.
 */
object KeyTurns {
    private val targets = ArrayList<(forward: Boolean) -> Unit>()

    /** Null when nothing on the screen has pages. */
    val target: ((forward: Boolean) -> Unit)? get() = targets.lastOrNull()

    internal fun add(target: (forward: Boolean) -> Unit) {
        targets += target
    }

    internal fun remove(target: (forward: Boolean) -> Unit) {
        targets.removeAll { it === target }
    }
}

@Composable
fun KeyTurnTarget(handler: (forward: Boolean) -> Unit) {
    val current by rememberUpdatedState(handler)
    DisposableEffect(Unit) {
        val target: (Boolean) -> Unit = { current(it) }
        KeyTurns.add(target)
        onDispose { KeyTurns.remove(target) }
    }
}

/** True inside a paged list whose page bar is shown: rows then run up to the bar. */
val LocalBesideBar = compositionLocalOf { false }

/** Size of the paged area, for sizing pictures so that they fit on one page. */
val LocalPageSize = compositionLocalOf { DpSize(320.dp, 400.dp) }

/**
 * The body of a paged screen: [Paged] content with the [PageBar] on the right, and the page
 * keys turn its pages. The bar only shows when there is more than one page; until then the
 * content has the whole width (a wider column never needs more pages, so this cannot flip).
 */
@Composable
fun PagedList(
    state: PagedState,
    modifier: Modifier = Modifier,
    /** False for rows that reach the edges, like a menu: rows then pad their text themselves. */
    inset: Boolean = true,
    gap: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    KeyTurnTarget { state.turn(it) }
    val pages = state.count > 1
    Row(modifier.fillMaxSize()) {
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .then(
                    if (inset) Modifier.padding(start = 16.dp, top = 14.dp, bottom = 10.dp, end = if (pages) 4.dp else 16.dp)
                    else Modifier,
                ),
        ) {
            CompositionLocalProvider(LocalPageSize provides DpSize(maxWidth, maxHeight), LocalBesideBar provides (pages && !inset)) {
                Paged(state, Modifier.fillMaxSize(), gap = gap, content = content)
            }
        }
        if (pages) PageBar(state)
    }
}
