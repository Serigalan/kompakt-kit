package com.serigalan.kompakt.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import com.serigalan.kompakt.kit.ButtonSize
import com.serigalan.kompakt.kit.CheckRow
import com.serigalan.kompakt.kit.ChoiceRow
import com.serigalan.kompakt.kit.DatePicker
import com.serigalan.kompakt.kit.EmptyState
import com.serigalan.kompakt.kit.EntryRow
import com.serigalan.kompakt.kit.GlyphButton
import com.serigalan.kompakt.kit.Glyphs
import com.serigalan.kompakt.kit.Header
import com.serigalan.kompakt.kit.HeaderAction
import com.serigalan.kompakt.kit.InfoSheet
import com.serigalan.kompakt.kit.Ink
import com.serigalan.kompakt.kit.InputField
import com.serigalan.kompakt.kit.InputRow
import com.serigalan.kompakt.kit.KitType
import com.serigalan.kompakt.kit.LocalOverlays
import com.serigalan.kompakt.kit.MenuRow
import com.serigalan.kompakt.kit.NavStack
import com.serigalan.kompakt.kit.PageText
import com.serigalan.kompakt.kit.PagedList
import com.serigalan.kompakt.kit.PrimaryButton
import com.serigalan.kompakt.kit.RowList
import com.serigalan.kompakt.kit.SearchPill
import com.serigalan.kompakt.kit.SecondaryButton
import com.serigalan.kompakt.kit.SectionHeading
import com.serigalan.kompakt.kit.SwitchRow
import com.serigalan.kompakt.kit.TimePicker
import com.serigalan.kompakt.kit.VolumeKeys
import com.serigalan.kompakt.kit.WideButton
import com.serigalan.kompakt.kit.backAction
import com.serigalan.kompakt.kit.pagedItem
import com.serigalan.kompakt.kit.rememberAsk
import com.serigalan.kompakt.kit.rememberPagedState

/** The page behind the settings icon, as in Messages; here it also leads to every building block. */
@Composable
fun SettingsScreen(nav: NavStack<Screen>) {
    Column(Modifier.fillMaxSize()) {
        Header(title = stringResource(R.string.settings), left = backAction { nav.back() })
        PagedList(rememberPagedState(), inset = false) {
            MenuRow(stringResource(Section.GENERAL.title), onClick = { nav.open(Screen.Page(Section.GENERAL)) })
            SectionHeading(stringResource(R.string.building_blocks))
            MenuRow(stringResource(R.string.page_reading), onClick = { nav.open(Screen.Reading) })
            MenuRow(stringResource(R.string.page_calendar), onClick = { nav.open(Screen.Calendar) })
            Section.entries.filter { it != Section.GENERAL }.forEach { section ->
                MenuRow(stringResource(section.title), onClick = { nav.open(Screen.Page(section)) })
            }
        }
    }
}

@Composable
fun SectionScreen(nav: NavStack<Screen>, settings: Settings, demo: Demo, section: Section) {
    if (section == Section.DATE || section == Section.TIME) return Picker(nav, demo, section)
    Column(Modifier.fillMaxSize()) {
        Header(title = stringResource(section.title), left = backAction { nav.back() })
        val state = rememberPagedState(section)
        when (section) {
            Section.CONTROLS -> Controls(nav, demo)
            Section.BUTTONS -> PagedList(state) { Buttons() }
            Section.INPUT -> PagedList(state, inset = false) { Inputs(demo) }
            Section.DIALOGS -> PagedList(state) { Dialogs() }
            Section.EMPTY -> EmptyState(stringResource(R.string.empty_text))
            Section.TYPE -> PagedList(state) { TypeScale() }
            Section.GLYPHS -> PagedList(state) { GlyphTable() }
            Section.GENERAL -> PagedList(state, inset = false) { SettingsRows(settings) }
            Section.DATE, Section.TIME -> Unit
        }
    }
}

/** Date and time are chosen on a page of their own: the cross leaves everything as it was, the word takes it over. */
@Composable
private fun Picker(nav: NavStack<Screen>, demo: Demo, section: Section) {
    var date by remember { mutableStateOf(demo.date) }
    var minute by remember { mutableIntStateOf(demo.minute) }
    val ready = stringResource(R.string.ready)
    Column(Modifier.fillMaxSize()) {
        Header(
            title = stringResource(section.title),
            left = HeaderAction(Glyphs.Close, stringResource(R.string.close)) { nav.back() },
            actions = listOf(
                HeaderAction(null, ready, label = ready, style = HeaderAction.Style.FILLED) {
                    demo.date = date
                    demo.minute = minute
                    nav.back()
                },
            ),
        )
        if (section == Section.DATE) DatePicker(date, { date = it }) else TimePicker(minute, { minute = it })
    }
}

