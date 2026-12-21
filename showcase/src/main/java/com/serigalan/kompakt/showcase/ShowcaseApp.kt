package com.serigalan.kompakt.showcase

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.serigalan.kompakt.kit.AppFrame
import com.serigalan.kompakt.kit.Glyphs
import com.serigalan.kompakt.kit.NavStack
import com.serigalan.kompakt.kit.Overlays
import com.serigalan.kompakt.kit.TabItem
import java.time.LocalDate

sealed interface Screen {
    data object Messages : Screen
    data object Reading : Screen
    data object Calendar : Screen
    data object Menu : Screen
    data class Page(val section: Section) : Screen
    data object Reminder : Screen
    data object Search : Screen
    data object Archive : Screen
    data class ChatActions(val id: Int) : Screen
}

/** The places of the bottom tab bar. */
enum class Place(@StringRes val label: Int, val icon: ImageVector, val root: Screen) {
    MESSAGES(R.string.tab_messages, Glyphs.Message, Screen.Messages),
    READING(R.string.tab_reading, Glyphs.Overview, Screen.Reading),
    CALENDAR(R.string.tab_calendar, Glyphs.Calendar, Screen.Calendar),
    MENU(R.string.tab_menu, Glyphs.Menu, Screen.Menu),
}

/** The pages of the menu, each showing one group of building blocks. */
enum class Section(@StringRes val title: Int) {
    CONTROLS(R.string.section_controls),
    BUTTONS(R.string.section_buttons),
    INPUT(R.string.section_input),
    DATE(R.string.section_date),
    TIME(R.string.section_time),
    DIALOGS(R.string.section_dialogs),
    EMPTY(R.string.section_empty),
    TYPE(R.string.section_type),
    GLYPHS(R.string.section_glyphs),
    SETTINGS(R.string.section_settings),
}

/** Demo choices that only live while the app runs. */
class Demo {
    /** Conversations of the list screen; null until they are read from the resources. */
    var conversations by mutableStateOf<List<Conversation>?>(null)
    var reminder by mutableIntStateOf(3)
    var date by mutableStateOf<LocalDate>(LocalDate.now().plusDays(3))
    var minute by mutableIntStateOf(9 * 60 + 30)
    var sync by mutableStateOf(true)
    var wifiOnly by mutableStateOf(false)
    var sounds by mutableStateOf(false)
    var view by mutableIntStateOf(0)
    val notify = mutableStateListOf(true, true, false)
    var name by mutableStateOf("")
    var phone by mutableStateOf("")
    var note by mutableStateOf("")
    var query by mutableStateOf("")
    /** The status line under the conversation list, until it is tapped. */
    var offline by mutableStateOf(true)
}

@Composable
fun ShowcaseApp(nav: NavStack<Screen>, settings: Settings, onScreen: (Screen) -> Unit = {}) {
    val overlays = remember { Overlays() }
    val demo = remember { Demo() }
    val screens = rememberSaveableStateHolder()
    val top = nav.top
    LaunchedEffect(top) { onScreen(top) }
    BackHandler(enabled = nav.depth > 1 || top != Screen.Messages) {
        if (!nav.back()) nav.reset(Screen.Messages)
    }
    val tabs = Place.entries.map { TabItem(stringResource(it.label), it.icon) }
    AppFrame(
        tabs = tabs,
        selected = Place.entries.indexOfFirst { it.root == nav.root },
        onSelect = { nav.reset(Place.entries[it].root) },
        overlays = overlays,
    ) {
        // Every screen keeps its page and choices while another one is shown.
        screens.SaveableStateProvider(top.toString()) {
            when (top) {
                Screen.Messages -> ChatsScreen(nav, demo)
                Screen.Archive -> ChatsScreen(nav, demo, archive = true)
                Screen.Search -> SearchScreen(nav, demo)
                is Screen.ChatActions -> ChatActionsScreen(nav, demo, top.id)
                Screen.Reading -> ReadingScreen(settings)
                Screen.Calendar -> CalendarScreen()
                Screen.Menu -> MenuScreen(nav)
                is Screen.Page -> SectionScreen(nav, settings, demo, top.section)
                Screen.Reminder -> ReminderScreen(nav, demo)
            }
        }
    }
}
