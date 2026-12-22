package com.serigalan.kompakt.kit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The page of a [PagedRows] list; it outlives the screen when remembered with [rememberRowPagerState]. */
@Stable
class RowPagerState(page: Int = 0) : Pager {
    override var page by mutableIntStateOf(page)
        private set
    override var count by mutableIntStateOf(1)
        internal set

    override fun turn(forward: Boolean): Boolean {
        val target = page + if (forward) 1 else -1
        if (target !in 0 until count) return false
        page = target
        return true
    }

    override fun go(target: Int) {
        page = target.coerceIn(0, (count - 1).coerceAtLeast(0))
    }

    /** The row whose page is to be shown; which page that is, only the layout knows. */
    internal var wanted by mutableStateOf<Int?>(null)
        private set

    /** Shows the page that holds [row]. */
    fun showRow(row: Int) {
        wanted = row
    }

    internal fun fit(pages: Int, shown: Int) {
        count = pages
        page = shown
        wanted = null
    }

    companion object {
        val Saver: Saver<RowPagerState, Int> = Saver(save = { it.page }, restore = { RowPagerState(it) })
    }
}

/**
 * A [RowPagerState] that keeps its page while the screen is away and across restarts. The first
 * time it shows the page of row [start].
 */
@Composable
fun rememberRowPagerState(start: Int = 0): RowPagerState =
    rememberSaveable(saver = RowPagerState.Saver) { RowPagerState().apply { if (start > 0) showRow(start) } }

/** The least height of a row with two lines, where [PagedRows] is asked for more rows than fit. */
private val LEAST_ROW = 56.dp

/** True inside a row of [PagedRows], which has its height given: [ListRow] and [SectionHeading] then fill it. */
internal val LocalRowSlot = compositionLocalOf { false }

/**
 * The first row of every page of [count] rows, with as many to a page as [height] has room for:
 * a row takes at least [row], a [heading] takes [head], and no page ends with a heading.
 */
internal fun pageStarts(count: Int, height: Float, row: Float, head: Float, heading: (Int) -> Boolean): IntArray {
    val starts = arrayListOf(0)
    fun own(i: Int) = if (heading(i)) head else row
    var used = 0f
    for (i in 0 until count) {
        val first = starts.last()
        if (i > first && used + own(i) > height) {
            var end = i
            while (end - 1 > first && heading(end - 1)) end--
            // Nothing but headings on the page: then they stay.
            if (end - 1 == first && heading(first)) end = i
            starts += end
            used = 0f
            for (moved in end until i) used += own(moved)
        }
        used += own(i)
    }
    return starts.toIntArray()
}

/**
 * A list of rows of one kind shown a page at a time, like the conversation list in Messages and
 * Sotto: every page holds as many whole rows of at least [rowHeight] as fit, stretched so that
 * they fill the page exactly, the last page only what is left, and nothing is shown twice. A
 * swipe, the page keys or the bar on the right turn the page; the bar is only there when there
 * is more than one page, and the rows then run up to it.
 *
 * Only the rows of the current page are built, so it suits long lists. The rows can be any of
 * the kit's, with a title and a detail of one line each; a [heading] between them is a
 * [SectionHeading], which is only as high as its line of text and never ends a page.
 *
 * With [rows] a page holds exactly that many, and fewer only where the keyboard leaves no room
 * for them: a row never gets lower than 56 dp, or than [rowHeight] if that is less, as for rows
 * of one line. A list that is shorter keeps the same height for its rows.
 *
 * Something else can lie before the first page or after the last: turning on from there calls
 * [onBefore] or [onAfter], and the arrow of the bar shows that there is more that way.
 */
@Composable
fun PagedRows(
    count: Int,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 72.dp,
    state: RowPagerState = rememberRowPagerState(),
    rows: Int? = null,
    key: (Int) -> Any = { it },
    heading: (Int) -> Boolean = { false },
    onBefore: (() -> Unit)? = null,
    onAfter: (() -> Unit)? = null,
    row: @Composable (index: Int) -> Unit,
) {
    val before by rememberUpdatedState(onBefore)
    val after by rememberUpdatedState(onAfter)
    val pager = remember(state) {
        object : Pager by state {
            override val canBack get() = state.canBack || before != null
            override val canForward get() = state.canForward || after != null
            override fun turn(forward: Boolean): Boolean {
                if (state.turn(forward)) return true
                val beyond = (if (forward) after else before) ?: return false
                beyond()
                return true
            }
        }
    }
    KeyTurnTarget { pager.turn(it) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        // Worked out in pixels, so that the rows of a page are exactly as high as the list.
        val heightPx = if (constraints.hasBoundedHeight) constraints.maxHeight else with(density) { (rowHeight * 6).roundToPx() }
        val minRow = with(density) {
            // Whole pixels, so that the rows asked for never add up to more than the page.
            if (rows != null) (heightPx / rows).toFloat().coerceAtLeast(minOf(LEAST_ROW, rowHeight).toPx()) else rowHeight.toPx()
        }
        val headPx = with(density) { (HEADING_AROUND.toPx() + KitType.Heading.lineHeight.toPx()).roundToInt() }
        val starts = pageStarts(count, heightPx.toFloat(), minRow, headPx.toFloat(), heading)
        val pages = starts.size
        val wanted = state.wanted
        val page = if (wanted == null) state.page.coerceIn(0, pages - 1) else starts.indexOfLast { it <= wanted }.coerceAtLeast(0)
        SideEffect { state.fit(pages, page) }
        val bar = pages > 1
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(pager) { detectPageSwipes { pager.turn(it) } },
            ) {
                CompositionLocalProvider(LocalBesideBar provides bar, LocalRowSlot provides true) {
                    val first = starts[page]
                    val end = if (page + 1 < pages) starts[page + 1] else count
                    val headings = (first until end).count(heading)
                    val shown = (end - first - headings).coerceAtLeast(1)
                    // The rows share what the headings leave. A last page that is not full keeps
                    // the height rows have on a page without headings. A page that has the number of
                    // rows asked for is filled to the last pixel, also when it is the last one.
                    val room = (heightPx - headings * headPx).coerceAtLeast(shown)
                    val full = room / shown
                    val most = (heightPx / minRow).toInt().coerceAtLeast(1)
                    val partial = page == pages - 1 && (rows == null || shown < most)
                    val rowPx = if (partial) minOf(full, heightPx / most) else full
                    // The pixels left over by the division go to the last rows, one each, so that none
                    // looks higher than the others. On a page that is not full they stay free.
                    val rest = if (partial) 0 else room - full * shown
                    var left = shown
                    for (index in first until end) {
                        val px = if (heading(index)) headPx else if (left-- <= rest) rowPx + 1 else rowPx
                        key(key(index)) {
                            Box(Modifier.fillMaxWidth().heightPx(px)) { row(index) }
                        }
                    }
                }
            }
            if (bar) PageBar(pager)
        }
    }
}

/** Exactly [px] pixels high. */
private fun Modifier.heightPx(px: Int): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = px, maxHeight = px))
    layout(placeable.width, px) { placeable.place(0, 0) }
}
