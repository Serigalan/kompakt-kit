# Kompakt Kit

Building blocks for Jetpack Compose apps on the **Mudita Kompakt**, the 480 × 800 px
(320 × 533 dp) E-ink phone. The kit builds on Mudita's
[Mindful Design library (MMD)](https://github.com/mudita/MMD) and adds the parts every app
needs and MMD leaves out: pages instead of scrolling, page turns with the volume keys,
headers, lists, tabs, notices and a month calendar.

The look brings together three apps for the Kompakt, each where it does best:

- **Mudita's Messages**: the header, the type (25, 21, 18 and 15 sp), buttons, switches, text
  fields, sheets, the message bar and the list of appointments.
- **[Sotto](https://github.com/Serigalan/still)**: conversations, settings, section headings,
  icon buttons, tabs, the date and time pickers, the empty list and the manner of the icons.
- **[CompactCalendar](https://github.com/dvdaltizer/compactcalendar-for-kompakt)**: the circles
  and boxes of choices.

Everything that can be used is black on white. Grey means that something cannot be used right
now, or that a field is still empty.

<p>
<img src="docs/screenshots/01-chats.png" width="200" alt="Conversation list">
<img src="docs/screenshots/03-confirm-sheet.png" width="200" alt="Question before deleting">
<img src="docs/screenshots/08-reading.png" width="200" alt="Justified reading page">
<img src="docs/screenshots/19-date.png" width="200" alt="Date picker">
</p>

## What is in it

| Part | What it does |
| --- | --- |
| `KompaktTheme`, `KitType` | MMD theme and the type scale of Messages (Lato, 15 to 36 sp), black and white with one grey |
| `PagedRows`, `RowPagerState` | A list of like rows a page at a time, stretched so that every page is exactly full; only the rows of the page shown are built, so it suits long lists, with headings between them if need be; turning on from the first or last page can open something else |
| `RowList`, `RowListScope` | The rows of a settings page or a menu, of any kind and all equally high, with headings; rows can come and go below their switch; `rows = 6` puts exactly six on a page, as `PagedRows` does |
| `PagedList`, `Paged`, `PagedState`, `rememberPagedState` | Lays mixed content out on whole pages: no scrolling, no cut lines; in a form the page of the field being edited stays in view above the keyboard |
| `PageBar`, `PageKeys`, `VolumeKeys` | The page bar (shown only when there is more than one page); volume keys and D-pad turn pages, music keeps its volume keys |
| `AppFrame`, `NavStack` | Screen frame with the message bar and sheets, and a back stack |
| `Header`, `HeaderAction`, `backAction`, `SearchHeader` | 67 dp header with a 3 dp rule: back, title (a size smaller where it would be cut off) with a small line below, icon, outlined and filled actions; or a search field in place of the title |
| `ConversationRow`, `FolderRow`, `StatusLine` | The conversation list of Sotto: unread dot and bold line, a solid rule after pinned rows, the archive as last row, the connection state at the foot |
| `ListRow`, `EntryRow`, `MenuRow`, `ActionRow`, `SwitchRow`, `ChoiceRow`, `CheckRow`, `TimeRow`, `RemovableRow`, `SectionHeading`, `RadioMark`, `CheckMark` | Rows with dotted dividers; choices have a circle or a box on the left and are bold when chosen |
| `PrimaryButton`, `SecondaryButton`, `GlyphButton`, `WideButton`, `StepBar` | Buttons in three sizes (56, 48, 36 dp); grey when they cannot be used |
| `rowEnd`, `Modifier.acrossPage` | The margins of the rows, for what an app puts between them itself, such as a button across the page |
| `TopTabs` | Tabs inside a screen, underlined |
| `InputField`, `InputRow`, `SearchPill` | Text fields with a label and an underline, also for passwords, and a round search field; long text can go on below instead of being cut at the edge, short fields can stand side by side, and a field can start with the cursor in it |
| `rememberAsk` | A question with two answers in one call: `ask("Delete draft?", "Delete") { … }` |
| `LocalOverlays`, `ConfirmSheet`, `InfoSheet`, `BottomSheet`, `HoldMessages` | Bottom sheets that ask or tell, and a black message bar at the foot with an optional action such as Undo, which waits until sheets and other questions at the foot are gone |
| `EmptyState` | One line that says why a list is empty and where to start |
| `DatePicker`, `MonthSteppers`, `MonthGrid`, `TimePicker` | A month with today and the chosen day, optionally with event dots, month and year between arrows; a time set with arrows or typed in |
| `monthTitle`, `dayTitle`, `firstDayOfWeek` | Dates in the language of the interface |
| `PageText`, `typeset`, `appendLink` | Justified, hyphenated text with dashed links that fits the pages |
| `Glyphs` | 46 line icons on a 24 grid |
| `AppLanguage` | Lets an app use another language than the phone |

Texts of the kit are in English and German.

## Showcase

The `showcase` app is laid out like Messages: it opens on the conversations, and the header
leads to everything else, each on a page of its own with a way back. The conversations have
pinned rows, an archive, search, a page of actions on a long press, and deleting with a question
and undo. The settings icon leads to the settings of the app (justification, language, volume
keys) and to all building blocks: a reading page with chapters, a calendar with month, day and
list, and all controls, buttons, fields, pickers, sheets, type and icons.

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
    RowList {
        row("sync") { SwitchRow("Sync", checked, { checked = it }) }
        // Only while it is on.
        if (checked) row("account") { MenuRow("Account", onClick = { /* … */ }, detail = "ada@example.org") }
        row("reminder") { MenuRow("Reminder", onClick = { /* … */ }, detail = "10 min before") }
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

Apache License 2.0, see [LICENSE](LICENSE). The circles and boxes of choices follow
CompactCalendar, MIT License, © 2026 David Altizer, see [NOTICE](NOTICE).

Not affiliated with Mudita. Mudita, Mudita Kompakt and Mudita Mindful Design are names of
Mudita sp. z o.o.