@Composable
private fun Controls(nav: NavStack<Screen>, demo: Demo) {
    val reminders = stringArrayResource(R.array.reminders)
    val views = stringArrayResource(R.array.views)
    val notify = stringArrayResource(R.array.notify)
    RowList {
        row("sync") { SwitchRow(stringResource(R.string.sync), demo.sync, onChange = { demo.sync = it }, detail = stringResource(R.string.sync_detail)) }
        row("wifi") { SwitchRow(stringResource(R.string.wifi_only), demo.wifiOnly, onChange = { demo.wifiOnly = it }, enabled = demo.sync) }
        row("sounds") { SwitchRow(stringResource(R.string.sounds), demo.sounds, onChange = { demo.sounds = it }) }
        row("reminder") {
            val set = if (demo.remind) reminders[demo.reminder] else stringResource(R.string.off)
            MenuRow(stringResource(R.string.reminder), onClick = { nav.open(Screen.Reminder) }, detail = set)
        }
        heading("views") { stringResource(R.string.view) }
        views.forEachIndexed { i, label -> row(label) { ChoiceRow(label, demo.view == i, onSelect = { demo.view = i }) } }
        heading("notify") { stringResource(R.string.notify) }
        notify.forEachIndexed { i, label -> row(label) { CheckRow(label, demo.notify[i], onChange = { demo.notify[i] = it }) } }
    }
}

/** A switch, and what it takes only while it is on. */
@Composable
fun ReminderScreen(nav: NavStack<Screen>, demo: Demo) {
    val reminders = stringArrayResource(R.array.reminders)
    Column(Modifier.fillMaxSize()) {
        Header(title = stringResource(R.string.reminder), left = backAction { nav.back() })
        RowList {
            row("remind") { SwitchRow(stringResource(R.string.remind), demo.remind, onChange = { demo.remind = it }) }
            if (demo.remind) {
                heading("when") { stringResource(R.string.remind_when) }
                reminders.forEachIndexed { i, label -> row(label) { ChoiceRow(label, demo.reminder == i, onSelect = { demo.reminder = i }) } }
            }
        }
    }
}

/** One paged block of a showcase page, with a caption above. */
@Composable
private fun Item(caption: String?, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.pagedItem().fillMaxWidth()) {
        if (caption != null) {
            TextMMD(text = caption, modifier = Modifier.padding(bottom = 8.dp), style = KitType.BodySmall)
        }
        content()
    }
}

@Composable
private fun Buttons() {
    val overlays = LocalOverlays.current
    val pressed = stringResource(R.string.pressed)
    val tell = { label: String -> overlays.tell("$pressed $label") }
    val save = stringResource(R.string.save)
    val cancel = stringResource(R.string.cancel)
    Item(stringResource(R.string.size_large)) {
        PrimaryButton(save, { tell(save) }, Modifier.fillMaxWidth())
        SecondaryButton(cancel, { tell(cancel) }, Modifier.fillMaxWidth().padding(top = 12.dp))
    }
    val send = stringResource(R.string.send)
    val later = stringResource(R.string.later)
    Item(stringResource(R.string.size_medium)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(send, { tell(send) }, size = ButtonSize.MEDIUM)
            SecondaryButton(later, { tell(later) }, size = ButtonSize.MEDIUM)
        }
    }
    Item(stringResource(R.string.size_small)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PrimaryButton(send, { tell(send) }, size = ButtonSize.SMALL)
            SecondaryButton(later, { tell(later) }, size = ButtonSize.SMALL)
            val add = stringResource(R.string.new_message)
            PrimaryButton(null, { tell(add) }, Modifier.size(width = 42.dp, height = 36.dp), size = ButtonSize.SMALL, icon = Glyphs.Add, description = add)
        }
    }
    Item(stringResource(R.string.glyph_buttons)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val close = stringResource(R.string.close)
            val delete = stringResource(R.string.delete)
            val edit = stringResource(R.string.select)
            GlyphButton(Glyphs.Close, close, { tell(close) })
            GlyphButton(Glyphs.Delete, delete, { tell(delete) })
            GlyphButton(Glyphs.Edit, edit, { tell(edit) }, filled = true)
            GlyphButton(Glyphs.Settings, edit, { tell(edit) }, outlined = false)
        }
    }
    Item(stringResource(R.string.wide_button)) {
        val label = stringResource(R.string.downloads)
        WideButton(label, { tell(label) }, detail = stringResource(R.string.downloads_detail), leading = Glyphs.Download)
    }
    Item(stringResource(R.string.disabled)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(send, {}, size = ButtonSize.MEDIUM, enabled = false)
            SecondaryButton(later, {}, size = ButtonSize.MEDIUM, enabled = false)
        }
    }
}

