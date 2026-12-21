package com.serigalan.kompakt.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dotted line below the entries of a list, as Messages and Sotto draw it: 1 dp high, dots of 2 px
 * with gaps of 3 px. Lists inset it by 16 dp on the left, and on the right too unless the page
 * bar follows.
 */
@Composable
fun DottedDivider(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        val y = size.height / 2
        drawLine(
            Ink,
            Offset(0f, y),
            Offset(size.width, y),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 3f)),
        )
    }
}

/** Solid black line: 3 dp below a header, above a status line and after pinned rows. */
@Composable
fun Rule(modifier: Modifier = Modifier, thickness: Dp = 3.dp) {
    Box(modifier.fillMaxWidth().height(thickness).background(Ink))
}
