/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.metrolist.music.ui.components.glass

/** The role, rather than an arbitrary quality toggle, gates optical refraction. */
enum class GlassRole {
    Background,
    FrostedPanel,
    Navigation,
    MiniPlayer,
    BottomSheet,
    ActiveControl,
}

internal enum class GlassEffect { Fill, Blur, Refraction }

internal fun resolveGlassEffect(
    role: GlassRole,
    sdk: Int,
    hasBackdrop: Boolean,
    reduceEffects: Boolean,
): GlassEffect = when {
    reduceEffects || !hasBackdrop || sdk < 31 -> GlassEffect.Fill
    role == GlassRole.Background -> GlassEffect.Fill
    role == GlassRole.FrostedPanel || sdk < 33 -> GlassEffect.Blur
    else -> GlassEffect.Refraction
}
