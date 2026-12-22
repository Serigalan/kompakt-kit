package com.serigalan.kompakt.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.text.TextMMD

/*
 * The rows: conversations and settings as in Sotto, switches and appointments as in Messages,
 * the circles and boxes of choices as in the Calendar for the Kompakt. All have the same dotted
 * line below, and black text; grey only when a row cannot be used. A row beside the page bar
 * runs up to the bar.
 */

/** Right margin of a row: none beside the page bar, 16 dp otherwise. For what an app itself puts between the rows. */
@Composable
fun rowEnd(): Dp = if (LocalBesideBar.current) 0.dp else 16.dp

/** For a button across a page of rows: their margins, and room above it, also where it starts a page. */
@Composable
fun Modifier.acrossPage(): Modifier = pagedItem(before = 0.dp).fillMaxWidth().padding(start = 16.dp, end = rowEnd(), top = 12.dp)

/**
 * Entry of a list: content between the margins, at least [minHeight] high, and the dotted line
 * below. Inside [Paged] the row is one unit that is never split across pages; inside
 * [PagedRows] it fills the height its row is given.
 */
@Composable
fun ListRow(
    modifier: Modifier = Modifier,
    minHeight: Dp = 64.dp,
    divider: Boolean = true,
    alignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit,
) {
    val end = rowEnd()
    val slot = LocalRowSlot.current
    Column(Modifier.pagedItem(before = 0.dp).then(if (slot) Modifier.fillMaxSize() else Modifier.fillMaxWidth()).then(modifier)) {
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (slot) Modifier.weight(1f).padding(start = 16.dp, end = end) else Modifier.heightIn(min = minHeight).padding(start = 16.dp, end = end, top = 8.dp, bottom = 8.dp)),
            verticalAlignment = alignment,
            content = content,
        )
        if (divider) DottedDivider(Modifier.padding(start = 16.dp, end = end))
    }
}

/** The height of a settings row of one line, as in Sotto and Messages' settings. */
private val SETTING = 56.dp

