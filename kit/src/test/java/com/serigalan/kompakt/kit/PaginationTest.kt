package com.serigalan.kompakt.kit

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class PaginationTest {

    /** Lines of 20 px with a 4 px gap between items; one item per entry of [items] (line count). */
    private fun lines(vararg items: Int, headings: Set<Int> = emptySet()): List<PageLine> {
        val out = mutableListOf<PageLine>()
        var y = 0
        items.forEachIndexed { item, count ->
            if (item > 0) y += 4
            repeat(count) { l ->
                out += PageLine(y, y + 20, item, l * 10, item in headings)
                y += 20
            }
        }
        return out
    }

    @Test fun pagesBreakBetweenLinesAndShowOnlyCompleteLines() {
        val l = lines(10) // 0..200
        val p = Pagination.pages(l, height = 70)
        assertArrayEquals(intArrayOf(0, 3, 6, 9), p.first)
        assertArrayEquals(intArrayOf(0, 60, 120, 180), p.tops)
        assertArrayEquals(intArrayOf(60, 120, 180, 200), p.bottoms)
    }

    @Test fun headingMovesToTheNextPage() {
        // item 0: 2 lines, item 1: heading, item 2: 3 lines. Page height fits 3 lines + gaps.
        val l = lines(2, 1, 3, headings = setOf(1))
        val p = Pagination.pages(l, height = 70)
        // Without the rule page 1 would end with the heading (line index 2).
        assertEquals(2, p.first[1])
        assertEquals(l[2].top, p.tops[1])
    }

    @Test fun anchorStartsAPageAndEarlierPagesAreCutBackwards() {
        val l = lines(10)
        val p = Pagination.pages(l, height = 70, anchorLine = 4)
        assertArrayEquals(intArrayOf(0, 1, 4, 7), p.first)
        assertEquals(l[4].top, p.tops[2])
    }

    @Test fun whatFitsOnOnePageIsNotCutAtTheAnchor() {
        val p = Pagination.pages(lines(3), height = 70, anchorLine = 2)
        assertArrayEquals(intArrayOf(0), p.first)
    }

    @Test fun aFormIsCutFromItsTopAndShowsThePageOfTheFieldBeingEdited() {
        val l = lines(1, 1, 1, 1, 1) // Tops 0, 24, 48, 72, 96.
        val state = PagedState()
        state.layout(l, 200, form = true)
        assertEquals(1, state.count)
        // The keyboard leaves room for two fields, and the fourth is being edited.
        state.layout(l, 50, form = true, editing = 3)
        assertEquals(3, state.count)
        assertEquals(1, state.page)
        // Without the keyboard it is one page again.
        state.layout(l, 200, form = true)
        assertEquals(1, state.count)
        assertEquals(0, state.page)
    }

    @Test fun rowsArePagedAndAHeadingNeverEndsAPage() {
        fun starts(count: Int, height: Int, head: Int = 10, heading: (Int) -> Boolean) = pageStarts(count, height.toFloat(), 10f, head.toFloat(), heading)
        assertArrayEquals(intArrayOf(0), starts(0, 40) { false })
        assertArrayEquals(intArrayOf(0), starts(4, 40) { false })
        assertArrayEquals(intArrayOf(0, 4, 8), starts(9, 49) { false })
        assertArrayEquals(intArrayOf(0, 3, 7), starts(9, 40) { it == 3 })
        assertArrayEquals(intArrayOf(0, 1, 2), starts(3, 10) { true })
        // A low heading leaves room for the rows: two of 5 and three of 10 on the first page.
        assertArrayEquals(intArrayOf(0, 5), starts(8, 40, head = 5) { it == 0 || it == 3 })
    }

    @Test fun tallItemGetsItsOwnPage() {
        val l = listOf(PageLine(0, 20, 0, 0, false), PageLine(24, 300, 1, 0, false), PageLine(304, 324, 2, 0, false))
        val p = Pagination.pages(l, height = 100)
        assertArrayEquals(intArrayOf(0, 1, 2), p.first)
    }

    @Test fun anchorLineIsTheLastLineNotAfterIt() {
        val l = lines(3, 3)
        assertEquals(1, Pagination.lineOf(l, Anchor(0, 15)))
        assertEquals(3, Pagination.lineOf(l, Anchor(1, 0)))
        assertEquals(5, Pagination.lineOf(l, Anchor(9, 0)))
    }

    @Test fun stateKeepsTheReadingPlaceWhenTheLayoutChanges() {
        val state = PagedState()
        val short = lines(1, 10)
        state.layout(short, 70)
        state.turn(true)
        state.turn(true)
        val anchor = state.anchor!!
        // A picture above expands: every line moves down by 150 px.
        val moved = short.map { if (it.item == 0) PageLine(it.top, it.bottom + 150, 0, 0, false) else PageLine(it.top + 150, it.bottom + 150, it.item, it.char, false) }
        state.layout(moved, 70)
        assertEquals(anchor, state.anchor)
        assertEquals(moved.indexOfFirst { it.item == anchor.item && it.char == anchor.char }, Pagination.lineOf(moved, state.anchor!!))
    }

    @Test fun enteringAtTheEndShowsTheLastPage() {
        val state = PagedState(atEnd = true)
        state.layout(lines(10), 70)
        assertEquals(state.count - 1, state.page)
        assertEquals(false, state.turn(true))
        assertEquals(true, state.turn(false))
    }

    @Test fun aPagerTurnsOnlyWithinItsPages() {
        val state = PagedState()
        state.layout(lines(3), 70)
        val pager: Pager = state
        assertEquals(1, pager.count)
        assertEquals(false, pager.canForward)
        assertEquals(false, pager.turn(true))
    }
}
