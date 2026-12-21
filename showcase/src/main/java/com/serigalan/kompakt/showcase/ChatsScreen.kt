package com.serigalan.kompakt.showcase

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.text.TextMMD
import com.serigalan.kompakt.kit.ActionRow
import com.serigalan.kompakt.kit.ConfirmSheet
import com.serigalan.kompakt.kit.ConversationRow
import com.serigalan.kompakt.kit.EmptyState
import com.serigalan.kompakt.kit.FolderRow
import com.serigalan.kompakt.kit.Glyphs
import com.serigalan.kompakt.kit.Header
import com.serigalan.kompakt.kit.HeaderAction
import com.serigalan.kompakt.kit.KitType
import com.serigalan.kompakt.kit.LocalOverlays
import com.serigalan.kompakt.kit.NavStack
import com.serigalan.kompakt.kit.PagedList
import com.serigalan.kompakt.kit.PagedRows
import com.serigalan.kompakt.kit.SearchHeader
import com.serigalan.kompakt.kit.SectionHeading
import com.serigalan.kompakt.kit.StatusLine
import com.serigalan.kompakt.kit.backAction
import com.serigalan.kompakt.kit.pagedItem
import com.serigalan.kompakt.kit.rememberPagedState

data class Conversation(
    val id: Int,
    val name: String,
    val text: String,
    val time: String,
    val unread: Boolean,
    val pinned: Boolean,
    val archived: Boolean,
    /** Someone unknown wrote first, and the conversation waits to be accepted. */
    val request: Boolean,
)

/** Reads the demo conversations, written as "name|text|time|flags" lines (u unread, p pinned, a archived, r request). */
fun conversations(lines: Array<String>): List<Conversation> = lines.mapIndexed { i, line ->
    val parts = line.split('|')
    val flags = parts.getOrElse(3) { "" }
    Conversation(i, parts[0], parts[1], parts[2], 'u' in flags, 'p' in flags, 'a' in flags, 'r' in flags)
}

/** The demo conversations, read from the resources the first time. */
fun Demo.chats(context: Context): List<Conversation> =
    conversations ?: conversations(context.resources.getStringArray(R.array.demo_conversations)).also { conversations = it }

private fun Demo.update(id: Int, change: (Conversation) -> Conversation) {
    conversations = conversations?.map { if (it.id == id) change(it) else it }
}

/** Pinned conversations first, the rest in the order of the list. */
private fun List<Conversation>.ordered(): List<Conversation> = filter { it.pinned } + filterNot { it.pinned }

/**
 * The conversation list as in Sotto: whole rows a page at a time, pinned conversations closed
 * off by a solid line, the archive as the last row, a long press for what can be done with a
 * conversation, and the state of the connection at the foot. With [archive] it is the archive.
 */
@Composable
fun ChatsScreen(nav: NavStack<Screen>, demo: Demo, archive: Boolean = false) {
    val overlays = LocalOverlays.current
    val context = LocalContext.current
    val all = demo.chats(context)
    val list = all.filter { it.archived == archive }.ordered()
    val archived = if (archive) 0 else all.count { it.archived }
    val demoOnly = stringResource(R.string.demo_only)
    val request = stringResource(R.string.request)
    val connected = stringResource(R.string.connected)

    Column(Modifier.fillMaxSize()) {
        if (archive) {
            Header(title = stringResource(R.string.archived), left = backAction { nav.back() })
        } else {
            Header(
                title = stringResource(R.string.messages),
                actions = listOf(
                    HeaderAction(Glyphs.Search, stringResource(R.string.search)) { nav.open(Screen.Search) },
                    HeaderAction(Glyphs.Settings, stringResource(R.string.settings)) { nav.open(Screen.Settings) },
                    HeaderAction(Glyphs.Add, stringResource(R.string.new_message), style = HeaderAction.Style.FILLED) {
                        // With every conversation deleted, the plus brings the examples back.
                        if (all.isEmpty()) demo.conversations = null else overlays.tell(demoOnly)
                    },
                ),
            )
        }
        Box(Modifier.weight(1f)) {
            if (list.isEmpty() && archived == 0) {
                EmptyState(stringResource(if (archive) R.string.archive_empty else R.string.empty_text))
            } else {
                val rows = list.size + if (archived > 0) 1 else 0
                PagedRows(rows, key = { list.getOrNull(it)?.id ?: "archive" }) { i ->
                    if (i == list.size) {
                        FolderRow(stringResource(R.string.archived), "$archived") { nav.open(Screen.Archive) }
                    } else {
                        val chat = list[i]
                        ConversationRow(
                            title = chat.name,
                            text = if (chat.request) "$request · ${chat.text}" else chat.text,
                            time = chat.time,
                            unread = chat.unread,
                            onClick = {
                                demo.update(chat.id) { it.copy(unread = false) }
                                overlays.tell(context.getString(R.string.opened, chat.name))
                            },
                            onLongClick = { nav.open(Screen.ChatActions(chat.id)) },
                            ruleBelow = chat.pinned && list.getOrNull(i + 1)?.pinned != true,
                        )
                    }
                }
            }
        }
        if (!archive && demo.offline) {
            StatusLine(stringResource(R.string.status_offline)) {
                demo.offline = false
                overlays.tell(connected)
            }
        }
    }
}

