package io.alexsander.shoplistly.utils

import android.content.Context
import android.content.ContextWrapper
import java.util.Locale
import androidx.compose.runtime.compositionLocalOf

class LocaleContextWrapper(base: Context) : ContextWrapper(base) {

    companion object {
        fun wrap(context: Context, newLocale: Locale): ContextWrapper {
            var context = context
            val resources = context.resources
            val configuration = resources.configuration

            // Para API 24 e superior, use createConfigurationContext
            configuration.setLocale(newLocale)
            context = context.createConfigurationContext(configuration)
            return LocaleContextWrapper(context)
        }
    }


}

val LocalAppLanguage = compositionLocalOf { "system" }