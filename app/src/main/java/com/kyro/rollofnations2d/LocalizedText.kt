package com.kyro.rollofnations2d

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle

val LocalAppLanguage = compositionLocalOf { "en" }

@Composable
fun AppLanguageProvider(language: String, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppLanguage provides language, content = content)
}

/** Text that applies Burmese date/digit and known status-phrase formatting centrally. */
@Composable
fun LocalizedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current
) {
    val language = LocalAppLanguage.current
    Text(
        text = MyanmarFormatter.formatText(text, language),
        modifier = modifier,
        style = style
    )
}
