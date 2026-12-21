package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.checkbox.CheckboxMMD
import com.mudita.mmd.components.radio_button.RadioButtonMMD
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.text.TextMMD

/**
 * Entry of a list: content between 16 dp margins, at least [minHeight] high, and the dashed
 * line of Messages below, indented by 16 dp. Inside [Paged] the row is one unit that is never
 * split across pages.
 */
@Composable
fun ListRow(
    modifier: Modifier = Modifier,
    minHeight: Dp = 64.dp,
    divider: Boolean = true,
    alignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit,
) {
    Column(Modifier.pagedItem(before = 0.dp).fillMaxWidth().then(modifier)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = minHeight).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = alignment,
            content = content,
        )
        if (divider) DashedDivider(Modifier.padding(start = 16.dp))
    }
}

/** Label of a settings row with its current value and an optional explanation below. */
@Composable
private fun RowScope.RowLabel(label: String, detail: String?, enabled: Boolean = true, value: String? = null) {
    Column(Modifier.weight(1f)) {
        TextMMD(
            text = label,
            style = KitType.LabelPlain.copy(color = if (enabled) Ink else Faint),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (value != null) {
            TextMMD(
                text = value,
                modifier = Modifier.padding(top = 4.dp),
                style = KitType.LabelSmall.copy(fontWeight = FontWeight.Black),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (detail != null) {
            TextMMD(
                text = detail,
                modifier = Modifier.padding(top = 2.dp),
                style = KitType.BodySmall.copy(color = Faint),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A row that opens a page: a thin chevron at the end, and the current [value] below the label. */
@Composable
fun MenuRow(label: String, onClick: () -> Unit, detail: String? = null, value: String? = null) {
    ListRow(Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)) {
        RowLabel(label, detail, value = value)
        Spacer(Modifier.width(8.dp))
        Icon(Glyphs.RowNext, contentDescription = null, tint = Ink, modifier = Modifier.size(24.dp))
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
        RowLabel(label, detail, enabled)
        Spacer(Modifier.width(8.dp))
        SwitchMMD(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** One choice of several, with the MMD radio button on the right. */
@Composable
fun RadioRow(label: String, selected: Boolean, onSelect: () -> Unit, detail: String? = null) {
    ListRow(
        Modifier.selectable(selected = selected, role = Role.RadioButton, interactionSource = null, indication = null, onClick = onSelect),
    ) {
        RowLabel(label, detail)
        Spacer(Modifier.width(8.dp))
        RadioButtonMMD(selected = selected, onClick = null)
    }
}

/** One of several things that can be picked together, with the MMD check box on the right. */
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
        RowLabel(label, detail)
        Spacer(Modifier.width(8.dp))
        CheckboxMMD(checked = checked, onCheckedChange = null)
    }
}

/** A heading above a group of rows; it stays on the page of the row after it. */
@Composable
fun SectionHeading(text: String) {
    PageText(
        AnnotatedString(text),
        KitType.Label,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 6.dp),
        heading = true,
        before = 0.dp,
    )
}

/**
 * Entry of a conversation list, as in Messages: name in black type, the last message below,
 * the time on the right and a dot while unread. With [selected] not null the list is in
 * selection mode and a check box leads the row.
 */
@Composable
fun MessageRow(
    title: String,
    text: String,
    time: String,
    onClick: () -> Unit,
    unread: Boolean = false,
    selected: Boolean? = null,
) {
    val action = if (selected != null) {
        Modifier.toggleable(value = selected, role = Role.Checkbox, interactionSource = null, indication = null) { onClick() }
    } else {
        Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
    }
    ListRow(action, minHeight = 72.dp) {
        if (selected != null) {
            CheckboxMMD(checked = selected, onCheckedChange = null)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            TextMMD(text = title, style = KitType.Label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            TextMMD(
                text = text,
                modifier = Modifier.padding(top = 6.dp),
                style = KitType.LabelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.widthIn(min = 60.dp), horizontalAlignment = Alignment.End) {
            TextMMD(text = time, style = KitType.Caption, maxLines = 1, textAlign = TextAlign.End)
            Box(Modifier.padding(top = 8.dp).size(14.dp)) {
                if (unread) Box(Modifier.size(14.dp).background(Ink, CircleShape))
            }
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
                TextMMD(
                    text = detail,
                    modifier = Modifier.padding(top = 4.dp),
                    style = KitType.LabelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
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
            modifier = Modifier.width(64.dp).padding(top = 3.dp, end = 8.dp),
            style = KitType.LabelSmall,
            maxLines = 2,
        )
        Column(Modifier.weight(1f)) {
            TextMMD(text = title, style = KitType.Label, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (detail != null) {
                TextMMD(
                    text = detail,
                    modifier = Modifier.padding(top = 4.dp),
                    style = KitType.LabelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
