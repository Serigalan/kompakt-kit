package com.serigalan.kompakt.kit

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * The frame of an app: the screen, the message of [Overlays.tell] and the bottom tab bar (hidden
 * while the keyboard is open), with a sheet of [Overlays.show] on top of all of it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppFrame(
    tabs: List<TabItem>,
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showTabs: Boolean = true,
    overlays: Overlays = remember { Overlays() },
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalOverlays provides overlays) {
        Box(
            modifier
                .fillMaxSize()
                .background(Paper)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    content()
                    Notice(overlays, Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp))
                }
                if (showTabs && tabs.isNotEmpty() && !WindowInsets.isImeVisible) MainTabs(tabs, selected, onSelect)
            }
            val sheet = overlays.sheet
            if (sheet != null) {
                BackHandler { overlays.dismiss() }
                Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { overlays.dismiss() } })
                Box(Modifier.align(Alignment.BottomCenter)) { sheet() }
            }
        }
    }
}
