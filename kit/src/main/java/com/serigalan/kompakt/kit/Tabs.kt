package com.serigalan.kompakt.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD

/** One place of the bottom tab bar. */
class TabItem(val label: String, val icon: ImageVector)

/**
 * Bottom tab bar like the Bible app's: every place an icon in a rounded box with its name
 * below; the current place has a filled box and a bold name.
 */
@Composable
fun MainTabs(items: List<TabItem>, selected: Int?, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Rule(thickness = 2.dp)
        Row(Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 8.dp)) {
            items.forEachIndexed { index, item ->
                val current = index == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = current,
                            interactionSource = null,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .size(40.dp)
                            .then(
                                if (current) Modifier.background(Ink, RoundedCornerShape(12.dp))
                                else Modifier.border(2.25.dp, Ink, RoundedCornerShape(12.dp)),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(item.icon, contentDescription = null, tint = if (current) Paper else Ink, modifier = Modifier.size(24.dp))
                    }
                    TextMMD(
                        text = item.label,
                        modifier = Modifier.padding(top = 2.dp),
                        style = KitType.Caption.copy(lineHeight = 18.sp, fontWeight = if (current) FontWeight.Bold else FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Tabs at the top of a screen, as in the Calendar for the Kompakt: the names side by side,
 * the current one bold and underlined with 3 dp, and a 1 dp line below all of them.
 */
@Composable
fun TopTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            labels.forEachIndexed { index, label ->
                val current = index == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = current,
                            interactionSource = null,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TextMMD(
                        text = label,
                        modifier = Modifier.padding(vertical = 12.dp),
                        style = KitType.LabelPlain.copy(fontSize = 20.sp, fontWeight = if (current) FontWeight.Black else FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Box(Modifier.fillMaxWidth().height(3.dp).background(if (current) Ink else Color.Transparent))
                }
            }
        }
        Rule(thickness = 1.dp)
    }
}
