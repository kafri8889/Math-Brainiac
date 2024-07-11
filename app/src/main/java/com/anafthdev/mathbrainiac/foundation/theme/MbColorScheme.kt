package com.anafthdev.mathbrainiac.foundation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MbColorScheme(
    val primary: Color = Color.Unspecified,
    val onPrimary: Color = Color.Unspecified,
    val primary2: Color = Color.Unspecified,
    val onPrimary2: Color = Color.Unspecified,
    val primaryContainer: Color = Color.Unspecified,
    val onPrimaryContainer: Color = Color.Unspecified,

    val secondary: Color = Color.Unspecified,
    val secondaryContainer: Color = Color.Unspecified,

    val green: Color = Color.Unspecified,
    val greenContainer: Color = Color.Unspecified,

    val red: Color = Color.Unspecified,
    val redContainer: Color = Color.Unspecified,

    val textLight: Color = Color.Unspecified,
    val textDark: Color = Color.Unspecified,
) {
    fun contentColorOf(color: Color): Color {
        return when (color) {
            primary -> onPrimary
            primary2 -> onPrimary2
            secondary -> textLight
            green -> textLight
            red -> textLight
            else -> Color.Unspecified
        }
    }
}

val LocalMbColorScheme = staticCompositionLocalOf {
    MbColorScheme()
}
