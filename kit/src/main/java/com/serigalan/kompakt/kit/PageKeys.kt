package com.serigalan.kompakt.kit

import android.media.AudioManager
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity

/** Which volume key turns forward; with [OFF] the volume keys change the volume. */
enum class VolumeKeys { DOWN_FORWARD, UP_FORWARD, OFF }

/**
 * Sends the Kompakt's volume keys, page keys and left/right keys to the screen's
 * [KeyTurnTarget]. Call [install] in onCreate after setContent, [hold] in onResume and after
 * leaving a text field, and [dispatch] from Activity.dispatchKeyEvent.
 *
 * Like the Bible app, an invisible focusable view holds the focus, so the keys never get lost
 * in Compose's focus system. While a text field is edited the keys go to it; while music plays
 * the volume keys change the volume.
 */
class PageKeys(
    private val activity: ComponentActivity,
    private val volume: () -> VolumeKeys = { VolumeKeys.DOWN_FORWARD },
) {
    private var holder: View? = null

    fun install() {
        activity.volumeControlStream = AudioManager.STREAM_MUSIC
        val view = View(activity).apply {
            isFocusable = true
            isFocusableInTouchMode = true
            defaultFocusHighlightEnabled = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        activity.addContentView(view, ViewGroup.LayoutParams(1, 1))
        holder = view
    }

    private fun editing(): Boolean = activity.currentFocus?.onCheckIsTextEditor() == true

    /** Takes the focus back from Compose, unless a text field is being edited. */
    fun hold() {
        if (!editing()) holder?.requestFocus()
    }

    /** True when the key was used to turn a page (or held back for it). */
    fun dispatch(event: KeyEvent): Boolean {
        val target = KeyTurns.target ?: return false
        if (editing()) return false
        val forward: Boolean = when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_PAGE_DOWN -> true
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_PAGE_UP -> false
            KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_VOLUME_UP -> {
                val mode = volume()
                val audio = activity.getSystemService(AudioManager::class.java)
                if (mode == VolumeKeys.OFF || audio?.isMusicActive == true) return false
                (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) == (mode == VolumeKeys.DOWN_FORWARD)
            }
            else -> return false
        }
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) target(forward)
        return true
    }
}
