package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
    /** An outlined button that is not available is drawn dotted; leave other actions out instead. */
    val enabled: Boolean = true,
    val style: Style = if (label != null) Style.OUTLINED else Style.ICON,
    val onClick: () -> Unit,
) {
    enum class Style {
        /** A bare 30 dp icon in a 48 dp box, like search or settings. */
        ICON,

        /** A small outlined button, for steps such as chapters. */
        OUTLINED,

        /** The filled black square of "new message": the one main action of a screen. */
        FILLED,
    }
}

/** The back arrow as the left action of a header. */
@Composable
fun backAction(onBack: () -> Unit): HeaderAction = HeaderAction(Glyphs.Back, stringResource(R.string.kit_back), onClick = onBack)

/**
 * Top bar as in Sotto (after Messages): 64 dp high, an optional action on the left, the title in
 * 24 sp bold with an optional small [label] above it (as "SMS" above a name in Messages),
 * actions on the right and a 3 dp line below.
 */
@Composable
fun Header(
    title: String,
    label: String? = null,
    left: HeaderAction? = null,
    actions: List<HeaderAction> = emptyList(),
    onTitle: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (left?.style) {
                null -> Spacer(Modifier.width(12.dp))
                HeaderAction.Style.ICON -> {
                    HeaderButton(left)
                    Spacer(Modifier.width(4.dp))
                }
                else -> {
                    Spacer(Modifier.width(8.dp))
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
                if (label != null) {
                    TextMMD(text = label, style = KitType.Caption.copy(lineHeight = 19.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextMMD(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = KitType.Title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            actions.forEachIndexed { i, action ->
                if (action.style == HeaderAction.Style.OUTLINED) Spacer(Modifier.width(8.dp))
                HeaderButton(action)
                if (i == actions.lastIndex && action.style == HeaderAction.Style.OUTLINED) Spacer(Modifier.width(8.dp))
            }
            if (actions.isEmpty()) Spacer(Modifier.width(12.dp))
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
            if (action.icon != null) Icon(action.icon, contentDescription = null, tint = Ink, modifier = Modifier.size(30.dp))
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
                    Box(Modifier.size(42.dp).background(Ink, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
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
            val color = if (filled && action.enabled) Paper else Ink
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
