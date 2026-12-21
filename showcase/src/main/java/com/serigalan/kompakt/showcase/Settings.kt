package com.serigalan.kompakt.showcase

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.serigalan.kompakt.kit.VolumeKeys

/** The few settings of the showcase, kept between starts. */
class Settings(private val prefs: SharedPreferences) {
    private var langState by mutableStateOf(prefs.getString("lang", null))
    private var volumeState by mutableStateOf(
        VolumeKeys.entries.firstOrNull { it.name == prefs.getString("volume", null) } ?: VolumeKeys.DOWN_FORWARD,
    )
    private var justifyState by mutableStateOf(prefs.getBoolean("justify", true))
    private var hyphenateState by mutableStateOf(prefs.getBoolean("hyphenate", true))

    /** Interface language tag, or null for the phone's language. */
    var lang: String?
        get() = langState
        set(value) {
            langState = value
            prefs.edit().putString("lang", value).apply()
        }

    var volume: VolumeKeys
        get() = volumeState
        set(value) {
            volumeState = value
            prefs.edit().putString("volume", value.name).apply()
        }

    var justify: Boolean
        get() = justifyState
        set(value) {
            justifyState = value
            prefs.edit().putBoolean("justify", value).apply()
        }

    var hyphenate: Boolean
        get() = hyphenateState
        set(value) {
            hyphenateState = value
            prefs.edit().putBoolean("hyphenate", value).apply()
        }
}
