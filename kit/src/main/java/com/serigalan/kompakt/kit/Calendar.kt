package com.serigalan.kompakt.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.R as MmdR
import com.mudita.mmd.components.text.TextMMD
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.floor

/** The locale of the interface, as [AppLanguage] sets it. */
@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

/**
 * A date to choose, as in Sotto: the month and the year between arrows, the days below. A swipe
 * or the page keys turn the month. It fills the height it is given.
 */
@Composable
fun DatePicker(date: LocalDate, onDate: (LocalDate) -> Unit, modifier: Modifier = Modifier, today: LocalDate = LocalDate.now()) {
    var month by remember { mutableStateOf(YearMonth.from(date)) }
    val turn = { forward: Boolean -> month = month.plusMonths(if (forward) 1 else -1) }
    KeyTurnTarget(turn)
    Column(modifier.fillMaxSize()) {
        MonthSteppers(month, { month = it }, Modifier.padding(top = 14.dp, bottom = 14.dp))
        MonthGrid(month, date, onDate, Modifier.weight(1f).pointerInput(Unit) { detectPageSwipes { turn(it) } }, today)
    }
}

/** The width of the year with its arrows. */
private val YEAR_WIDTH = 126.dp

/** What the arrows and the gaps beside a name take. */
private val BESIDE_ARROWS = 28.dp * 2 + 12.dp

/**
 * The month and the year side by side, each between two arrows. The type is 25 sp, or smaller
 * where the longest month of the language would not fit: the same for every month, so that
 * nothing jumps while stepping.
 */
@Composable
fun MonthSteppers(month: YearMonth, onMonth: (YearMonth) -> Unit, modifier: Modifier = Modifier) {
    val locale = currentLocale()
    val names = remember(locale) {
        Month.entries.map { it.getDisplayName(DateTextStyle.FULL_STANDALONE, locale).replaceFirstChar { c -> c.titlecase(locale) } }
    }
    BoxWithConstraints(modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp)) {
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val room = maxWidth - YEAR_WIDTH - 20.dp - BESIDE_ARROWS
        val size = remember(names, room, density, month.year) {
            fun width(text: String) = measurer.measure(text, KitType.Title, softWrap = false, maxLines = 1).size.width
            val fits = with(density) {
                minOf(room.toPx() / names.maxOf(::width), (YEAR_WIDTH - BESIDE_ARROWS).toPx() / width(month.year.toString()))
            }
            floor(25 * fits).coerceIn(15f, 25f)
        }
        val style = KitType.Title.copy(fontSize = size.sp, lineHeight = (size + 3).sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Stepper(
                names[month.monthValue - 1], style, Modifier.weight(1f),
                stringResource(R.string.kit_month_previous), stringResource(R.string.kit_month_next),
            ) { onMonth(month.plusMonths(it)) }
            Spacer(Modifier.width(20.dp))
            Stepper(
                month.year.toString(), style, Modifier.width(YEAR_WIDTH),
                stringResource(R.string.kit_year_previous), stringResource(R.string.kit_year_next),
            ) { onMonth(month.plusYears(it)) }
        }
    }
}

@Composable
private fun Stepper(label: String, style: TextStyle, modifier: Modifier, less: String, more: String, onStep: (Long) -> Unit) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StepArrow(MmdR.drawable.chevron_filled_left, less) { onStep(-1) }
        TextMMD(
            text = label,
            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            style = style,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
        StepArrow(MmdR.drawable.chevron_filled_right, more) { onStep(1) }
    }
}

@Composable
private fun StepArrow(icon: Int, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 28.dp, height = 48.dp)
            .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(28.dp))
    }
}

/**
 * The days of a month as in Sotto: short weekday names, then always six weeks with a dashed line
 * between them, so that the days before and after the month fill the first and the last. The
 * chosen day is a black square, today has a dotted frame. The weeks share the height the grid is
 * given, so it needs one, such as `Modifier.weight(1f)`. [events] puts up to three dots below a
 * day; without it there are none.
 */
