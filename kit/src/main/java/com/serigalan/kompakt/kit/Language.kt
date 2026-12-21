package com.serigalan.kompakt.kit

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Shows [content] in the interface language [tag], or in the phone's language for null:
 * strings are read from resources of that language without restarting the activity.
 */
@Composable
fun AppLanguage(tag: String?, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val (localContext, localConfiguration) = remember(tag, context, configuration) {
        if (tag == null) {
            context to configuration
        } else {
            val config = Configuration(configuration).apply { setLocales(android.os.LocaleList(Locale.forLanguageTag(tag))) }
            val resources = context.createConfigurationContext(config).resources
            val wrapped: Context = object : ContextWrapper(context) {
                override fun getResources(): Resources = resources
            }
            wrapped to config
        }
    }
    CompositionLocalProvider(LocalContext provides localContext, LocalConfiguration provides localConfiguration, content = content)
}
