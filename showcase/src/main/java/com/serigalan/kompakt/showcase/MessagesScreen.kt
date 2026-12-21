package com.serigalan.kompakt.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.serigalan.kompakt.kit.ConfirmSheet
import com.serigalan.kompakt.kit.EmptyState
import com.serigalan.kompakt.kit.Glyphs
import com.serigalan.kompakt.kit.Header
import com.serigalan.kompakt.kit.HeaderAction
import com.serigalan.kompakt.kit.LocalOverlays
import com.serigalan.kompakt.kit.MessageRow
import com.serigalan.kompakt.kit.PagedList
import com.serigalan.kompakt.kit.rememberPagedState

class Conversation(val id: Int, val name: String, val text: String, val time: String, val unread: Boolean)

/** Reads the demo conversations, written as "name|text|time|unread" lines. */
fun conversations(lines: Array<String>): List<Conversation> = lines.mapIndexed { i, line ->
    val parts = line.split('|')
    Conversation(i, parts[0], parts[1], parts[2], parts.getOrNull(3) == "1")
}

/** A conversation list in the manner of Messages, with a selection mode for deleting. */
@Composable
fun MessagesScreen(demo: Demo) {
    val overlays = LocalOverlays.current
    val context = LocalContext.current
    val list = demo.conversations ?: conversations(context.resources.getStringArray(R.array.demo_conversations)).also { demo.conversations = it }
    var selection by remember { mutableStateOf<Set<Int>?>(null) }
    val chosen = selection
    val deleteTitle = stringResource(R.string.delete_title)
    val newMessage = stringResource(R.string.new_message)
    val demoOnly = stringResource(R.string.demo_only)

    Column(Modifier.fillMaxSize()) {
        if (chosen == null) {
            Header(
                title = stringResource(R.string.messages_title),
                actions = listOf(
                    HeaderAction(Glyphs.Edit, stringResource(R.string.select)) { selection = emptySet() },
                    HeaderAction(Glyphs.Add, newMessage, style = HeaderAction.Style.FILLED) { overlays.tell(demoOnly) },
                ),
            )
        } else {
            val deleteText = pluralStringResource(R.plurals.delete_text, chosen.size, chosen.size)
            val delete = stringResource(R.string.delete)
            val cancel = stringResource(R.string.cancel)
            val deleted = pluralStringResource(R.plurals.deleted, chosen.size, chosen.size)
            val undo = stringResource(R.string.undo)
            Header(
                title = pluralStringResource(R.plurals.selected, chosen.size, chosen.size),
                left = HeaderAction(Glyphs.Close, stringResource(R.string.cancel)) { selection = null },
                actions = listOf(
                    HeaderAction(Glyphs.Delete, delete, enabled = chosen.isNotEmpty()) {
                        overlays.show {
                            ConfirmSheet(
                                title = deleteTitle,
                                text = deleteText,
                                confirm = delete,
                                onConfirm = {
                                    val before = list
                                    demo.conversations = list.filter { it.id !in chosen }
                                    selection = null
                                    overlays.dismiss()
                                    overlays.tell(deleted, undo) { demo.conversations = before }
                                },
                                dismiss = cancel,
                                onDismiss = { overlays.dismiss() },
                            )
                        }
                    },
                ),
            )
        }
        if (list.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.empty_title),
                icon = Glyphs.Message,
                text = stringResource(R.string.empty_text),
                action = stringResource(R.string.restore),
                onAction = { demo.conversations = null },
            )
        } else {
            val state = rememberPagedState()
            PagedList(state, inset = false) {
                list.forEach { c ->
                    MessageRow(
                        title = c.name,
                        text = c.text,
                        time = c.time,
                        unread = c.unread,
                        selected = chosen?.let { c.id in it },
                        onClick = {
                            if (chosen != null) {
                                selection = if (c.id in chosen) chosen - c.id else chosen + c.id
                            } else {
                                overlays.tell(context.getString(R.string.opened, c.name))
                            }
                        },
                    )
                }
            }
        }
    }
}