/** What can be done with a conversation: a page of its own, not a pop-up, as in Sotto. */
@Composable
fun ChatActionsScreen(nav: NavStack<Screen>, demo: Demo, id: Int) {
    val overlays = LocalOverlays.current
    val context = LocalContext.current
    val chat = demo.chats(context).firstOrNull { it.id == id }
    if (chat == null) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val undo = stringResource(R.string.undo)
    val delete = stringResource(R.string.delete)
    val deleteTitle = stringResource(R.string.delete_title)
    val deleteText = stringResource(R.string.delete_text, chat.name)
    val cancel = stringResource(R.string.cancel)
    Column(Modifier.fillMaxSize()) {
        Header(title = chat.name, left = backAction { nav.back() })
        PagedList(rememberPagedState(), inset = false) {
            if (!chat.archived) {
                ActionRow(stringResource(if (chat.unread) R.string.mark_read else R.string.mark_unread), onClick = {
                    demo.update(id) { it.copy(unread = !it.unread) }
                    nav.back()
                })
                ActionRow(stringResource(if (chat.pinned) R.string.unpin else R.string.pin), onClick = {
                    demo.update(id) { it.copy(pinned = !it.pinned) }
                    nav.back()
                })
            }
            ActionRow(stringResource(if (chat.archived) R.string.unarchive else R.string.archive), onClick = {
                demo.update(id) { it.copy(archived = !it.archived, pinned = false) }
                nav.back()
                overlays.tell(context.getString(if (chat.archived) R.string.unarchived_one else R.string.archived_one, chat.name))
            })
            ActionRow(delete, onClick = {
                overlays.show {
                    ConfirmSheet(
                        title = deleteTitle,
                        text = deleteText,
                        confirm = delete,
                        onConfirm = {
                            overlays.dismiss()
                            val before = demo.conversations
                            demo.conversations = before?.filter { it.id != id }
                            nav.back()
                            overlays.tell(context.getString(R.string.deleted_one, chat.name), undo) { demo.conversations = before }
                        },
                        dismiss = cancel,
                        onDismiss = { overlays.dismiss() },
                    )
                }
            })
        }
    }
}

/** Search over names and messages, as in Messages: the field in the header and the hits in groups. */
@Composable
fun SearchScreen(nav: NavStack<Screen>, demo: Demo) {
    val overlays = LocalOverlays.current
    val context = LocalContext.current
    val all = demo.chats(context)
    val search = stringResource(R.string.search)
    Column(Modifier.fillMaxSize()) {
        SearchHeader(demo.query, { demo.query = it }, hint = search, onBack = { nav.back() })
        val query = demo.query.trim()
        if (query.isEmpty()) return@Column
        val names = all.filter { it.name.contains(query, ignoreCase = true) }
        val texts = all.filter { it.text.contains(query, ignoreCase = true) }
        if (names.isEmpty() && texts.isEmpty()) {
            TextMMD(text = stringResource(R.string.no_results), modifier = Modifier.padding(16.dp), style = KitType.Body)
            return@Column
        }
        val open = { chat: Conversation -> overlays.tell(context.getString(R.string.opened, chat.name)) }
        PagedList(rememberPagedState(query), inset = false) {
            if (names.isNotEmpty()) {
                SectionHeading(stringResource(R.string.search_chats))
                names.forEach { chat -> Hit(chat) { open(chat) } }
            }
            if (texts.isNotEmpty()) {
                SectionHeading(stringResource(R.string.search_messages))
                texts.forEach { chat -> Hit(chat) { open(chat) } }
            }
        }
    }
}

/** A hit looks like the conversation it leads to. */
@Composable
private fun Hit(chat: Conversation, onClick: () -> Unit) {
    Box(Modifier.pagedItem(before = 0.dp).height(72.dp)) {
        ConversationRow(chat.name, chat.text, chat.time, onClick, unread = chat.unread)
    }
}