@Composable
private fun Inputs(demo: Demo) {
    Column(Modifier.pagedItem().fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
        SearchPill(demo.query, { demo.query = it }, hint = stringResource(R.string.search_hint))
    }
    InputField(stringResource(R.string.name), demo.name, { demo.name = it }, hint = stringResource(R.string.name_hint))
    InputField(
        stringResource(R.string.phone),
        demo.phone,
        { demo.phone = it },
        hint = stringResource(R.string.phone_hint),
        keyboardType = KeyboardType.Phone,
    )
    InputField(stringResource(R.string.mail), demo.mail, { demo.mail = it }, keyboardType = KeyboardType.Email, wrap = true)
    InputRow {
        InputField(stringResource(R.string.postcode), demo.postcode, { demo.postcode = it }, Modifier.weight(0.8f), keyboardType = KeyboardType.Number)
        InputField(stringResource(R.string.city), demo.city, { demo.city = it }, Modifier.weight(1.4f))
    }
    InputField(
        stringResource(R.string.note),
        demo.note,
        { demo.note = it },
        hint = stringResource(R.string.note_hint),
        singleLine = false,
        imeAction = ImeAction.Default,
    )
}

@Composable
private fun Dialogs() {
    val overlays = LocalOverlays.current
    val ask = rememberAsk()
    val done = stringResource(R.string.done)
    val undo = stringResource(R.string.undo)
    val undone = stringResource(R.string.undone)
    val title = stringResource(R.string.discard_title)
    val text = stringResource(R.string.discard_text)
    val discard = stringResource(R.string.discard)
    val keep = stringResource(R.string.keep)
    val infoTitle = stringResource(R.string.info_title)
    val infoText = stringResource(R.string.info_text)
    Item(null) {
        WideButton(stringResource(R.string.show_confirm), { ask(title, discard, text, dismiss = keep) { overlays.tell(done) } }, detail = stringResource(R.string.show_confirm_detail))
    }
    Item(null) {
        WideButton(stringResource(R.string.show_info), {
            overlays.show { InfoSheet(infoTitle, infoText, onClose = { overlays.dismiss() }) }
        }, detail = stringResource(R.string.show_info_detail))
    }
    Item(null) {
        WideButton(stringResource(R.string.show_message), {
            overlays.tell(done, undo) { overlays.tell(undone) }
        }, detail = stringResource(R.string.show_message_detail))
    }
}

@Composable
private fun TypeScale() {
    val styles: List<Pair<String, TextStyle>> = listOf(
        "Headline 36" to KitType.Headline,
        "TitleLarge 31" to KitType.TitleLarge,
        "Title 25" to KitType.Title,
        "TitleSmall 23" to KitType.TitleSmall,
        "BodyLarge 23" to KitType.BodyLarge,
        "Label 21" to KitType.Label,
        "Name 21" to KitType.Name,
        "Body 21" to KitType.Body,
        "Heading 18" to KitType.Heading,
        "BodySmall 18" to KitType.BodySmall,
        "Caption 15" to KitType.Caption,
    )
    styles.forEach { (name, style) -> PageText(AnnotatedString(name), style) }
}

@Composable
private fun GlyphTable() {
    Glyphs.all.chunked(4).forEach { row ->
        Row(Modifier.pagedItem().fillMaxWidth()) {
            row.forEach { (name, icon) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, contentDescription = name, tint = Ink, modifier = Modifier.size(30.dp))
                    TextMMD(text = name, modifier = Modifier.padding(top = 4.dp), style = KitType.Caption.copy(fontSize = 12.sp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                }
            }
            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun SettingsRows(settings: Settings) {
    SectionHeading(stringResource(R.string.reading))
    SwitchRow(stringResource(R.string.justify), settings.justify, onChange = { settings.justify = it })
    SwitchRow(stringResource(R.string.hyphenate), settings.hyphenate, onChange = { settings.hyphenate = it })
    SectionHeading(stringResource(R.string.language))
    ChoiceRow(stringResource(R.string.language_system), settings.lang == null, onSelect = { settings.lang = null })
    ChoiceRow("English", settings.lang == "en", onSelect = { settings.lang = "en" })
    ChoiceRow("Deutsch", settings.lang == "de", onSelect = { settings.lang = "de" })
    SectionHeading(stringResource(R.string.volume_keys))
    val modes = listOf(
        VolumeKeys.DOWN_FORWARD to R.string.volume_down_forward,
        VolumeKeys.UP_FORWARD to R.string.volume_up_forward,
        VolumeKeys.OFF to R.string.volume_off,
    )
    modes.forEach { (mode, label) ->
        ChoiceRow(stringResource(label), settings.volume == mode, onSelect = { settings.volume = mode })
    }
    SectionHeading(stringResource(R.string.about))
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "" }
    EntryRow(stringResource(R.string.version), version)
    EntryRow(stringResource(R.string.license), "Apache 2.0")
}
