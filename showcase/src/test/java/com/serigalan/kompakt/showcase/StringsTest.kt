package com.serigalan.kompakt.showcase

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/** Every text of the showcase has a German translation, with the same placeholders and as many items. */
class StringsTest {

    private fun texts(folder: String): Map<String, String> {
        val file = File("src/main/res/$folder/strings.xml")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val result = mutableMapOf<String, String>()
        for (tag in listOf("string", "plurals", "string-array")) {
            val nodes = document.getElementsByTagName(tag)
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                if (element.getAttribute("translatable") == "false") continue
                val text = if (tag == "string-array") {
                    val items = element.getElementsByTagName("item")
                    (0 until items.length).joinToString("\n") { items.item(it).textContent.count { c -> c == '|' }.toString() }
                } else element.textContent
                result[tag + ":" + element.getAttribute("name")] = text
            }
        }
        return result
    }

    private val placeholder = Regex("%(\\d+\\$)?[-#+ 0,(]*\\d*(\\.\\d+)?[a-zA-Z]")
    private val link = Regex("\\[[^]]+]")

    @Test fun germanMatchesEnglish() {
        val english = texts("values")
        val german = texts("values-de")
        assertTrue(english.isNotEmpty())
        assertEquals(english.keys.sorted(), german.keys.sorted())
        for ((key, text) in english) {
            val other = german.getValue(key)
            assertEquals(key, placeholder.findAll(text).map { it.value }.toList(), placeholder.findAll(other).map { it.value }.toList())
            assertEquals(key, link.findAll(text).count(), link.findAll(other).count())
            // For string arrays the text is the number of fields of every item.
            if (key.startsWith("string-array:")) assertEquals(key, text, other)
        }
    }
}
