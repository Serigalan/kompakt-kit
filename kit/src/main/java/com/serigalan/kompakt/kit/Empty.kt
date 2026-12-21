package com.serigalan.kompakt.kit

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.text.TextMMD

/**
 * What an empty list shows, as in Sotto: one plain line at the top that says why it is empty and
 * where to start, such as "No conversations yet. Tap + to write to someone."
 */
@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    TextMMD(text = text, modifier = modifier.fillMaxWidth().padding(16.dp), style = KitType.Body)
}