/** Text of a row with an optional second line, such as the current value. */
@Composable
private fun RowScope.RowText(title: String, detail: String?, style: TextStyle = KitType.Name, enabled: Boolean = true) {
    val color = if (enabled) Ink else Faint
    // A row of a given height has room for two lines, whichever they are.
    val slot = LocalRowSlot.current
    Column(Modifier.weight(1f)) {
        TextMMD(
            text = title,
            style = style.copy(color = color),
            maxLines = if (slot && detail != null) 1 else 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (detail != null) {
            TextMMD(text = detail, style = KitType.BodySmall.copy(color = color), maxLines = if (slot) 1 else 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** A row that opens another page: a chevron at the end, and the current value as [detail]. */
@Composable
fun MenuRow(label: String, onClick: () -> Unit, detail: String? = null) {
    ListRow(Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick), minHeight = SETTING) {
        RowText(label, detail)
        Spacer(Modifier.width(8.dp))
        Icon(Glyphs.RowNext, contentDescription = null, tint = Ink, modifier = Modifier.size(24.dp))
    }
}

/**
 * A plain entry as in Sotto's lists: the [title] (bold unless [bold] is false), an optional
 * [detail] line, an optional short text at the [end] such as a time, and a tap when [onClick]
 * is set. Without a tap it shows a fact that cannot be changed here, such as a phone number.
 */
@Composable
fun EntryRow(
    title: String,
    detail: String? = null,
    end: String? = null,
    bold: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    ListRow(
        if (onClick != null) Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick) else Modifier,
        minHeight = SETTING,
    ) {
        RowText(title, detail, if (bold) KitType.Name else KitType.LabelPlain)
        if (end != null) {
            Spacer(Modifier.width(8.dp))
            TextMMD(text = end, style = KitType.Caption, maxLines = 1)
        }
    }
}

/**
 * Something to do, such as "Pin" or "Delete", on a page of actions rather than in a pop-up menu.
 * What cannot be taken back is asked about with a [ConfirmSheet].
 */
@Composable
fun ActionRow(label: String, onClick: () -> Unit, icon: ImageVector? = null) {
    ListRow(Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick), minHeight = SETTING) {
        RowText(label, null)
        if (icon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(24.dp))
        }
    }
}

/** A setting that is on or off, with the MMD switch on the right. */
@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    detail: String? = null,
    enabled: Boolean = true,
) {
    ListRow(
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = null,
            indication = null,
            onValueChange = onChange,
        ),
    ) {
        RowText(label, detail, KitType.LabelPlain, enabled)
        Spacer(Modifier.width(8.dp))
        SwitchMMD(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** Room for the circle or box of a choice; the text beside it starts 60 dp from the edge. */
@Composable
private fun Mark(content: @Composable () -> Unit) {
    Box(Modifier.width(44.dp), contentAlignment = Alignment.CenterStart) { content() }
}

/** The circle of a choice: 26 dp with a 2.25 dp ring, and a 14 dp dot when chosen. */
@Composable
fun RadioMark(selected: Boolean) {
    Canvas(Modifier.size(26.dp)) {
        val ring = 2.25.dp.toPx()
        drawCircle(Ink, radius = (size.minDimension - ring) / 2, style = Stroke(ring))
        if (selected) drawCircle(Ink, radius = 7.dp.toPx())
    }
}

/** The box of a choice: 19.5 dp, black with a white tick when picked. */
@Composable
fun CheckMark(checked: Boolean) {
    val shape = RoundedCornerShape(2.dp)
    Box(Modifier.size(19.5.dp).then(if (checked) Modifier.background(Ink, shape) else Modifier.border(1.5.dp, Ink, shape))) {
        if (checked) Icon(Glyphs.Check, contentDescription = null, tint = Paper, modifier = Modifier.fillMaxSize().padding(1.dp))
    }
}

/**
 * One choice of several, as in the Calendar: a circle on the left, filled for the chosen one,
 * whose label is also bold. With a [detail] line every label is bold. A short text at the [end],
 * such as a calling code, is never cut off by a long label.
 */
@Composable
fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit, detail: String? = null, end: String? = null) {
    ListRow(
        Modifier.selectable(selected = selected, role = Role.RadioButton, interactionSource = null, indication = null, onClick = onSelect),
    ) {
        Mark { RadioMark(selected) }
        RowText(label, detail, if (selected || detail != null) KitType.Label else KitType.LabelPlain)
        if (end != null) {
            Spacer(Modifier.width(8.dp))
            TextMMD(text = end, style = KitType.BodySmall, maxLines = 1)
        }
    }
}

/** One of several things that can be picked together: a box on the left, black with a tick when picked, and the label bold. */
@Composable
fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, detail: String? = null) {
    ListRow(
        Modifier.toggleable(
            value = checked,
            role = Role.Checkbox,
            interactionSource = null,
            indication = null,
            onValueChange = onChange,
        ),
    ) {
        Mark { CheckMark(checked) }
        RowText(label, detail, if (checked || detail != null) KitType.Label else KitType.LabelPlain)
    }
}

private val HEADING_ABOVE = 16.dp
private val HEADING_BELOW = 4.dp
private val HEADING_RULE = 2.dp

/** What a [SectionHeading] takes besides its line of text. */
internal val HEADING_AROUND = HEADING_ABOVE + HEADING_BELOW + HEADING_RULE

