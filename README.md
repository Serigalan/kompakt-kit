# Kompakt Kit

Building blocks for Jetpack Compose apps on the **Mudita Kompakt**, the 480 × 800 px
(320 × 533 dp) E-ink phone. The kit builds on Mudita's
[Mindful Design library (MMD)](https://github.com/mudita/MMD) and adds the parts every app
needs and MMD leaves out: pages instead of scrolling, page turns with the volume keys,
headers, lists, tabs, notices and a month calendar.

The look is that of [Sotto](https://github.com/Serigalan/still), the Signal client for the
Kompakt, which takes it from Mudita's own Messages app: a bold title over a heavy rule,
bold names over dotted lines, whole rows a page at a time, and nothing grey, because the
panel can only show grey as a pattern of dots. What cannot be used is drawn dotted instead.
Actions on an entry open a page of their own rather than a pop-up, which would leave ghosts
on the display. The top tabs and the month grid follow the Kompakt calendar app.

<p>
<img src="docs/screenshots/01-chats.png" width="200" alt="Conversation list">
<img src="docs/screenshots/02-chat-actions.png" width="200" alt="Actions on a conversation">
<img src="docs/screenshots/08-reading.png" width="200" alt="Justified reading page">
<img src="docs/screenshots/11-calendar-month.png" width="200" alt="Month calendar">
</p>

## What is in it

| Part | What it does |
| --- | --- |
| `KompaktTheme`, `KitType` | MMD theme and Sotto's type scale (Lato, 15 to 28 sp, bold and regular), black and white |
| `PagedRows`, `RowPagerState` | A list of like rows a page at a time, stretched so that every page is exactly full |
| `PagedList`, `Paged`, `PagedState`, `rememberPagedState` | Lays mixed content out on whole pages: no scrolling, no cut lines |
| `PageBar`, `PageKeys`, `VolumeKeys` | The page bar (shown only when there is more than one page); volume keys and D-pad turn pages, music keeps its volume keys |
| `AppFrame`, `MainTabs`, `NavStack` | Screen frame with the bottom tab bar, notices and sheets, and a back stack |
| `Header`, `HeaderAction`, `backAction` | 64 dp header with a 3 dp rule: back, title with a small line above, icon, outlined and filled actions |
| `ConversationRow`, `FolderRow`, `StatusLine` | The conversation list of Sotto: unread dot and bold line, a solid rule after pinned rows, the archive as last row, the connection state at the foot |
| `ListRow`, `EntryRow`, `MenuRow`, `ActionRow`, `SwitchRow`, `ChoiceRow`, `CheckRow`, `TimeRow`, `RemovableRow`, `SectionHeading` | Rows with dotted dividers; the chosen choice is bold with a tick; an action can ask for a second tap |
| `PrimaryButton`, `SecondaryButton`, `GlyphButton`, `WideButton`, `StepBar` | Buttons in three sizes (56, 48, 36 dp); dotted when they cannot be used |
| `TopTabs` | Tabs inside a screen, underlined |
| `InputField`, `SearchPill` | Text fields with an underline, with or without a label, and a round search field |
| `LocalOverlays`, `ConfirmSheet`, `InfoSheet`, `BottomSheet` | A short notice in a bordered box, with an optional action such as Undo; bottom sheets as in Messages |
| `EmptyState` | Icon, title, text and an action for an empty screen |
| `MonthGrid`, `monthTitle`, `dayTitle`, `firstDayOfWeek` | Month calendar with selection, today and event dots |
| `PageText`, `typeset`, `appendLink` | Justified, hyphenated text with dashed links that fits the pages |
| `Glyphs` | 28 line icons on a 24 grid |
| `AppLanguage` | Lets an app use another language than the phone |

Texts of the kit are in English and German.

## Showcase

The `showcase` app shows every part on four tabs: a conversation list with pinned rows, an
archive, search, a page of actions on a long press, deleting with a second tap and undo; a
reading page with chapters; a calendar with month, day and list; and a menu with all
controls, buttons, fields, sheets, type and icons, plus settings for justification,
language and the volume keys.

```sh
./gradlew :showcase:assembleDebug       # build/outputs/apk/debug/showcase-debug.apk
./gradlew :showcase:testDebugUnitTest   # screenshots in showcase/build/shots
```

The screenshot tests run on Robolectric at the Kompakt's screen size, in German.

## Using it in an app

The kit is meant to be included as source, so it is built with the app's own Gradle,
Kotlin and Compose versions.

```sh
git submodule add https://github.com/Serigalan/kompakt-kit.git kompakt-kit
```

`settings.gradle.kts`:

```kotlin
include(":kit")
project(":kit").projectDir = file("kompakt-kit/kit")
```

`app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":kit"))
}
```

The kit applies `com.android.library`, `org.jetbrains.kotlin.android` and
`org.jetbrains.kotlin.plugin.compose` without versions, so the app's root build must declare
them (`apply false` is enough). With AGP 9 the app needs `android.builtInKotlin=false` and
`android.newDsl=false` in `gradle.properties`, as this repository has.

The kit's library versions can be set from the app's `gradle.properties`:

```properties
kompaktKit.compileSdk=35
kompaktKit.composeBom=2025.01.00
kompaktKit.activityCompose=1.10.0
kompaktKit.mmd=1.0.2
```

MMD comes from Maven Central as `com.mudita:MMD`.

The kit keeps to what the oldest app that uses it can build: no API that needs a newer
Compose or Kotlin than those apps have. Its resources start with `kit_`.

### Page turns

```kotlin
class MainActivity : ComponentActivity() {
    private val keys = PageKeys(this) { VolumeKeys.DOWN_FORWARD }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KompaktTheme { App() } }
        keys.install()
    }

    override fun onResume() { super.onResume(); keys.hold() }

    override fun dispatchKeyEvent(event: KeyEvent) = keys.dispatch(event) || super.dispatchKeyEvent(event)
}

@Composable
fun Settings() {
    PagedList(rememberPagedState(), inset = false) {
        SwitchRow("Sync", checked, { checked = it })
        MenuRow("Reminder", onClick = { /* … */ }, detail = "10 min before")
    }
}

@Composable
fun Chats(chats: List<Chat>) {
    PagedRows(chats.size, key = { chats[it].id }) { i ->
        val chat = chats[i]
        ConversationRow(chat.name, chat.last, chat.time, onClick = { /* … */ }, unread = chat.unread)
    }
}
```

## License

Apache License 2.0, see [LICENSE](LICENSE).

Not affiliated with Mudita. Mudita, Mudita Kompakt and Mudita Mindful Design are names of
Mudita sp. z o.o.
