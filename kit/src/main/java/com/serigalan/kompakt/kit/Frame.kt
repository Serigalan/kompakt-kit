package com.serigalan.kompakt.kit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * The frame of an app: the screen, over its foot the message of [Overlays.tell], and a sheet of
 * [Overlays.show] on top of both. There is no bar for getting around: as in Messages, an app has
 * one first page, the header leads to the others, and each of them has a way back.
 */
@Composable
fun AppFrame(
    modifier: Modifier = Modifier,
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
            content()
            MessageBar(overlays, Modifier.align(Alignment.BottomCenter))
            val sheet = overlays.sheet
            if (sheet != null) {
                BackHandler { overlays.dismiss() }
                Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { overlays.dismiss() } })
                Box(Modifier.align(Alignment.BottomCenter)) { sheet() }
            }
        }
    }
}
