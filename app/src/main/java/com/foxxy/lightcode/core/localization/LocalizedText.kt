package com.foxxy.lightcode.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

@Immutable
data class LText(
    val id: String,
    val en: String,
) {
    fun resolve(languageTag: String): String =
        if (languageTag.lowercase().startsWith("en")) en else id

    @Composable
    @ReadOnlyComposable
    fun text(): String {
        val language = LocalConfiguration.current.locales[0].language
        return resolve(language)
    }

    fun format(languageTag: String, vararg args: Any): String =
        runCatching { String.format(resolve(languageTag), *args) }.getOrElse { resolve(languageTag) }
}

@Composable
@ReadOnlyComposable
fun currentLanguageTag(): String = LocalConfiguration.current.locales[0].toLanguageTag()

fun currentLanguageTagFromResources(language: String): String = language
