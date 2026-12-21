package com.serigalan.kompakt.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.serigalan.kompakt.kit.EmptyState
import com.serigalan.kompakt.kit.Glyphs
import com.serigalan.kompakt.kit.Header
import com.serigalan.kompakt.kit.HeaderAction
import com.serigalan.kompakt.kit.LocalOverlays
import com.serigalan.kompakt.kit.MonthGrid
import com.serigalan.kompakt.kit.MonthSteppers
import com.serigalan.kompakt.kit.NavStack
import com.serigalan.kompakt.kit.PagedList
import com.serigalan.kompakt.kit.SectionHeading
import com.serigalan.kompakt.kit.StepBar
import com.serigalan.kompakt.kit.TimeRow
import com.serigalan.kompakt.kit.TopTabs
import com.serigalan.kompakt.kit.backAction
import com.serigalan.kompakt.kit.dayTitle
import com.serigalan.kompakt.kit.monthTitle
import com.serigalan.kompakt.kit.rememberPagedState
import java.time.LocalDate
import java.time.YearMonth

class Event(val day: Int, val time: String, val title: String, val place: String?)

/** Demo events, written as "day|time|title|place" lines; the same days in every month. */
fun events(lines: Array<String>): List<Event> = lines.map { line ->
    val parts = line.split('|')
    Event(parts[0].toInt(), parts[1], parts[2], parts.getOrNull(3)?.takeIf { it.isNotEmpty() })
}

/** Month grid, the events of one day and a paged agenda, switched by tabs at the top. */
@Composable
fun CalendarScreen(nav: NavStack<Screen>) {
    val overlays = LocalOverlays.current
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val all = remember { events(context.resources.getStringArray(R.array.demo_events)) }
    fun on(date: LocalDate) = all.filter { it.day == date.dayOfMonth && it.day <= YearMonth.from(date).lengthOfMonth() }

    Column(Modifier.fillMaxSize()) {
        Header(
            title = stringResource(R.string.page_calendar),
            left = backAction { nav.back() },
            actions = listOf(
                HeaderAction(Glyphs.Add, stringResource(R.string.new_event), style = HeaderAction.Style.FILLED) {
                    overlays.tell(context.getString(R.string.demo_only))
                },
            ),
        )
        TopTabs(
            labels = listOf(stringResource(R.string.tab_month), stringResource(R.string.tab_day), stringResource(R.string.tab_agenda)),
            selected = tab,
            onSelect = { tab = it },
        )
        if (tab == 0) {
            MonthSteppers(month, { month = it }, Modifier.padding(vertical = 4.dp))
        } else if (tab == 1) {
            StepBar(
                label = dayTitle(selected, short = true),
                onPrevious = { selected = selected.minusDays(1) },
                onNext = { selected = selected.plusDays(1) },
                previousDescription = stringResource(R.string.day_previous),
                nextDescription = stringResource(R.string.day_next),
            )
        } else {
            StepBar(
                label = monthTitle(month),
                onPrevious = { month = month.minusMonths(1) },
                onNext = { month = month.plusMonths(1) },
                previousDescription = stringResource(R.string.month_previous),
                nextDescription = stringResource(R.string.month_next),
            )
        }
        when (tab) {
            0 -> MonthGrid(
                month = month,
                selected = selected,
                onSelect = {
                    selected = it
                    month = YearMonth.from(it)
                    tab = 1
                },
                modifier = Modifier.weight(1f),
                today = today,
            )
            1 -> {
                val list = on(selected)
                if (list.isEmpty()) {
                    EmptyState(stringResource(R.string.no_events))
                } else {
                    val state = rememberPagedState(selected)
                    PagedList(state, inset = false) {
                        list.forEach { TimeRow(it.time, it.title, it.place) }
                    }
                }
            }
            else -> {
                val state = rememberPagedState(month)
                PagedList(state, inset = false) {
                    (1..month.lengthOfMonth()).map { month.atDay(it) }.forEach { date ->
                        val list = on(date)
                        if (list.isNotEmpty()) {
                            SectionHeading(dayTitle(date))
                            list.forEach { TimeRow(it.time, it.title, it.place) }
                        }
                    }
                }
            }
        }
    }
}
