# Kompakt Kit

Building blocks for Jetpack Compose apps on the **Mudita Kompakt**, the 480 × 800 px
(320 × 533 dp) E-ink phone. The kit builds on Mudita's
[Mindful Design library (MMD)](https://github.com/mudita/MMD) and adds the parts every app
needs and MMD leaves out: pages instead of scrolling, page turns with the volume keys,
headers, lists, tabs, sheets and a month calendar. The measures are taken from Mudita's own
Messages app; the top tabs, the search field and the month grid follow the Kompakt
calendar app.

<p>
<img src="docs/screenshots/01-messages.png" width="200" alt="Message list">
<img src="docs/screenshots/05-reading.png" width="200" alt="Justified reading page">
<img src="docs/screenshots/08-calendar-month.png" width="200" alt="Month calendar">
<img src="docs/screenshots/03-confirm-sheet.png" width="200" alt="Confirmation sheet">
</p>

## What is in it

| Part | What it does |
| --- | --- |
| `KompaktTheme`, `KitType` | MMD theme and the Messages type scale (Lato, 15 to 36 sp), black and white |
| `PagedList`, `Paged`, `PagedState`, `rememberPagedState` | Lays content out on whole pages: no scrolling, no cut lines, a page bar only when there is more than one page |
| `PageKeys`, `VolumeKeys` | Volume keys and D-pad turn pages; music keeps its volume keys |
| `AppFrame`, `MainTabs`, `NavStack` | Screen frame with the bottom tab bar, sheets and messages, and a back stack |
| `Header`, `HeaderAction`, `backAction` | 67 dp header with a 3 dp rule: back, title, icon, outlined and filled actions |
| `ListRow`, `MenuRow`, `SwitchRow`, `RadioRow`, `CheckRow`, `MessageRow`, `TimeRow`, `RemovableRow`, `SectionHeading` | List rows with dashed dividers |
| `PrimaryButton`, `SecondaryButton`, `GlyphButton`, `WideButton`, `StepBar` | Buttons in three sizes (56, 48, 36 dp) |
| `TopTabs` | Tabs inside a screen, underlined |
| `SearchPill`, `InputField` | Search field and labelled form fields |
| `ConfirmSheet`, `InfoSheet`, `BottomSheet`, `LocalOverlays` | Bottom sheets and a short message with an action |
| `EmptyState` | Icon, title, text and an action for an empty screen |
| `MonthGrid`, `monthTitle`, `dayTitle`, `firstDayOfWeek` | Month calendar with selection, today and event dots |
| `PageText`, `typeset`, `appendLink` | Justified, hyphenated text with dashed links that fits the pages |
| `Glyphs` | 28 line icons on a 24 grid |
| `AppLanguage` | Lets an app use another language than the phone |

Texts of the kit are in English and German.

## Showcase

The `showcase` app shows every part on four tabs: a message list with selection, deleting
and undo; a reading page with chapters; a calendar with month, day and list; and a menu with
all controls, buttons, fields, sheets, type and icons, plus settings for justification,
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
    val pages = rememberPagedState()
    PagedList(pages) {
        SwitchRow("Sync", checked, { checked = it })
        MenuRow("Reminder", onClick = { /* … */ }, value = "10 min before")
    }
}
```

## License

Apache License 2.0, see [LICENSE](LICENSE).

Not affiliated with Mudita. Mudita, Mudita Kompakt and Mudita Mindful Design are names of
Mudita sp. z o.o.
