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
import com.serigalan.kompakt.kit.AppFrame
import com.serigalan.kompakt.kit.NavStack
import com.serigalan.kompakt.kit.Overlays
import java.time.LocalDate

sealed interface Screen {
    data object Messages : Screen
    data object Reading : Screen
    data object Calendar : Screen
    data object Settings : Screen
    data class Page(val section: Section) : Screen
    data object Reminder : Screen
    data object Search : Screen
    data object Archive : Screen
    data class ChatActions(val id: Int) : Screen
}

/** The pages of the settings: the settings of this app, and one page for each group of building blocks. */
enum class Section(@StringRes val title: Int) {
    GENERAL(R.string.section_general),
    CONTROLS(R.string.section_controls),
    BUTTONS(R.string.section_buttons),
    INPUT(R.string.section_input),
    DATE(R.string.section_date),
    TIME(R.string.section_time),
    DIALOGS(R.string.section_dialogs),
    EMPTY(R.string.section_empty),
    TYPE(R.string.section_type),
    GLYPHS(R.string.section_glyphs),
}

/** Demo choices that only live while the app runs. */
class Demo {
    /** Conversations of the list screen; null until they are read from the resources. */
    var conversations by mutableStateOf<List<Conversation>?>(null)
    var remind by mutableStateOf(true)
    var reminder by mutableIntStateOf(2)
    var date by mutableStateOf<LocalDate>(LocalDate.now().plusDays(3))
    var minute by mutableIntStateOf(9 * 60 + 30)
    var sync by mutableStateOf(true)
    var wifiOnly by mutableStateOf(false)
    var sounds by mutableStateOf(false)
    var view by mutableIntStateOf(0)
    val notify = mutableStateListOf(true, true, false)
    var name by mutableStateOf("")
    var phone by mutableStateOf("")
    var mail by mutableStateOf("ada.lovelace@analytical-engine.example")
    var postcode by mutableStateOf("")
    var city by mutableStateOf("")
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
    BackHandler(enabled = nav.depth > 1) { nav.back() }
    AppFrame(overlays = overlays) {
        // Every screen keeps its page and choices while another one is shown.
        screens.SaveableStateProvider(top.toString()) {
            when (top) {
                Screen.Messages -> ChatsScreen(nav, demo)
                Screen.Archive -> ChatsScreen(nav, demo, archive = true)
                Screen.Search -> SearchScreen(nav, demo)
                is Screen.ChatActions -> ChatActionsScreen(nav, demo, top.id)
                Screen.Reading -> ReadingScreen(nav, settings)
                Screen.Calendar -> CalendarScreen(nav)
                Screen.Settings -> SettingsScreen(nav)
                is Screen.Page -> SectionScreen(nav, settings, demo, top.section)
                Screen.Reminder -> ReminderScreen(nav, demo)
            }
        }
    }
}
