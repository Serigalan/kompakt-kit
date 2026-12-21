package com.serigalan.kompakt.kit

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.text.TextMMD

/*
 * The rows of Sotto, after Mudita's Messages: a bold 20 sp title, an optional 18 sp second line
 * in black (never grey), something at the end, and a dotted line below. A row beside the page
 * bar runs up to the bar.
 */

/** Right margin of a row: none beside the page bar, 16 dp otherwise. */
@Composable
private fun rowEnd(): Dp = if (LocalBesideBar.current) 0.dp else 16.dp

/**
 * Entry of a list: content between the margins, at least [minHeight] high (56 dp, a finger, as
 * in Messages' settings), and the dotted line below. Inside [Paged] the row is one unit that is
 * never split across pages.
 */
@Composable
fun ListRow(
    modifier: Modifier = Modifier,
    minHeight: Dp = 56.dp,
    divider: Boolean = true,
    alignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit,
) {
    val end = rowEnd()
    Column(Modifier.pagedItem(before = 0.dp).fillMaxWidth().then(modifier)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = minHeight).padding(start = 16.dp, end = end, top = 8.dp, bottom = 8.dp),
            verticalAlignment = alignment,
            content = content,
        )
        if (divider) DottedDivider(Modifier.padding(start = 16.dp, end = end))
    }
}

/** Title of a row with an optional second line, such as the current value. */
@Composable
private fun RowScope.RowText(title: String, detail: String?, bold: Boolean = true) {
    Column(Modifier.weight(1f)) {
        TextMMD(
            text = title,
            style = if (bold) KitType.Label else KitType.LabelPlain,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (detail != null) {
            TextMMD(text = detail, style = KitType.BodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** A row that opens another page: a chevron at the end, and the current value as [detail]. */
@Composable
fun MenuRow(label: String, onClick: () -> Unit, detail: String? = null) {
    ListRow(Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)) {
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
    ) {
        RowText(title, detail, bold)
        if (end != null) {
            Spacer(Modifier.width(8.dp))
            TextMMD(text = end, style = KitType.Caption, maxLines = 1)
        }
    }
}

/**
 * Something to do, such as "Pin" or "Delete", on a page of actions rather than in a pop-up
 * (pop-ups leave ghosts on e-ink). With [confirm] the first tap only changes the label to it,
 * such as "Tap again to delete", and the second tap does it.
 */
@Composable
fun ActionRow(label: String, onClick: () -> Unit, confirm: String? = null, icon: ImageVector? = null) {
    var armed by remember(label, confirm) { mutableStateOf(false) }
    ListRow(
        Modifier
            .clickable(interactionSource = null, indication = null, role = Role.Button) {
                if (confirm != null && !armed) armed = true else onClick()
            }
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        RowText(if (armed && confirm != null) confirm else label, null)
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
        RowText(label, detail)
        Spacer(Modifier.width(8.dp))
        SwitchMMD(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** The tick of a chosen row. */
@Composable
private fun Tick(shown: Boolean) {
    Spacer(Modifier.width(8.dp))
    Box(Modifier.size(26.dp)) {
        if (shown) Icon(Glyphs.Check, contentDescription = null, tint = Ink, modifier = Modifier.size(26.dp))
    }
}

/** One choice of several, as in Sotto: the chosen one is bold and carries a tick. */
@Composable
fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit, detail: String? = null) {
    ListRow(
        Modifier.selectable(selected = selected, role = Role.RadioButton, interactionSource = null, indication = null, onClick = onSelect),
    ) {
        RowText(label, detail, bold = selected)
        Tick(selected)
    }
}

/** One of several things that can be picked together; like [ChoiceRow], each picked one is bold with a tick. */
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
        RowText(label, detail, bold = checked)
        Tick(checked)
    }
}

/** The name of a group of rows, with a 2 dp line below; it stays on the page of the row after it. */
@Composable
fun SectionHeading(text: String) {
    val end = rowEnd()
    Column(Modifier.pagedItem(heading = true, before = 0.dp).fillMaxWidth().padding(start = 16.dp, end = end, top = 16.dp)) {
        TextMMD(
            text = text,
            modifier = Modifier.padding(bottom = 4.dp).semantics { heading() },
            style = KitType.Heading,
        )
        Rule(thickness = 2.dp)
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
                TextMMD(text = title, modifier = Modifier.weight(1f), style = KitType.Label, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                TextMMD(text = title, style = KitType.Label, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

/** Entry of an agenda: the time in a 64 dp column, then title and place. */
@Composable
fun TimeRow(time: String, title: String, detail: String? = null, onClick: (() -> Unit)? = null) {
    ListRow(
        if (onClick != null) Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick) else Modifier,
        alignment = Alignment.Top,
    ) {
        TextMMD(
            text = time,
            modifier = Modifier.width(64.dp).padding(top = 2.dp, end = 8.dp),
            style = KitType.BodySmall,
            maxLines = 2,
        )
        Column(Modifier.weight(1f)) {
            TextMMD(text = title, style = KitType.Label, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (detail != null) {
                TextMMD(text = detail, style = KitType.BodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
