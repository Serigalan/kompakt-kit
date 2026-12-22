package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD

/** A button in the [Header]. */
class HeaderAction(
    val icon: ImageVector?,
    val description: String,
    /** Short text next to the icon, such as "C3"; makes it an outlined button. */
    val label: String? = null,
    /** Text before the icon, for forward buttons: "C3 →". */
    val labelFirst: Boolean = false,
    val enabled: Boolean = true,
    val style: Style = if (label != null) Style.OUTLINED else Style.ICON,
    val onClick: () -> Unit,
) {
    enum class Style {
        /** A bare 30 dp icon in a 48 dp box, like search or settings. */
        ICON,

        /** A small outlined button, for steps such as chapters. */
        OUTLINED,

        /** The main action of a screen: a black square with an icon ("new message"), or a filled button with a word ("Save"). */
        FILLED,
    }
}

/** The back arrow as the left action of a header. */
@Composable
fun backAction(onBack: () -> Unit): HeaderAction = HeaderAction(Glyphs.Back, stringResource(R.string.kit_back), onClick = onBack)

/**
 * Top bar as in Messages: 67 dp high, an optional action on the left, the title (25 sp black, or
 * 21 sp where it would be cut off) with an optional small [subtitle] below, actions on the right
 * and a 3 dp line below.
 */
@Composable
fun Header(
    title: String,
    subtitle: String? = null,
    left: HeaderAction? = null,
    actions: List<HeaderAction> = emptyList(),
    onTitle: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(67.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (left?.style) {
                null -> Spacer(Modifier.width(16.dp))
                HeaderAction.Style.ICON -> {
                    Spacer(Modifier.width(6.dp))
                    HeaderButton(left)
                    Spacer(Modifier.width(6.dp))
                }
                else -> {
                    Spacer(Modifier.width(12.dp))
                    HeaderButton(left)
                    Spacer(Modifier.width(10.dp))
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (onTitle != null) {
                            Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onTitle)
                        } else Modifier,
                    ),
                verticalArrangement = Arrangement.Center,
            ) {
                BoxWithConstraints {
                    // Measured rather than tried out on the screen, so that e-ink draws it once.
                    val measurer = rememberTextMeasurer(cacheSize = 1)
                    val fits = remember(title, constraints.maxWidth) {
                        measurer.measure(title, KitType.Title, softWrap = false, maxLines = 1).size.width <= constraints.maxWidth
                    }
                    TextMMD(
                        text = title,
                        modifier = Modifier.semantics { heading() },
                        style = if (fits) KitType.Title else KitType.Label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (subtitle != null) {
                    TextMMD(text = subtitle, style = KitType.Caption.copy(lineHeight = 18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            actions.forEachIndexed { i, action ->
                // Icons bring their own room for the finger; buttons with a word need it added.
                val word = action.label != null
                if (word) Spacer(Modifier.width(8.dp))
                HeaderButton(action)
                if (i == actions.lastIndex) Spacer(Modifier.width(if (word) 16.dp else 6.dp))
            }
            if (actions.isEmpty()) Spacer(Modifier.width(16.dp))
        }
        Rule()
    }
}

/** The top of a search page, as in Messages: back, and the search field in place of the title. */
@Composable
fun SearchHeader(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    onBack: () -> Unit,
    autoFocus: Boolean = false,
    onSearch: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Row(Modifier.fillMaxWidth().height(67.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(6.dp))
            GlyphButton(Glyphs.Back, stringResource(R.string.kit_back), onBack, outlined = false)
            Spacer(Modifier.width(6.dp))
            SearchPill(value, onValueChange, hint, Modifier.weight(1f), autoFocus, onSearch)
            Spacer(Modifier.width(12.dp))
        }
        Rule()
    }
}

@Composable
private fun HeaderButton(action: HeaderAction) {
    when (action.style) {
        HeaderAction.Style.ICON -> Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(
                    enabled = action.enabled,
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = action.onClick,
                )
                .semantics { contentDescription = action.description },
            contentAlignment = Alignment.Center,
        ) {
            if (action.icon != null) {
                Icon(action.icon, contentDescription = null, tint = if (action.enabled) Ink else Faint, modifier = Modifier.size(30.dp))
            }
        }
        HeaderAction.Style.FILLED -> {
            if (action.label == null && action.icon != null) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clickable(
                            enabled = action.enabled,
                            interactionSource = null,
                            indication = null,
                            role = Role.Button,
                            onClick = action.onClick,
                        )
                        .semantics { contentDescription = action.description },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(42.dp).background(if (action.enabled) Ink else Faint, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                        Icon(action.icon, contentDescription = null, tint = Paper, modifier = Modifier.size(26.dp))
                    }
                }
            } else {
                StepButton(action, filled = true)
            }
        }
        HeaderAction.Style.OUTLINED -> StepButton(action, filled = false)
    }
}

/** Small button with a label and a glyph before or after it: "← C1", "C3 →". */
@Composable
private fun StepButton(action: HeaderAction, filled: Boolean) {
    val content = @Composable {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val color = when {
                filled -> Paper
                action.enabled -> Ink
                else -> Faint
            }
            val glyph = @Composable {
                if (action.icon != null) Icon(action.icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            val label = action.label
            if (!action.labelFirst || label == null) glyph()
            if (label != null) {
                if (!action.labelFirst && action.icon != null) Spacer(Modifier.width(4.dp))
                TextMMD(text = label, style = KitType.Label.copy(color = color), maxLines = 1)
                if (action.labelFirst) {
                    Spacer(Modifier.width(4.dp))
                    glyph()
                }
            }
        }
    }
    StepFrame(filled = filled, enabled = action.enabled, description = action.description, onClick = action.onClick, content = content)
}
