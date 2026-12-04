/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.metrolist.music.ui.components.glass

import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.staticCompositionLocalOf
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.metrolist.music.ui.theme.GlassTokens
import com.metrolist.music.ui.theme.LocalGlassAppearance
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeSourceRetention
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource

val LocalGlassBackdrop = staticCompositionLocalOf<HazeState?> { null }

/** Mark only the background sibling of glass chrome, never the chrome itself. */
fun Modifier.liquidGlassSource(
    state: HazeState,
    enabled: Boolean = true,
): Modifier = if (enabled && Build.VERSION.SDK_INT >= 31) hazeSource(state) else this

private fun GlassRole.defaultShape(): RoundedCornerShape = when (this) {
    GlassRole.Navigation, GlassRole.MiniPlayer, GlassRole.ActiveControl -> CircleShape
    GlassRole.BottomSheet -> RoundedCornerShape(GlassTokens.SheetRadius)
    else -> RoundedCornerShape(GlassTokens.PanelRadius)
}

/**
 * The caller owns the backdrop state and layout. Keep the source and effect as
 * siblings, with the source drawn first. Full-screen backgrounds and list rows
 * must use Background (or ordinary Compose fills), not chrome roles.
 */
@Composable
fun Modifier.liquidGlass(
    role: GlassRole = GlassRole.Background,
    backdrop: HazeState? = null,
    shape: RoundedCornerShape = role.defaultShape(),
    reduceEffects: Boolean = false,
    surfaceColor: Color = LocalGlassAppearance.current.surface,
): Modifier {
    val appearance = LocalGlassAppearance.current
    val context = LocalContext.current
    val accessibility = remember(context) {
        context.getSystemService(AccessibilityManager::class.java)
    }
    val reduced = reduceEffects || accessibility?.isTouchExplorationEnabled == true
    val effect = resolveGlassEffect(
        role,
        Build.VERSION.SDK_INT,
        backdrop != null,
        reduced,
    )
    val base = surfaceColor.copy(alpha = 1f)
    val fallback = base.copy(
        alpha = if (role == GlassRole.Background && !reduced) 0.88f else 1f,
    )
    val tint = base.copy(
        alpha = if (role == GlassRole.BottomSheet) 0.72f
        else if (appearance.darkTheme) 0.66f
        else 0.70f,
    )
    val elevation = when (role) {
        GlassRole.Navigation,
        GlassRole.MiniPlayer,
        GlassRole.BottomSheet -> GlassTokens.ChromeElevation
        GlassRole.ActiveControl -> GlassTokens.ControlElevation
        else -> 0.dp
    }
    val border = remember(appearance.darkTheme) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(
                    alpha = if (appearance.darkTheme) 0.28f else 0.78f,
                ),
                Color.White.copy(
                    alpha = if (appearance.darkTheme) 0.07f else 0.20f,
                ),
                Color.Black.copy(
                    alpha = if (appearance.darkTheme) 0.25f else 0.09f,
                ),
            ),
        )
    }
    val frame = this
        .then(
            if (elevation > 0.dp) {
                Modifier.shadow(elevation, shape, clip = false)
            } else {
                Modifier
            },
        )
        .clip(shape)
        .then(
            if (role == GlassRole.Background) {
                Modifier
            } else {
                Modifier.border(GlassTokens.BorderWidth, border, shape)
            },
        )

    if (effect == GlassEffect.Fill || backdrop == null) {
        return frame.background(fallback, shape)
    }

    val input = remember(backdrop) {
        HazeInput.Sources(
            state = backdrop,
            retention = HazeSourceRetention.ClearWhenUnavailable,
        )
    }

    // An opaque backing keeps text readable if the selected source disappears.
    val backedFrame = frame.background(base, shape)

    return when (effect) {
        GlassEffect.Fill -> frame.background(fallback, shape)

        GlassEffect.Blur -> {
            val style = remember(base, tint) {
                HazeBlurStyle {
                    backgroundColor(base)
                    blurRadius(GlassTokens.BlurRadius)
                    noiseFactor(0f)
                    colorEffects(
                        listOf(HazeColorEffect.tint(tint)),
                    )
                    fallbackColorEffect(
                        HazeColorEffect.tint(base),
                    )
                }
            }
            backedFrame.hazeBlur(
                input = input,
                style = style,
                performanceMode = HazePerformanceMode.Performance,
            )
        }

        GlassEffect.Refraction -> {
            val style = remember(base, tint, shape, role) {
                GlassStyle {
                    backgroundColor(base)
                    tint(tint)
                    shape(shape)
                    optics(
                        GlassOptics.regular.copy(
                            refractionStrength = 0.55f,
                            refractionDisplacement = 16.dp,
                            refractionDetailIntensity = 0f,
                        ),
                    )
                    specularIntensity(0.35f)
                    ambientResponse(0.12f)
                    edgeShadow(
                        Color.Black.copy(alpha = 0.10f),
                    )
                    chromaticAberrationStrength(
                        if (role == GlassRole.BottomSheet) 0f else 0.10f,
                    )
                }
            }
            backedFrame.hazeGlass(
                input = input,
                style = style,
                performanceMode = HazePerformanceMode.Balanced,
            )
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    role: GlassRole = GlassRole.Background,
    backdrop: HazeState? = null,
    shape: RoundedCornerShape = role.defaultShape(),
    reduceEffects: Boolean = false,
    surfaceColor: Color = LocalGlassAppearance.current.surface,
    contentColor: Color = LocalGlassAppearance.current.foreground,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier.liquidGlass(
                role,
                backdrop,
                shape,
                reduceEffects,
                surfaceColor,
            ),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    role: GlassRole = GlassRole.FrostedPanel,
    backdrop: HazeState? = null,
    reduceEffects: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) = GlassSurface(
    modifier = modifier,
    role = role,
    backdrop = backdrop,
    shape = CircleShape,
    reduceEffects = reduceEffects,
    contentAlignment = Alignment.Center,
    content = content,
)

/** Ordinary buttons use a fill; opt in to ActiveControl for a selected control. */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    backdrop: HazeState? = null,
    reduceEffects: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val appearance = LocalGlassAppearance.current
    val role = if (active && enabled) {
        GlassRole.ActiveControl
    } else {
        GlassRole.Background
    }

    CompositionLocalProvider(
        LocalContentColor provides appearance.foreground.copy(
            alpha = if (enabled) 1f else 0.38f,
        ),
    ) {
        Box(
            modifier = modifier
                .sizeIn(
                    minWidth = GlassTokens.MinimumTouchTarget,
                    minHeight = GlassTokens.MinimumTouchTarget,
                )
                .liquidGlass(
                    role,
                    backdrop,
                    CircleShape,
                    reduceEffects,
                )
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
