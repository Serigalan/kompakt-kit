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
 * Dashed line below the entries of a list, as Mudita's Messages draws it: 1 dp thick, 2 dp
 * dashes and gaps, in a 2 dp high strip. Lists indent it by 16 dp on the left.
 */
@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(2.dp)) {
        val y = size.height / 2
        drawLine(
            Ink,
            Offset(0f, y),
            Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
        )
    }
}

/** Solid black line: 3 dp below a header and above an input bar, as in Messages. */
@Composable
fun Rule(modifier: Modifier = Modifier, thickness: Dp = 3.dp) {
    Box(modifier.fillMaxWidth().height(thickness).background(Ink))
}
