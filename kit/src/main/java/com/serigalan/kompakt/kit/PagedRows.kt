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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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

/** True inside a row of [PagedRows], which has its height given: [ListRow] and [SectionHeading] then fill it. */
internal val LocalRowSlot = compositionLocalOf { false }

/** The first row of every page of [count] rows: [perPage] to a page, and none ending with a [heading]. */
internal fun pageStarts(count: Int, perPage: Int, heading: (Int) -> Boolean): IntArray {
    val starts = arrayListOf(0)
    var next = perPage
    while (next < count) {
        val first = starts.last()
        var end = next
        while (end - 1 > first && heading(end - 1)) end--
        // Nothing but headings on the page: then they stay.
        if (end - 1 == first && heading(first)) end = next
        starts += end
        next = end + perPage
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
 * the kit's, with a title and a detail of one line each; a [heading] between them, such as a
 * [SectionHeading], never ends a page.
 */
@Composable
fun PagedRows(
    count: Int,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 72.dp,
    state: RowPagerState = rememberRowPagerState(),
    key: (Int) -> Any = { it },
    heading: (Int) -> Boolean = { false },
    row: @Composable (index: Int) -> Unit,
) {
    KeyTurnTarget { state.turn(it) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        // Worked out in pixels, so that the rows of a page are exactly as high as the list.
        val heightPx = if (constraints.hasBoundedHeight) constraints.maxHeight else with(density) { (rowHeight * 6).roundToPx() }
        val perPage = (heightPx / with(density) { rowHeight.toPx() }).toInt().coerceAtLeast(1)
        val rowPx = heightPx / perPage
        val lastRowPx = heightPx - rowPx * (perPage - 1)
        val starts = pageStarts(count, perPage, heading)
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
                    .pointerInput(state) { detectPageSwipes { state.turn(it) } },
            ) {
                CompositionLocalProvider(LocalBesideBar provides bar, LocalRowSlot provides true) {
                    val first = starts[page]
                    val end = if (page + 1 < pages) starts[page + 1] else count
                    for (slot in 0 until perPage) {
                        val index = first + slot
                        if (index >= end) break
                        val px = if (slot == perPage - 1) lastRowPx else rowPx
                        key(key(index)) {
                            Box(Modifier.fillMaxWidth().heightPx(px)) { row(index) }
                        }
                    }
                }
            }
            if (bar) PageBar(state)
        }
    }
}

/** Exactly [px] pixels high. */
private fun Modifier.heightPx(px: Int): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = px, maxHeight = px))
    layout(placeable.width, px) { placeable.place(0, 0) }
}
