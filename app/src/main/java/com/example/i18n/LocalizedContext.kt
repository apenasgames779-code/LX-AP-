package com.example.i18n

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PT_BR }
val LocalLocalizedContext = staticCompositionLocalOf<Context> { error("LocalLocalizedContext not provided") }

fun createLocalizedContext(base: Context, language: AppLanguage): Context {
    val locale = language.javaLocale
    Locale.setDefault(locale)
    val config = Configuration(base.resources.configuration)
    config.setLocale(locale)
    config.setLocales(LocaleList(locale))
    return base.createConfigurationContext(config)
}

fun applySystemAppLocale(context: Context, languageCodeOrAuto: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val localeManager = context.getSystemService(LocaleManager::class.java)
        localeManager?.applicationLocales = if (languageCodeOrAuto == "auto") {
            LocaleList.getEmptyLocaleList()
        } else {
            val lang = AppLanguage.fromCode(languageCodeOrAuto)
            LocaleList.forLanguageTags(lang.bcp47Tag)
        }
    }
}

@Composable
@ReadOnlyComposable
fun i18nString(@StringRes id: Int): String {
    return LocalLocalizedContext.current.getString(id)
}

@Composable
@ReadOnlyComposable
fun i18nString(@StringRes id: Int, vararg formatArgs: Any): String {
    return LocalLocalizedContext.current.getString(id, *formatArgs)
}
