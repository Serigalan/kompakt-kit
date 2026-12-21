package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/** The locale of the interface, as [AppLanguage] sets it. */
@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

/**
 * Month as in the Calendar for the Kompakt: short weekday names, then one row per week. The
 * chosen day is a filled square, today an outlined one, and up to three dots below a day count
 * its events.
 */
@Composable
fun MonthGrid(
    month: YearMonth,
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    firstDay: DayOfWeek? = null,
    events: (LocalDate) -> Int = { 0 },
) {
    val locale = currentLocale()
    val start = firstDay ?: remember(locale) { firstDayOfWeek(locale) }
    val weekdays = remember(start, locale) {
        (0 until 7).map { start.plus(it.toLong()).getDisplayName(DateTextStyle.SHORT_STANDALONE, locale).trimEnd('.').take(2) }
    }
    val first = month.atDay(1)
    val lead = (first.dayOfWeek.value - start.value + 7) % 7
    val weeks = (lead + month.lengthOfMonth() + 6) / 7
    Column(modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            weekdays.forEach {
                TextMMD(
                    text = it,
                    modifier = Modifier.weight(1f),
                    style = KitType.Caption.copy(fontWeight = FontWeight.Black),
                    textAlign = TextAlign.Center,
                )
            }
        }
        for (week in 0 until weeks) {
            Row(Modifier.fillMaxWidth()) {
                for (column in 0 until 7) {
                    val day = week * 7 + column - lead + 1
                    if (day < 1 || day > month.lengthOfMonth()) {
                        Spacer(Modifier.weight(1f).height(40.dp))
                    } else {
                        val date = month.atDay(day)
                        DayCell(
                            date = date,
                            selected = date == selected,
                            today = date == today,
                            events = events(date),
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(date) },
                        )
                    }
                }
            }
        }
    }
}

private val DayMark = RoundedCornerShape(8.dp)

@Composable
private fun DayCell(date: LocalDate, selected: Boolean, today: Boolean, events: Int, modifier: Modifier, onClick: () -> Unit) {
    val locale = currentLocale()
    val label = remember(date, locale) { date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)) }
    Column(
        modifier
            .height(40.dp)
            .selectable(selected = selected, interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .padding(top = 1.dp)
                .size(32.dp)
                .then(
                    when {
                        selected -> Modifier.background(Ink, DayMark)
                        today -> Modifier.border(2.25.dp, Ink, DayMark)
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            TextMMD(
                text = date.dayOfMonth.toString(),
                style = KitType.LabelPlain.copy(
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    color = if (selected) Paper else Ink,
                    fontWeight = if (selected || today) FontWeight.Black else FontWeight.Normal,
                ),
            )
        }
        Row(Modifier.padding(top = 2.dp).height(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(minOf(events, 3)) {
                Box(Modifier.size(4.dp).background(Ink, CircleShape))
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

