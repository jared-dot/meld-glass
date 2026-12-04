/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.metrolist.music.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GlassAppearance(
    val darkTheme: Boolean,
    val pureBlack: Boolean = false,
) {
    val surface: Color
        get() = when {
            darkTheme && pureBlack -> Color.Black
            darkTheme -> Color.Black
            else -> Color.White
        }

    val foreground: Color
        get() = if (darkTheme) Color.White else Color.Black
}

val LocalGlassAppearance = staticCompositionLocalOf { GlassAppearance(darkTheme = false) }

object GlassTokens {
    val ScreenPadding = 20.dp
    val SectionSpacing = 24.dp
    val ItemSpacing = 12.dp
    val FloatingMargin = 12.dp
    val FloatingGap = 8.dp
    val PanelRadius = 24.dp
    val SheetRadius = 28.dp
    val ArtworkRadius = 18.dp
    val MinimumTouchTarget = 48.dp
    val BorderWidth = 1.dp
    val ChromeElevation = 6.dp
    val ControlElevation = 2.dp
    val BlurRadius = 14.dp
}