@Composable
fun MonthGrid(
    month: YearMonth,
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    firstDay: DayOfWeek? = null,
    events: ((LocalDate) -> Int)? = null,
) {
    val locale = currentLocale()
    val start = firstDay ?: remember(locale) { firstDayOfWeek(locale) }
    val weekdays = remember(start, locale) {
        (0 until 7).map { start.plus(it.toLong()).getDisplayName(DateTextStyle.SHORT_STANDALONE, locale).trimEnd('.') }
    }
    val lead = (month.atDay(1).dayOfWeek.value - start.value + 7) % 7
    val first = month.atDay(1).minusDays(lead.toLong())
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            weekdays.forEach {
                TextMMD(text = it, modifier = Modifier.weight(1f), style = KitType.LabelSmall, textAlign = TextAlign.Center, maxLines = 1)
            }
        }
        for (week in 0 until 6) {
            if (week > 0) WeekLine()
            Row(Modifier.weight(1f).fillMaxWidth()) {
                for (column in 0 until 7) {
                    val date = first.plusDays(week * 7L + column)
                    DayCell(
                        date = date,
                        selected = date == selected,
                        today = date == today,
                        events = events?.invoke(date) ?: 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(date) },
                    )
                }
            }
        }
    }
}

/** The dashed line between two weeks, from edge to edge. */
@Composable
private fun WeekLine() {
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        val y = size.height / 2
        drawLine(
            Ink, Offset(0f, y), Offset(size.width, y), strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
        )
    }
}

private val DayMark = RoundedCornerShape(8.dp)

/** The dotted frame of today. */
private fun Modifier.dottedFrame(): Modifier = drawBehind {
    val stroke = 2.dp.toPx()
    drawRoundRect(
        Ink,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 3.dp.toPx()))),
    )
}

@Composable
private fun DayCell(date: LocalDate, selected: Boolean, today: Boolean, events: Int, modifier: Modifier, onClick: () -> Unit) {
    val locale = currentLocale()
    val label = remember(date, locale) { date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)) }
    Box(
        modifier
            .fillMaxHeight()
            .selectable(selected = selected, interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .then(
                    when {
                        selected -> Modifier.background(Ink, DayMark)
                        today -> Modifier.dottedFrame()
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            TextMMD(
                text = date.dayOfMonth.toString(),
                style = KitType.LabelSmall.copy(color = if (selected) Paper else Ink, fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
            )
        }
        if (events > 0) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(minOf(events, 3)) {
                    Box(Modifier.size(4.dp).background(Ink, CircleShape))
                }
            }
        }
    }
}

/**
 * First day of the week where the user lives. An interface language without a country (as
 * [AppLanguage] sets it) takes the phone's country; without any country the week starts on
 * Monday, as ISO 8601 has it.
 */
fun firstDayOfWeek(locale: Locale): DayOfWeek {
    val country = locale.country.ifEmpty { Locale.getDefault().country }
    if (country.isEmpty()) return DayOfWeek.MONDAY
    return WeekFields.of(Locale.Builder().setLanguage(locale.language).setRegion(country).build()).firstDayOfWeek
}

/**
 * A day with its weekday in the interface language, such as "Monday, December 21", or with
 * [short] "Mon, December 21"; the year only when asked.
 */
@Composable
fun dayTitle(date: LocalDate, short: Boolean = false, withYear: Boolean = false): String {
    val locale = currentLocale()
    return remember(date, locale, short, withYear) {
        var pattern = DateTimeFormatterBuilder.getLocalizedDateTimePattern(
            if (short) FormatStyle.LONG else FormatStyle.FULL,
            null,
            IsoChronology.INSTANCE,
            locale,
        )
        if (!withYear) pattern = pattern.replace(Regex("[,\\s]*y+[.\\s]*"), " ").trim().trimEnd(',')
        if (short) pattern = "EEE, $pattern"
        date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

/** Name of a month with its year, such as "December 2026", in the interface language. */
@Composable
fun monthTitle(month: YearMonth): String {
    val locale = currentLocale()
    return remember(month, locale) {
        val name = month.month.getDisplayName(DateTextStyle.FULL_STANDALONE, locale)
        name.replaceFirstChar { it.titlecase(locale) } + " " + month.year
    }
}
