package com.serigalan.kompakt.kit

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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import kotlinx.coroutines.delay

/**
 * Things shown above the screen: one bottom sheet at a time and a short message at
 * the foot. [AppFrame] draws them; screens reach them through [LocalOverlays].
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

    /** Shows [text] at the foot of the screen for a few seconds, with an optional action. */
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
    GlyphButton(Glyphs.Close, description, onClose, modifier, outlined = false)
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
 * The message of [Overlays.tell], as in Messages: white on black at the foot of the screen, gone after
 * 4 seconds or with a tap. It lies over the screen, so that no list has to be laid out again.
 */
@Composable
internal fun MessageBar(overlays: Overlays, modifier: Modifier = Modifier) {
    val message = overlays.message ?: return
    LaunchedEffect(message.serial) {
        delay(4_000)
        if (overlays.message === message) overlays.message = null
    }
    Row(
        modifier
            .fillMaxWidth()
            .background(Ink)
            .clickable(interactionSource = null, indication = null) { if (overlays.message === message) overlays.message = null }
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextMMD(
            text = message.text,
            modifier = Modifier.weight(1f).padding(vertical = 16.dp),
            style = KitType.BodySmall.copy(color = Paper),
        )
        val action = message.action
        if (action != null) {
            Spacer(Modifier.width(8.dp))
            TextMMD(
                text = action,
                modifier = Modifier
                    .clickable(role = Role.Button, interactionSource = null, indication = null) {
                        overlays.message = null
                        message.onAction?.invoke()
                    }
                    .padding(horizontal = 8.dp, vertical = 16.dp),
                style = KitType.BodySmall.copy(color = Paper, fontWeight = FontWeight.Black, textDecoration = TextDecoration.Underline),
            )
        }
    }
}