/** The name of a group of rows, with a 2 dp line below; it stays on the page of the row after it. */
@Composable
fun SectionHeading(text: String) {
    val end = rowEnd()
    val slot = LocalRowSlot.current
    Column(
        Modifier
            .pagedItem(heading = true, before = 0.dp)
            .then(if (slot) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            .padding(start = 16.dp, end = end, top = HEADING_ABOVE),
        verticalArrangement = Arrangement.Bottom,
    ) {
        TextMMD(
            text = text,
            modifier = Modifier.padding(bottom = HEADING_BELOW).semantics { heading() },
            style = KitType.Heading,
        )
        Rule(thickness = HEADING_RULE)
    }
}

/**
 * Entry of a conversation list, as in Sotto: the name in bold, the time on the right with a dot
 * before it while unread, and the last message below, bold while unread. Made for [PagedRows],
 * which gives every row its height; a long press offers what can be done with it. With
 * [ruleBelow] a solid line closes off the rows above, such as the pinned conversations.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationRow(
    title: String,
    text: String,
    time: String,
    onClick: () -> Unit,
    unread: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    ruleBelow: Boolean = false,
) {
    val end = rowEnd()
    val haptics = LocalHapticFeedback.current
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .combinedClickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick?.let {
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            it()
                        }
                    },
                )
                .padding(start = 16.dp, end = end),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextMMD(text = title, modifier = Modifier.weight(1f), style = KitType.Name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(8.dp))
                // Unread is a solid dot and a bold line, never a colour.
                if (unread) Box(Modifier.padding(end = 6.dp).size(10.dp).background(Ink, CircleShape))
                TextMMD(text = time, style = KitType.Caption, maxLines = 1)
            }
            if (text.isNotEmpty()) {
                TextMMD(
                    text = text,
                    style = KitType.BodySmall.copy(fontWeight = if (unread) FontWeight.Bold else FontWeight.Normal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = end)) {
            if (ruleBelow) Rule() else DottedDivider()
        }
    }
}

/** A row at the end of a conversation list that opens a further list, such as the archive: name, count and chevron. */
@Composable
fun FolderRow(title: String, count: String, onClick: () -> Unit) {
    val end = rowEnd()
    Box(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
                .padding(start = 16.dp, end = end),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                TextMMD(text = title, style = KitType.Name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                TextMMD(text = count, style = KitType.BodySmall, maxLines = 1)
            }
            Icon(Glyphs.RowNext, contentDescription = null, tint = Ink, modifier = Modifier.size(24.dp))
        }
        Box(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = end)) { DottedDivider() }
    }
}

/**
 * A line at the foot of a list about the state of the app, such as "Connecting …", under a
 * 3 dp line; with [onClick] it leads somewhere and carries a chevron.
 */
@Composable
fun StatusLine(text: String, onClick: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Rule()
        Row(
            Modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) {
                        Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
                    } else Modifier,
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextMMD(text = text, modifier = Modifier.weight(1f), style = KitType.BodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (onClick != null) Icon(Glyphs.RowNext, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
        }
    }
}

/** Entry with a title, a detail line and an outlined close button, such as an open tab. */
@Composable
fun RemovableRow(title: String, detail: String?, removeDescription: String, onOpen: () -> Unit, onRemove: () -> Unit) {
    ListRow {
        Column(
            Modifier
                .weight(1f)
                .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onOpen),
        ) {
            TextMMD(text = title, style = KitType.Label, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (detail != null) {
                TextMMD(text = detail, style = KitType.BodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(4.dp))
        GlyphButton(Glyphs.Close, removeDescription, onRemove)
    }
}

/** Entry of an agenda, as in Messages' style: the time in a 64 dp column, then the title in black type and the place. */
@Composable
fun TimeRow(time: String, title: String, detail: String? = null, onClick: (() -> Unit)? = null) {
    ListRow(
        if (onClick != null) Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick) else Modifier,
        alignment = Alignment.Top,
    ) {
        TextMMD(
            text = time,
            modifier = Modifier.width(64.dp).padding(top = 3.dp, end = 8.dp),
            style = KitType.BodySmall,
            maxLines = 2,
        )
        Column(Modifier.weight(1f)) {
            TextMMD(text = title, style = KitType.Label, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (detail != null) {
                TextMMD(text = detail, modifier = Modifier.padding(top = 2.dp), style = KitType.BodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
