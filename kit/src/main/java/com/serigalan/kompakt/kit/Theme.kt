package com.serigalan.kompakt.kit

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mudita.mmd.ThemeMMD
import com.mudita.mmd.eInkTypography

/** Black on white: the only two colours the e-ink screen shows cleanly, and those of everything that can be used. */
val Ink = Color.Black
val Paper = Color.White

/** Grey means one thing: this cannot be used now. The panel shows it as a pattern of dots. */
val Faint = Color(0xFF6A6A6A)

/** Grey of a hint inside an empty field. */
val Hint = Color(0xFF8A8A8A)

/**
 * The type scale of Mudita's own apps (as in Messages), set in the Lato of the Mudita Mindful
 * Design library: regular weight for running text, black weight for titles and labels.
 */
object KitType {
    private val lato: FontFamily? = eInkTypography.bodyLarge.fontFamily

    private fun style(size: Int, line: Int, strong: Boolean) = TextStyle(
        fontFamily = lato,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = if (strong) FontWeight.Black else FontWeight.Normal,
        color = Ink,
    )

    /** 36 sp: big numbers and start screens. */
    val Headline = style(36, 40, strong = true)

    /** 31 sp. */
    val TitleLarge = style(31, 34, strong = true)

    /** 25 sp: the title in the header and of a dialog. */
    val Title = style(25, 28, strong = true)

    /** 23 sp: the title of an empty list. */
    val TitleSmall = style(23, 25, strong = true)

    /** 23 sp running text. */
    val BodyLarge = style(23, 28, strong = false)

    /** 21 sp running text: the text of a dialog. */
    val Body = style(21, 25, strong = false)

    /** 18 sp running text: explanations below a title. */
    val BodySmall = style(18, 22, strong = false)

    /** 23 sp: the label of a large button. */
    val LabelLarge = style(23, 23, strong = true)

    /** 21 sp: the first line of a list entry, the label of medium and small buttons. */
    val Label = style(21, 23, strong = true)

    /** 21 sp, bold: a name in a conversation list, the title of a settings row. */
    val Name = style(21, 25, strong = true).copy(fontWeight = FontWeight.Bold)

    /** 18 sp, bold: the heading above a group of rows. */
    val Heading = style(18, 22, strong = true).copy(fontWeight = FontWeight.Bold)

    /** 21 sp, regular: the label of a switch, or of a choice that is not chosen. */
    val LabelPlain = style(21, 23, strong = false)

    /** 18 sp: the second line of a list entry. */
    val LabelSmall = style(18, 18, strong = false)

    /** 15 sp: the time of a list entry, the label under a tab icon. */
    val Caption = style(15, 15, strong = false)
}

/** The Mudita Mindful Design theme; every screen of an app made with the kit sits inside it. */
@Composable
fun KompaktTheme(content: @Composable () -> Unit) {
    ThemeMMD(content = content)
}
