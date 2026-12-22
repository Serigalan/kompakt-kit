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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
    private val messages = mutableStateListOf<Message>()
    private var holds by mutableIntStateOf(0)
    private var serial = 0

    /** The message to be seen now: none under a sheet, and none that waits while something [holds] it. */
    internal val message: Message?
        get() = if (sheet != null) null else messages.firstOrNull { holds == 0 || !it.waits }

    val sheetShown: Boolean get() = sheet != null

    fun show(content: @Composable () -> Unit) {
        sheet = content
    }

    fun dismiss() {
        sheet = null
    }

    /**
     * Shows [text] at the foot of the screen for a few seconds, with an optional action, in place
     * of the message shown there. While a sheet is open or the screen has a [HoldMessages], it
     * comes after that. With [waits] false it only waits for sheets: for a message about the very
     * thing that holds the others back.
     */
    fun tell(text: String, action: String? = null, waits: Boolean = true, onAction: (() -> Unit)? = null) {
        val new = Message(text, action, onAction, waits, ++serial)
        val shown = messages.indexOf(message)
        if (shown >= 0 && (holds == 0 || !waits)) messages[shown] = new else messages += new
    }

    internal fun done(message: Message) {
        messages -= message
    }

    internal fun hold(on: Boolean) {
        holds += if (on) 1 else -1
    }

    internal class Message(val text: String, val action: String?, val onAction: (() -> Unit)?, val waits: Boolean, val serial: Int)
}

val LocalOverlays = staticCompositionLocalOf<Overlays> { error("No AppFrame around this screen") }

/**
 * Belongs beside something at the foot of a screen that waits for an answer, such as a question
 * with its buttons: messages, which would cover it, are shown once it is gone.
 */
@Composable
fun HoldMessages() {
    val overlays = LocalOverlays.current
    DisposableEffect(overlays) {
        overlays.hold(true)
        onDispose { overlays.hold(false) }
    }
}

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

/** Questions with two answers, each asked in one call; made with [rememberAsk]. */
class Ask internal constructor(private val overlays: Overlays, private val cancel: String) {
    private var question: (@Composable () -> Unit)? = null

    /**
     * Asks with a [ConfirmSheet]. [confirm] names what is done, such as "Delete", and [text] what
     * it is done to when the title does not; the other answer is "Cancel" unless [dismiss] says
     * more, such as "Keep writing". The sheet is gone before [onConfirm] runs.
     */
    operator fun invoke(title: String, confirm: String, text: String? = null, dismiss: String = cancel, onConfirm: () -> Unit) {
        val sheet: @Composable () -> Unit = {
            ConfirmSheet(
                title = title,
                text = text,
                confirm = confirm,
                onConfirm = {
                    withdraw()
                    onConfirm()
                },
                dismiss = dismiss,
                onDismiss = ::withdraw,
            )
        }
        question = sheet
        overlays.show(sheet)
    }

    /** Takes the question away, but nothing else that has come in its place. */
    internal fun withdraw() {
        if (question != null && overlays.sheet === question) overlays.dismiss()
        question = null
    }
}

/**
 * For asking before something that cannot be taken back: `ask("Delete draft?", "Delete") { … }`.
 * A question goes away with the screen that asked it, as when a call comes in.
 */
@Composable
fun rememberAsk(): Ask {
    val overlays = LocalOverlays.current
    val cancel = stringResource(R.string.kit_cancel)
    val ask = remember(overlays, cancel) { Ask(overlays, cancel) }
    DisposableEffect(ask) { onDispose { ask.withdraw() } }
    return ask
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
 * 4 seconds or with a tap. It lies over the screen, so that no list has to be laid out again,
 * and never over a question: the 4 seconds start once it can be seen.
 */
@Composable
internal fun MessageBar(overlays: Overlays, modifier: Modifier = Modifier) {
    val message = overlays.message ?: return
    LaunchedEffect(message.serial) {
        delay(4_000)
        overlays.done(message)
    }
    Row(
        modifier
            .fillMaxWidth()
            .background(Ink)
            .clickable(interactionSource = null, indication = null) { overlays.done(message) }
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
                        overlays.done(message)
                        message.onAction?.invoke()
                    }
                    .padding(horizontal = 8.dp, vertical = 16.dp),
                style = KitType.BodySmall.copy(color = Paper, fontWeight = FontWeight.Black, textDecoration = TextDecoration.Underline),
            )
        }
    }
}
