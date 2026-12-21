package com.serigalan.kompakt.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.sp
import com.serigalan.kompakt.kit.Glyphs
import com.serigalan.kompakt.kit.Header
import com.serigalan.kompakt.kit.HeaderAction
import com.serigalan.kompakt.kit.KitType
import com.serigalan.kompakt.kit.LocalOverlays
import com.serigalan.kompakt.kit.PageText
import com.serigalan.kompakt.kit.PagedList
import com.serigalan.kompakt.kit.rememberPagedState
import com.serigalan.kompakt.kit.appendLink
import com.serigalan.kompakt.kit.currentLocale
import com.serigalan.kompakt.kit.typeset

private val CHAPTERS = listOf(
    R.string.chapter1_title to R.string.chapter1_text,
    R.string.chapter2_title to R.string.chapter2_text,
    R.string.chapter3_title to R.string.chapter3_text,
)

/** Text with links written as [word]; the word is also the link target. */
fun linked(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        val open = text.indexOf('[', i)
        val close = if (open >= 0) text.indexOf(']', open) else -1
        if (open < 0 || close < 0) {
            append(text.substring(i))
            break
        }
        append(text.substring(i, open))
        val word = text.substring(open + 1, close)
        appendLink(word, word)
        i = close + 1
    }
}

/** Paged reading text with chapter buttons, justified and hyphenated as the settings say. */
@Composable
fun ReadingScreen(settings: Settings) {
    val overlays = LocalOverlays.current
    var chapter by rememberSaveable { mutableIntStateOf(0) }
    val (titleId, textId) = CHAPTERS[chapter]
    val lang = currentLocale().language
    val body = KitType.Body.copy(lineHeight = 29.sp).typeset(settings.justify, settings.hyphenate, lang)
    val heading = KitType.Title.copy(fontSize = 23.sp, lineHeight = 27.sp)
    val linkPrefix = stringResource(R.string.link_tapped)

    Column(Modifier.fillMaxSize()) {
        Header(
            title = stringResource(titleId),
            subtitle = stringResource(R.string.chapter_of, chapter + 1, CHAPTERS.size),
            left = if (chapter > 0) {
                HeaderAction(Glyphs.Back, stringResource(R.string.chapter_previous), label = stringResource(R.string.chapter_short, chapter)) { chapter-- }
            } else null,
            actions = if (chapter < CHAPTERS.lastIndex) {
                listOf(
                    HeaderAction(Glyphs.Forward, stringResource(R.string.chapter_next), label = stringResource(R.string.chapter_short, chapter + 2), labelFirst = true) { chapter++ },
                )
            } else emptyList(),
        )
        val state = rememberPagedState(chapter)
        val text = stringResource(textId)
        PagedList(state) {
            text.split("\n\n").forEach { block ->
                if (block.startsWith("# ")) {
                    PageText(AnnotatedString(block.removePrefix("# ")), heading, heading = true)
                } else {
                    PageText(linked(block), body, onLink = { overlays.tell("$linkPrefix $it") })
                }
            }
        }
    }
}
