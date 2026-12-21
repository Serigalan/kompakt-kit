package com.serigalan.kompakt.kit

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import kotlinx.coroutines.delay

/**
 * Things shown above the screen: one bottom sheet at a time and a short message above the tab
 * bar. [AppFrame] draws them; screens reach them through [LocalOverlays].
 */
@Stable
class Overlays {
    internal var sheet by mutableStateOf<(@Composable () -> Unit)?>(null)
        private set
    internal var message by mutableStateOf<Message?>(null)
    private var serial = 0

    val sheetShown: Boolean get() = sheet != null

    fun show(content: @Composable () -> Unit) {
        sheet = content
    }

    fun dismiss() {
        sheet = null
    }

    /** Shows [text] above the tab bar for a few seconds, with an optional action. */
    fun tell(text: String, action: String? = null, onAction: (() -> Unit)? = null) {
        message = Message(text, action, onAction, ++serial)
    }

    internal class Message(val text: String, val action: String?, val onAction: (() -> Unit)?, val serial: Int)
}

val LocalOverlays = staticCompositionLocalOf<Overlays> { error("No AppFrame around this screen") }

/**
 * Panel that comes up from the bottom, as Messages' dialogs do: white, with a 3 dp line on top.
 * Taps beside it close it.
 */
@Composable
fun BottomSheet(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Paper)
            // Taps on the sheet must not reach the layer behind it, which closes the sheet.
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Rule()
        content()
    }
}

/** Close button in the top right corner of a sheet. */
@Composable
private fun SheetClose(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.kit_close)
    GlyphButton(Glyphs.Close, description, onClose, modifier, outlined = false, size = 48.dp)
}

/**
 * Question with two answers, as in Messages: title and text on the left, the confirming
 * answer as a filled button and the other one outlined below it.
 */
@Composable
fun ConfirmSheet(
    title: String,
    text: String?,
    confirm: String,
    onConfirm: () -> Unit,
    dismiss: String,
    onDismiss: () -> Unit,
) {
    BottomSheet {
        Row(verticalAlignment = Alignment.Top) {
            TextMMD(
                text = title,
                modifier = Modifier.weight(1f).padding(start = 12.dp, top = 22.dp, bottom = 9.dp).semantics { heading() },
                style = KitType.Title,
            )
            SheetClose(onDismiss, Modifier.padding(top = 14.dp, end = 2.dp))
        }
        if (text != null) {
            TextMMD(text = text, modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp), style = KitType.Body)
        }
        PrimaryButton(confirm, onConfirm, Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 12.dp))
        SecondaryButton(dismiss, onDismiss, Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 12.dp))
        Spacer(Modifier.padding(bottom = 12.dp))
    }
}

/** A notice with an icon, centred, as Messages shows a warning; closed with the cross. */
@Composable
fun InfoSheet(title: String, text: String?, onClose: () -> Unit, icon: ImageVector = Glyphs.Warning) {
    BottomSheet {
        Box(Modifier.fillMaxWidth()) {
            SheetClose(onClose, Modifier.align(Alignment.TopEnd).padding(end = 6.dp))
            Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(28.dp))
                TextMMD(
                    text = title,
                    modifier = Modifier.padding(horizontal = 12.dp).padding(top = 12.dp).semantics { heading() },
                    style = KitType.Title,
                    textAlign = TextAlign.Center,
                )
                if (text != null) {
                    TextMMD(
                        text = text,
                        modifier = Modifier.padding(horizontal = 12.dp).padding(top = 4.dp),
                        style = KitType.Body.copy(lineHeight = 24.sp),
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.padding(bottom = 24.dp))
            }
        }
    }
}

/**
 * A short word that something happened, as in Sotto: one bordered box low on the screen,
 * without shadow or animation, so the display draws it and takes it away cleanly. It goes after
 * a moment (longer when it offers an action such as "Undo") or with a tap.
 */
@Composable
internal fun Notice(overlays: Overlays, modifier: Modifier = Modifier) {
    val message = overlays.message ?: return
    LaunchedEffect(message.serial) {
        delay(if (message.action != null) 4_000 else 2_500)
        if (overlays.message === message) overlays.message = null
    }
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .padding(horizontal = 24.dp)
            .background(Paper, shape)
            .border(2.dp, Ink, shape)
            .clickable(interactionSource = null, indication = null) { if (overlays.message === message) overlays.message = null }
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextMMD(text = message.text, style = KitType.Label, textAlign = TextAlign.Center)
        val action = message.action
        if (action != null) {
            TextMMD(
                text = action,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable(role = Role.Button, interactionSource = null, indication = null) {
                        overlays.message = null
                        message.onAction?.invoke()
                    }
                    .padding(vertical = 6.dp, horizontal = 12.dp),
                style = KitType.Label.copy(textDecoration = TextDecoration.Underline),
            )
        }
    }
}
