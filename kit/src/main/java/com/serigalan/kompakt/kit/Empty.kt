package com.serigalan.kompakt.kit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD

/**
 * What an empty list shows, as in Messages: an icon, a title, a line of explanation and a
 * button for the first step, all centred.
 */
@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    text: String? = null,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxSize().padding(horizontal = 16.dp).padding(bottom = 44.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(48.dp))
        TextMMD(
            text = title,
            modifier = Modifier.padding(top = if (icon != null) 40.dp else 0.dp),
            style = KitType.TitleSmall,
            textAlign = TextAlign.Center,
        )
        if (text != null) {
            TextMMD(
                text = text,
                modifier = Modifier.padding(top = 8.dp),
                style = KitType.BodySmall.copy(lineHeight = 24.sp),
                textAlign = TextAlign.Center,
            )
        }
        if (action != null && onAction != null) {
            SecondaryButton(action, onAction, Modifier.padding(top = 24.dp), size = ButtonSize.MEDIUM)
        }
    }
}
