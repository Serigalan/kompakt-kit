package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.text.TextMMD

/** Button sizes of Mudita's Messages: height, corner radius, side padding and icon gap. */
enum class ButtonSize(val height: Dp, val radius: Dp, val padding: Dp, val gap: Dp) {
    LARGE(56.dp, 12.dp, 24.dp, 8.dp),
    MEDIUM(48.dp, 12.dp, 18.dp, 8.dp),
    SMALL(36.dp, 8.dp, 10.dp, 6.dp);

    /** Regular weight, as Sotto's buttons have it. */
    val text: TextStyle get() = if (this == SMALL) KitType.BodySmall else KitType.Body
}

/**
 * The frame of a button: filled black, or a 2 dp black outline. A button that cannot be used
 * is never grey: it loses its fill and its outline is dotted, like the arrows of the page bar.
 */
fun Modifier.buttonFrame(filled: Boolean, enabled: Boolean, radius: Dp): Modifier =
    if (filled && enabled) {
        background(Ink, RoundedCornerShape(radius))
    } else {
        drawBehind {
            val stroke = 2.dp.toPx()
            drawRoundRect(
                Ink,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = CornerRadius(radius.toPx() - stroke / 2),
                style = Stroke(
                    width = stroke,
                    pathEffect = if (enabled) null else PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())),
                ),
            )
        }
    }

/** Filled black button for the main action, such as "Delete" in a confirmation; outlined until it can be used. */
@Composable
fun PrimaryButton(
    label: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.LARGE,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    description: String? = null,
) = KitButton(filled = true, label, onClick, modifier, size, icon, enabled, description)

/** Button with a 2 dp black outline for every other action. */
@Composable
fun SecondaryButton(
    label: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.LARGE,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    description: String? = null,
) = KitButton(filled = false, label, onClick, modifier, size, icon, enabled, description)

@Composable
private fun KitButton(
    filled: Boolean,
    label: String?,
    onClick: () -> Unit,
    modifier: Modifier,
    size: ButtonSize,
    icon: ImageVector?,
    enabled: Boolean,
    description: String?,
) {
    val shape = RoundedCornerShape(size.radius)
    val content = if (filled && enabled) Paper else Ink
    Row(
        modifier = modifier
            .heightIn(min = size.height)
            .clip(shape)
            .buttonFrame(filled, enabled, size.radius)
            .clickable(enabled = enabled, role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
            .padding(horizontal = size.padding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
            if (label != null) Spacer(Modifier.width(size.gap))
        }
        if (label != null) {
            TextMMD(text = label, style = size.text.copy(color = content), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Square button with a glyph in a 48 dp tap target, like Sotto's send button: a 40 dp outlined
 * box with a 24 dp glyph, filled when it is the main action, or a bare 30 dp glyph.
 */
@Composable
fun GlyphButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = true,
    filled: Boolean = false,
    enabled: Boolean = true,
    size: Dp = 40.dp,
) {
    Box(
        modifier = modifier
            .size(maxOf(size, 48.dp))
            .clickable(enabled = enabled, role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (outlined || filled) {
            Box(Modifier.size(size).buttonFrame(filled, enabled, 11.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = if (filled && enabled) Paper else Ink, modifier = Modifier.size(24.dp))
            }
        } else {
            Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(30.dp))
        }
    }
}

/** Full-width outlined button with a label, an optional second line and glyphs. */
@Composable
fun WideButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    leading: ImageVector? = null,
    trailing: ImageVector? = Glyphs.Next,
    maxLines: Int = 2,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .buttonFrame(filled = false, enabled = true, radius = 12.dp)
            .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, tint = Ink, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            TextMMD(text = label, style = KitType.Label, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
            if (detail != null) {
                TextMMD(
                    text = detail,
                    modifier = Modifier.padding(top = 2.dp),
                    style = KitType.BodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Icon(trailing, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
        }
    }
}

/** A label between two arrow buttons, for stepping through months, weeks or days. */
@Composable
fun StepBar(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    previousDescription: String,
    nextDescription: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlyphButton(Glyphs.Previous, previousDescription, onPrevious)
        TextMMD(
            text = label,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            style = KitType.Label,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        GlyphButton(Glyphs.Next, nextDescription, onNext)
    }
}

/** Frame of a small button around free content, as used by the header's step buttons. */
@Composable
internal fun StepFrame(
    filled: Boolean,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val size = ButtonSize.SMALL
    val shape = RoundedCornerShape(size.radius)
    Box(
        modifier = Modifier
            .heightIn(min = size.height)
            .clip(shape)
            .buttonFrame(filled, enabled, size.radius)
            .clickable(enabled = enabled, role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = size.padding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
