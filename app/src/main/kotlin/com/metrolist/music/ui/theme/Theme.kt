/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score

val DefaultThemeColor = Color(0xFFFA243C)

@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    content: @Composable () -> Unit,
) {
    val red = Color(0xFFFA243C)
    val colorScheme = if (darkTheme) androidx.compose.material3.darkColorScheme(
        primary = red, onPrimary = Color.White, secondary = Color(0xFFB3B3B8), tertiary = red,
        background = Color.Black, surface = Color.Black, onBackground = Color.White, onSurface = Color.White,
        surfaceVariant = Color(0xFF242426), onSurfaceVariant = Color(0xFFB3B3B8),
        surfaceContainer = Color(0xFF19191B), surfaceContainerHigh = Color(0xFF29292B),
        surfaceContainerLow = Color(0xFF121214), surfaceContainerLowest = Color.Black, surfaceContainerHighest = Color(0xFF343438),
        inverseSurface = Color(0xFFF2F2F7), inverseOnSurface = Color.Black, inversePrimary = Color(0xFFB90F2B),
        surfaceTint = Color.Transparent, outlineVariant = Color(0xFF38383C),
        primaryContainer = Color(0xFF3E1820), onPrimaryContainer = Color.White,
        secondaryContainer = Color(0xFF29292B), onSecondaryContainer = Color.White,
        tertiaryContainer = Color(0xFF3E1820), onTertiaryContainer = Color.White, onSecondary = Color.Black, onTertiary = Color.White,
        outline = Color(0xFF55555A), error = red,
    ) else androidx.compose.material3.lightColorScheme(
        primary = red, onPrimary = Color.White, secondary = Color(0xFF646469), tertiary = red,
        background = Color.White, surface = Color.White, onBackground = Color.Black, onSurface = Color.Black,
        surfaceVariant = Color(0xFFF2F2F7), onSurfaceVariant = Color(0xFF646469),
        surfaceContainer = Color(0xFFF7F7F9), surfaceContainerHigh = Color(0xFFEDEDF0),
        surfaceContainerLow = Color(0xFFFAFAFB), surfaceContainerLowest = Color.White, surfaceContainerHighest = Color(0xFFE5E5EA),
        inverseSurface = Color(0xFF242426), inverseOnSurface = Color.White, inversePrimary = Color(0xFFFF647B),
        surfaceTint = Color.Transparent, outlineVariant = Color(0xFFDADAE0),
        primaryContainer = Color(0xFFFFE5E9), onPrimaryContainer = Color(0xFF9D1428),
        secondaryContainer = Color(0xFFF2F2F7), onSecondaryContainer = Color.Black,
        tertiaryContainer = Color(0xFFFFE5E9), onTertiaryContainer = Color(0xFF9D1428), onSecondary = Color.White, onTertiary = Color.White,
        outline = Color(0xFFB9B9BF), error = red,
    )
    // Use standard MaterialTheme instead of MaterialExpressiveTheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MeldTypography,
        shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(30.dp)),
    ) {
        CompositionLocalProvider(
            LocalGlassAppearance provides GlassAppearance(darkTheme, pureBlack),
            content = content,
        )
    }
}

fun Bitmap.extractThemeColor(): Color = Color(
    Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .rankedColors(1, DefaultThemeColor.toArgb())
        .first()
)

internal fun Palette.rankedColors(
    desiredColorCount: Int,
    fallbackColor: Int,
): List<Int> = Score.score(
    swatches.associate { it.rgb to it.population },
    desiredColorCount,
    fallbackColor,
    true,
)

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
