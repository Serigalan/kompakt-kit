package com.serigalan.kompakt.kit

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.R as MmdR
import com.mudita.mmd.components.text.TextMMD

private const val DAY = 24 * 60

/** [minute] of the day moved to the next full [step] of minutes, or to the one before; past midnight it starts over. */
internal fun stepMinute(minute: Int, step: Int, up: Boolean): Int =
    Math.floorMod(if (up) (minute / step + 1) * step else Math.floorDiv(minute - 1, step) * step, DAY)

/**
 * A time of day to choose, as in Sotto: the hour and the minutes each in a frame, with an arrow
 * above and below, or typed in. [minute] counts from midnight; the arrows move the minutes to
 * the next full [step].
 */
@Composable
fun TimePicker(minute: Int, onMinute: (Int) -> Unit, modifier: Modifier = Modifier, step: Int = 15) {
    Row(modifier.fillMaxWidth().padding(top = 40.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        TimePart(
            value = minute / 60, max = 23, name = stringResource(R.string.kit_hour),
            onStep = { up -> onMinute(Math.floorMod(minute + if (up) 60 else -60, DAY)) },
            onTyped = { onMinute(it * 60 + minute % 60) },
        )
        TextMMD(text = ":", modifier = Modifier.padding(horizontal = 7.dp), style = KitType.Body.copy(fontSize = 46.sp, lineHeight = 46.sp))
        TimePart(
            value = minute % 60, max = 59, name = stringResource(R.string.kit_minute),
            onStep = { up -> onMinute(stepMinute(minute, step, up)) },
            onTyped = { onMinute(minute / 60 * 60 + it) },
        )
    }
}

/** The hour or the minutes: an arrow up, the number in a 96 by 80 dp frame, an arrow down. */
@Composable
private fun TimePart(value: Int, max: Int, name: String, onStep: (up: Boolean) -> Unit, onTyped: (Int) -> Unit) {
    // What is being typed; null shows the value itself, always with two digits.
    var typed by remember { mutableStateOf<String?>(null) }
    val step = { up: Boolean ->
        typed = null
        onStep(up)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TimeArrow(MmdR.drawable.chevron_filled_up, stringResource(R.string.kit_later, name)) { step(true) }
        BasicTextField(
            value = typed ?: "%02d".format(value),
            onValueChange = { text ->
                val digits = text.filter { it in '0'..'9' }.takeLast(2)
                typed = digits
                digits.toIntOrNull()?.takeIf { it <= max }?.let(onTyped)
            },
            modifier = Modifier
                .size(width = 96.dp, height = 80.dp)
                .border(2.dp, Ink, RoundedCornerShape(16.dp))
                .onFocusChanged { if (!it.isFocused) typed = null }
                .semantics { contentDescription = name },
            textStyle = KitType.Body.copy(fontSize = 52.sp, lineHeight = 60.sp, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            singleLine = true,
            cursorBrush = SolidColor(Ink),
            decorationBox = { field -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { field() } },
        )
        TimeArrow(MmdR.drawable.chevron_filled_down, stringResource(R.string.kit_earlier, name)) { step(false) }
    }
}

@Composable
private fun TimeArrow(icon: Int, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 88.dp, height = 80.dp)
            .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(37.dp))
    }
}
