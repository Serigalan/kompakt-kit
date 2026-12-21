package com.serigalan.kompakt.kit

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mudita.mmd.ThemeMMD
import com.mudita.mmd.eInkTypography

/**
 * Black on white: the only two colours the e-ink screen shows cleanly. There is no grey: the
 * panel can only show it as a pattern of dots. What is not available is drawn dotted instead,
 * like the arrows of the page bar.
 */
val Ink = Color.Black
val Paper = Color.White

/**
 * The type of Sotto (after Mudita's Messages), in the Lato of the Mudita Mindful Design library:
 * bold for titles and names, regular for everything else.
 */
object KitType {
    private val lato: FontFamily? = eInkTypography.bodyLarge.fontFamily

    private fun style(size: Int, line: Int, bold: Boolean) = TextStyle(
        fontFamily = lato,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = Ink,
    )

    /** 28 sp: big numbers and start screens. */
    val Headline = style(28, 34, bold = true)

    /** 24 sp: the title in the header. */
    val Title = style(24, 29, bold = true)

    /** 20 sp: the title of a row, a name, the title of a sheet. */
    val Label = style(20, 24, bold = true)

    /** 20 sp, regular: a choice that is not chosen. */
    val LabelPlain = style(20, 24, bold = false)

    /** 20 sp running text, input and the label of a button. */
    val Body = style(20, 26, bold = false)

    /** 18 sp: the second line of a row, such as a value or the last message. */
    val BodySmall = style(18, 22, bold = false)

    /** 18 sp, bold: the heading above a group of rows. */
    val Heading = style(18, 22, bold = true)

    /** 15 sp: the time of a row, the line above a title, the label under a tab icon. */
    val Caption = style(15, 15, bold = false)
}

/** The Mudita Mindful Design theme; every screen of an app made with the kit sits inside it. */
@Composable
fun KompaktTheme(content: @Composable () -> Unit) {
    ThemeMMD(content = content)
}
