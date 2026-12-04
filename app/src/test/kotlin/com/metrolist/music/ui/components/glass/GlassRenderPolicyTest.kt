package com.metrolist.music.ui.components.glass

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassRenderPolicyTest {
    @Test
    fun backgroundsNeverUseAnOpticalEffect() {
        for (sdk in 26..37) {
            assertEquals(GlassEffect.Fill, resolveGlassEffect(GlassRole.Background, sdk, true, false))
        }
    }

    @Test
    fun panelsUseBlurButNeverRefraction() {
        for (sdk in 31..37) {
            assertEquals(GlassEffect.Blur, resolveGlassEffect(GlassRole.FrostedPanel, sdk, true, false))
        }
    }

    @Test
    fun onlyChromeUsesRefractionOnSupportedDevices() {
        val chrome = listOf(GlassRole.Navigation, GlassRole.MiniPlayer, GlassRole.BottomSheet, GlassRole.ActiveControl)
        for (role in chrome) {
            assertEquals(GlassEffect.Blur, resolveGlassEffect(role, 31, true, false))
            assertEquals(GlassEffect.Blur, resolveGlassEffect(role, 32, true, false))
            assertEquals(GlassEffect.Refraction, resolveGlassEffect(role, 33, true, false))
            assertEquals(GlassEffect.Refraction, resolveGlassEffect(role, 37, true, false))
        }
    }

    @Test
    fun oldDevicesMissingSourcesAndReducedEffectsUseFill() {
        for (role in GlassRole.entries) {
            for (sdk in 26..30) {
                assertEquals(GlassEffect.Fill, resolveGlassEffect(role, sdk, true, false))
            }
            assertEquals(GlassEffect.Fill, resolveGlassEffect(role, 37, false, false))
            assertEquals(GlassEffect.Fill, resolveGlassEffect(role, 37, true, true))
        }
    }
}
