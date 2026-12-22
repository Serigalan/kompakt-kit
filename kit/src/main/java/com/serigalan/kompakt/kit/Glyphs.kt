package com.serigalan.kompakt.kit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** Line icons in the manner of Sotto, drawn for the kit: no fills, round 1.8 px strokes on a 24 px grid. */
object Glyphs {
    val Home = glyph {
        moveTo(3.5f, 11.5f); lineTo(12f, 4f); lineTo(20.5f, 11.5f)
        moveTo(6f, 9.5f); lineTo(6f, 20f); lineTo(18f, 20f); lineTo(18f, 9.5f)
        moveTo(10f, 20f); lineTo(10f, 14.5f); lineTo(14f, 14.5f); lineTo(14f, 20f)
    }
    val Search = glyph {
        moveTo(4f, 10.5f)
        arcToRelative(6.5f, 6.5f, 0f, true, true, 13f, 0f)
        arcToRelative(6.5f, 6.5f, 0f, true, true, -13f, 0f)
        moveTo(15.3f, 15.3f); lineTo(20.5f, 20.5f)
    }
    val Tabs = glyph {
        moveTo(8f, 7f); lineTo(8f, 4f); lineTo(20f, 4f); lineTo(20f, 16f); lineTo(17f, 16f)
        moveTo(4f, 8f); lineTo(16f, 8f); lineTo(16f, 20f); lineTo(4f, 20f); close()
    }
    val Menu = glyph {
        moveTo(4f, 6.5f); lineTo(20f, 6.5f)
        moveTo(4f, 12f); lineTo(20f, 12f)
        moveTo(4f, 17.5f); lineTo(20f, 17.5f)
    }
    val Back = glyph {
        moveTo(20f, 12f); lineTo(4.5f, 12f)
        moveTo(10.5f, 6f); lineTo(4.5f, 12f); lineTo(10.5f, 18f)
    }
    val Forward = glyph {
        moveTo(4f, 12f); lineTo(19.5f, 12f)
        moveTo(13.5f, 6f); lineTo(19.5f, 12f); lineTo(13.5f, 18f)
    }
    val Previous = glyph {
        moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f)
    }
    val Next = glyph {
        moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
    }

    /** Thin chevron at the end of a list row that opens a page. */
    val RowNext = glyph {
        moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
    }
    val Collapse = glyph {
        moveTo(5f, 15f); lineTo(12f, 8f); lineTo(19f, 15f)
    }
    val Expand = glyph {
        moveTo(5f, 9f); lineTo(12f, 16f); lineTo(19f, 9f)
    }
    val Close = glyph {
        moveTo(6f, 6f); lineTo(18f, 18f)
        moveTo(18f, 6f); lineTo(6f, 18f)
    }
    val Add = glyph {
        moveTo(12f, 4.5f); lineTo(12f, 19.5f)
        moveTo(4.5f, 12f); lineTo(19.5f, 12f)
    }
    val Check = glyph {
        moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f)
    }
    val Edit = glyph {
        moveTo(4.5f, 19.5f); lineTo(5.5f, 15f); lineTo(15.5f, 5f); lineTo(19f, 8.5f); lineTo(9f, 18.5f); close()
        moveTo(13.5f, 7f); lineTo(17f, 10.5f)
    }
    val Delete = glyph {
        moveTo(4f, 6.5f); lineTo(20f, 6.5f)
        moveTo(9.5f, 6.5f); lineTo(9.5f, 4f); lineTo(14.5f, 4f); lineTo(14.5f, 6.5f)
        moveTo(6.5f, 6.5f); lineTo(7.5f, 20f); lineTo(16.5f, 20f); lineTo(17.5f, 6.5f)
        moveTo(10f, 10f); lineTo(10f, 16.5f)
        moveTo(14f, 10f); lineTo(14f, 16.5f)
    }
    val Warning = glyph {
        moveTo(12f, 3.5f); lineTo(21f, 19.5f); lineTo(3f, 19.5f); close()
        moveTo(12f, 9.5f); lineTo(12f, 13.5f)
        moveTo(12f, 16.6f); lineTo(12f, 16.7f)
    }
    val Settings = glyph {
        moveTo(4f, 7f); lineTo(12.5f, 7f)
        moveTo(17.5f, 7f); lineTo(20f, 7f)
        moveTo(13f, 7f); arcToRelative(2f, 2f, 0f, true, true, 4f, 0f); arcToRelative(2f, 2f, 0f, true, true, -4f, 0f)
        moveTo(4f, 12f); lineTo(6.5f, 12f)
        moveTo(11.5f, 12f); lineTo(20f, 12f)
        moveTo(7f, 12f); arcToRelative(2f, 2f, 0f, true, true, 4f, 0f); arcToRelative(2f, 2f, 0f, true, true, -4f, 0f)
        moveTo(4f, 17f); lineTo(13.5f, 17f)
        moveTo(18.5f, 17f); lineTo(20f, 17f)
        moveTo(14f, 17f); arcToRelative(2f, 2f, 0f, true, true, 4f, 0f); arcToRelative(2f, 2f, 0f, true, true, -4f, 0f)
    }
    val Calendar = glyph {
        moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 20f); lineTo(4f, 20f); close()
        moveTo(4f, 10f); lineTo(20f, 10f)
        moveTo(8f, 3.5f); lineTo(8f, 7.5f)
        moveTo(16f, 3.5f); lineTo(16f, 7.5f)
    }
    val Clock = glyph {
        moveTo(3.5f, 12f)
        arcToRelative(8.5f, 8.5f, 0f, true, true, 17f, 0f)
        arcToRelative(8.5f, 8.5f, 0f, true, true, -17f, 0f)
        moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15f, 14f)
    }
    val Bell = glyph {
        moveTo(6f, 16.5f); lineTo(6f, 11f)
        quadTo(6f, 5f, 12f, 5f); quadTo(18f, 5f, 18f, 11f)
        lineTo(18f, 16.5f)
        moveTo(4.5f, 16.5f); lineTo(19.5f, 16.5f)
        moveTo(10f, 19.5f); lineTo(14f, 19.5f)
    }
    val Person = glyph {
        moveTo(8.5f, 8f)
        arcToRelative(3.5f, 3.5f, 0f, true, true, 7f, 0f)
        arcToRelative(3.5f, 3.5f, 0f, true, true, -7f, 0f)
        moveTo(5f, 20f); quadTo(5f, 13.5f, 12f, 13.5f); quadTo(19f, 13.5f, 19f, 20f)
    }
    val Message = glyph {
        moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 16f); lineTo(10f, 16f); lineTo(6f, 19.5f); lineTo(6f, 16f); lineTo(4f, 16f); close()
    }
    /** An envelope. */
    val Mail = glyph {
        moveTo(3.5f, 5.5f); lineTo(20.5f, 5.5f); lineTo(20.5f, 18.5f); lineTo(3.5f, 18.5f); close()
        moveTo(3.5f, 6.5f); lineTo(12f, 13f); lineTo(20.5f, 6.5f)
    }
    /** The speech bubble with the dot of an unread conversation at its corner. */
    val Unread = glyph {
        moveTo(12.5f, 5f); lineTo(4f, 5f); lineTo(4f, 16f); lineTo(6f, 16f); lineTo(6f, 19.5f); lineTo(10f, 16f); lineTo(20f, 16f); lineTo(20f, 11.5f)
        ring(18.5f, 6f, 2.1f)
        ring(18.5f, 6f, 0.8f)
    }
    /** Paper plane pointing right. */
    val Send = glyph {
        moveTo(3.5f, 4.5f); lineTo(20.5f, 12f); lineTo(3.5f, 19.5f); lineTo(6.5f, 12f); close()
        moveTo(6.5f, 12f); lineTo(13.5f, 12f)
    }

    /** Bent arrow to the left: answer. */
    val Reply = glyph {
        moveTo(9f, 5.5f); lineTo(4f, 10.5f); lineTo(9f, 15.5f)
        moveTo(4f, 10.5f); lineTo(14.5f, 10.5f); quadTo(20f, 10.5f, 20f, 16f); lineTo(20f, 18.5f)
    }

    /** Three rings: more that can be done. */
    val More = glyph { ring(5f, 12f, 1.9f); ring(12f, 12f, 1.9f); ring(19f, 12f, 1.9f) }
    val AddCircle = glyph {
        ring(12f, 12f, 9f)
        moveTo(12f, 8f); lineTo(12f, 16f)
        moveTo(8f, 12f); lineTo(16f, 12f)
    }
    val Unchosen = glyph { ring(12f, 12f, 9f) }
    val Chosen = glyph {
        ring(12f, 12f, 9f)
        moveTo(7.8f, 12.3f); lineTo(10.8f, 15.3f); lineTo(16.2f, 9f)
    }
    val Star = glyph {
        // Five points on a circle of 9.5 around (12, 12.8), the inner ones on one of 4.
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) 9.5 else 4.0
            val angle = Math.toRadians(-90.0 + 36 * i)
            val x = (12 + radius * cos(angle)).toFloat()
            val y = (12.8 + radius * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    val Phone = glyph {
        moveTo(5f, 4f); lineTo(8.5f, 4f); lineTo(10.2f, 8.5f); lineTo(8f, 10.2f)
        quadTo(9.8f, 14.2f, 13.8f, 16f)
        lineTo(15.5f, 13.8f); lineTo(20f, 15.5f); lineTo(20f, 19f)
        quadTo(20f, 20.2f, 18.8f, 20.2f)
        quadTo(4.8f, 19.2f, 3.8f, 5.2f)
        quadTo(3.8f, 4f, 5f, 4f)
        close()
    }
    val Mic = glyph { microphone() }
    val MicOff = glyph { microphone(); moveTo(4f, 3.5f); lineTo(20f, 20.5f) }
    val Speaker = glyph {
        moveTo(3.5f, 9f); lineTo(7f, 9f); lineTo(11.5f, 5f); lineTo(11.5f, 19f); lineTo(7f, 15f); lineTo(3.5f, 15f); close()
        moveTo(15f, 9f); quadTo(17f, 12f, 15f, 15f)
        moveTo(18f, 6.5f); quadTo(22f, 12f, 18f, 17.5f)
    }
    val Headset = glyph {
        moveTo(4f, 15f); lineTo(4f, 12f); arcToRelative(8f, 8f, 0f, false, true, 16f, 0f); lineTo(20f, 15f)
        moveTo(4f, 13.5f); lineTo(7.5f, 13.5f); lineTo(7.5f, 20f); lineTo(4f, 20f); close()
        moveTo(20f, 13.5f); lineTo(16.5f, 13.5f); lineTo(16.5f, 20f); lineTo(20f, 20f); close()
    }
    val Bluetooth = glyph {
        moveTo(7f, 7.5f); lineTo(17f, 16.5f); lineTo(12f, 21f); lineTo(12f, 3f); lineTo(17f, 7.5f); lineTo(7f, 16.5f)
    }
    val Play = glyph { moveTo(7.5f, 5f); lineTo(19f, 12f); lineTo(7.5f, 19f); close() }
    val Stop = glyph { moveTo(6.5f, 6.5f); lineTo(17.5f, 6.5f); lineTo(17.5f, 17.5f); lineTo(6.5f, 17.5f); close() }

    /** A page with a folded corner. */
    val File = glyph {
        moveTo(5.5f, 3.5f); lineTo(13.5f, 3.5f); lineTo(18.5f, 8.5f); lineTo(18.5f, 20.5f); lineTo(5.5f, 20.5f); close()
        moveTo(13.5f, 3.5f); lineTo(13.5f, 8.5f); lineTo(18.5f, 8.5f)
    }
    /** A pin on a map. */
    val Place = glyph {
        moveTo(12f, 20.5f); quadTo(5f, 14f, 5f, 10f)
        arcToRelative(7f, 7f, 0f, true, true, 14f, 0f)
        quadTo(19f, 14f, 12f, 20.5f); close()
        ring(12f, 10f, 2.4f)
    }
    val Overview = glyph {
        moveTo(4.5f, 6.5f); lineTo(4.6f, 6.5f)
        moveTo(4.5f, 12f); lineTo(4.6f, 12f)
        moveTo(4.5f, 17.5f); lineTo(4.6f, 17.5f)
        moveTo(9f, 6.5f); lineTo(20f, 6.5f)
        moveTo(9f, 12f); lineTo(20f, 12f)
        moveTo(9f, 17.5f); lineTo(20f, 17.5f)
    }

    /** Arrow into a tray: save for offline use. */
    val Download = glyph {
        moveTo(12f, 4f); lineTo(12f, 14.5f)
        moveTo(7.5f, 10f); lineTo(12f, 14.5f); lineTo(16.5f, 10f)
        moveTo(4.5f, 15f); lineTo(4.5f, 19.5f); lineTo(19.5f, 19.5f); lineTo(19.5f, 15f)
    }

    /** Check mark over a tray: saved for offline use. */
    val Downloaded = glyph {
        moveTo(7f, 9.5f); lineTo(10.5f, 13f); lineTo(17f, 6.5f)
        moveTo(4.5f, 15f); lineTo(4.5f, 19.5f); lineTo(19.5f, 19.5f); lineTo(19.5f, 15f)
    }
    val Picture = glyph {
        moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 19f); lineTo(3f, 19f); close()
        moveTo(3f, 16.5f); lineTo(8.5f, 11f); lineTo(13f, 15.5f); lineTo(15.5f, 13f); lineTo(21f, 18f)
        moveTo(14.5f, 9f)
        arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
        arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
    }

    /** Every glyph with its name, for a catalogue. */
    val all: List<Pair<String, ImageVector>> by lazy {
        listOf(
            "Home" to Home, "Search" to Search, "Tabs" to Tabs, "Menu" to Menu,
            "Back" to Back, "Forward" to Forward, "Previous" to Previous, "Next" to Next,
            "RowNext" to RowNext, "Collapse" to Collapse, "Expand" to Expand, "Close" to Close,
            "Add" to Add, "Check" to Check, "Edit" to Edit, "Delete" to Delete,
            "Warning" to Warning, "Settings" to Settings, "Calendar" to Calendar, "Clock" to Clock,
            "Bell" to Bell, "Person" to Person, "Message" to Message, "Send" to Send,
            "Reply" to Reply, "More" to More, "AddCircle" to AddCircle, "Unchosen" to Unchosen,
            "Chosen" to Chosen, "Star" to Star, "Phone" to Phone, "Mic" to Mic,
            "MicOff" to MicOff, "Speaker" to Speaker, "Headset" to Headset, "Bluetooth" to Bluetooth,
            "Play" to Play, "Stop" to Stop, "File" to File, "Picture" to Picture,
            "Overview" to Overview, "Download" to Download, "Downloaded" to Downloaded,
            "Place" to Place, "Unread" to Unread, "Mail" to Mail,
        )
    }

    private fun PathBuilder.ring(x: Float, y: Float, radius: Float) {
        moveTo(x - radius, y)
        arcToRelative(radius, radius, 0f, true, true, 2 * radius, 0f)
        arcToRelative(radius, radius, 0f, true, true, -2 * radius, 0f)
    }

    private fun PathBuilder.microphone() {
        moveTo(9f, 6.5f)
        arcToRelative(3f, 3f, 0f, false, true, 6f, 0f)
        lineTo(15f, 11f)
        arcToRelative(3f, 3f, 0f, false, true, -6f, 0f)
        close()
        moveTo(5.5f, 11f); quadTo(5.5f, 17f, 12f, 17f); quadTo(18.5f, 17f, 18.5f, 11f)
        moveTo(12f, 17f); lineTo(12f, 20.5f)
    }

    private fun glyph(build: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = PathData(build),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
}
