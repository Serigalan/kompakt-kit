package com.serigalan.kompakt.showcase

import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.serigalan.kompakt.kit.AppLanguage
import com.serigalan.kompakt.kit.KompaktTheme
import com.serigalan.kompakt.kit.NavStack
import com.serigalan.kompakt.kit.PageKeys

class MainActivity : ComponentActivity() {

    internal val nav = NavStack<Screen>(Place.MESSAGES.root)
    internal lateinit var settings: Settings
    private val keys = PageKeys(this) { settings.volume }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.BLACK),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.BLACK),
        )
        super.onCreate(savedInstanceState)
        settings = Settings(getSharedPreferences("showcase", MODE_PRIVATE))
        setContent {
            AppLanguage(settings.lang) {
                KompaktTheme {
                    ShowcaseApp(nav, settings, onScreen = { keys.hold() })
                }
            }
        }
        keys.install()
    }

    override fun onResume() {
        super.onResume()
        keys.hold()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean = keys.dispatch(event) || super.dispatchKeyEvent(event)
}
