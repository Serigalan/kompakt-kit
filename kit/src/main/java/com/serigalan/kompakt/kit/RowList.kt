package com.serigalan.kompakt.kit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What a [RowList] shows, in this order. */
class RowListScope internal constructor() {
    internal class Item(val key: Any, val heading: Boolean, val content: @Composable () -> Unit)

    internal val items = ArrayList<Item>()

    /** One of the kit's rows; [key] tells it from the others while rows come and go. */
    fun row(key: Any, content: @Composable () -> Unit) {
        items += Item(key, heading = false, content)
    }

    /** The name of the rows that follow; it never ends a page. */
    fun heading(key: Any, text: @Composable () -> String) {
        items += Item(key, heading = true) { SectionHeading(text()) }
    }
}

/**
 * The rows of a settings page or a menu: switches, choices and ways to other pages, with a second
 * line or without, all equally high. In a [PagedList] each has the height of its kind instead.
 *
 * What only matters while something is on is best added below its switch while it is, with an
 * `if`: the rows above stay where they are. A row that leads to such a page can say in its detail
 * line how things are set. As in [PagedRows] a title and a detail have one line each, a title
 * alone two; there is room for eight rows on a page, or for exactly [rows] if that is given.
 */
@Composable
fun RowList(
    modifier: Modifier = Modifier,
    rowHeight: Dp = 57.dp,
    state: RowPagerState = rememberRowPagerState(),
    rows: Int? = null,
    content: RowListScope.() -> Unit,
) {
    val items = RowListScope().apply(content).items
    PagedRows(items.size, modifier, rowHeight, state, rows, key = { items[it].key }, heading = { items[it].heading }) { items[it].content() }
}
