package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD

/**
 * Search field as in the Calendar for the Kompakt: a 46 dp pill with a 2.25 dp outline, the
 * magnifier on the left and a grey hint while it is empty.
 */
@Composable
fun SearchPill(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
    onSearch: (() -> Unit)? = null,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(autoFocus) { if (autoFocus) focus.requestFocus() }
    val style = KitType.LabelPlain.copy(fontSize = 20.sp, lineHeight = 24.sp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .border(2.25.dp, Ink, RoundedCornerShape(23.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Glyphs.Search, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) TextMMD(text = hint, style = style.copy(color = Hint), maxLines = 1)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                textStyle = style,
                singleLine = true,
                cursorBrush = SolidColor(Ink),
                keyboardOptions = KeyboardOptions(imeAction = if (onSearch != null) ImeAction.Search else ImeAction.Done),
                keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
            )
        }
    }
}

/**
 * A labelled text field for forms: the label in small black type, the text in 21 sp and a
 * line below that thickens while the field is being edited. Label, text and line start at the
 * same 16 dp margin as the rows of a list.
 */
@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
    onImeAction: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().pagedItem(before = 4.dp).padding(horizontal = 16.dp, vertical = 6.dp)) {
        TextMMD(text = label, style = KitType.LabelSmall.copy(fontWeight = FontWeight.Black))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            textStyle = KitType.Body,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            cursorBrush = SolidColor(Ink),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = if (onImeAction != null) KeyboardActions(onAny = { onImeAction() }) else KeyboardActions.Default,
            decorationBox = { field ->
                Column {
                    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        if (value.isEmpty() && hint != null) TextMMD(text = hint, style = KitType.Body.copy(color = Hint))
                        field()
                    }
                    Box(Modifier.fillMaxWidth().height(3.dp), contentAlignment = Alignment.BottomStart) {
                        Box(Modifier.fillMaxWidth().height(if (focused) 3.dp else 1.dp).background(Ink))
                    }
                }
            },
        )
    }
}
