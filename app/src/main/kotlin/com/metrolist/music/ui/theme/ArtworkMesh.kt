package com.metrolist.music.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Layered radial fields approximate a mesh without a full-screen refraction pass. */
@Composable
fun ArtworkMesh(colors: List<Color>, modifier: Modifier = Modifier, animated: Boolean = true, scrim: Color = Color.Black.copy(alpha = 0.56f)) {
    if (colors.isEmpty()) return
    val phase = if (animated) {
        rememberInfiniteTransition(label = "artworkMesh").animateFloat(
            initialValue = 0f, targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
            label = "meshPhase",
        )
    } else null
    val fieldColors = remember(colors) { colors.take(3) }
    Canvas(modifier) {
        val angle = phase?.value ?: 0f
        val radius = maxOf(size.width, size.height) * 0.85f
        if (radius <= 0f) return@Canvas
        drawRect(colors.last())
        fieldColors.forEachIndexed { index, color ->
            val offset = angle + index * 2.1f
            val center = Offset(size.width * (0.5f + 0.32f * cos(offset)), size.height * (0.5f + 0.34f * sin(offset)))
            drawRect(Brush.radialGradient(listOf(color, color.copy(alpha = 0.50f), color.copy(alpha = 0f)), center, radius))
        }
        drawRect(scrim)
    }
}

@Composable
fun ArtworkHeader(artwork: String?, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val context = LocalContext.current
    val surface = MaterialTheme.colorScheme.surface
    val fallback = surface.toArgb()
    var colors by remember(artwork, fallback) { mutableStateOf(emptyList<Color>()) }
    LaunchedEffect(artwork, fallback) {
        if (!artwork.isNullOrBlank()) {
            colors = withContext(Dispatchers.IO) {
                try {
                    val result = context.imageLoader.execute(ImageRequest.Builder(context).data(artwork).size(96, 96).allowHardware(false).build())
                    val bitmap = result.image?.toBitmap()
                    if (bitmap == null) emptyList() else PlayerColorExtractor.extractGradientColors(Palette.from(bitmap).generate(), fallback)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (_: Exception) { emptyList() }
            }
        }
    }
    Box(modifier) {
        ArtworkMesh(colors, Modifier.matchParentSize(), animated = false, scrim = surface.copy(alpha = if (com.metrolist.music.ui.theme.LocalGlassAppearance.current.darkTheme) .48f else .72f))
        content()
    }
}

@Composable
fun rememberArtworkPalette(artwork: String?): List<Color> {
    val context = LocalContext.current
    val fallback = remember { listOf(Color(0xFF5A223B), Color(0xFF253C58), Color(0xFF753D38), Color(0xFF181522)) }
    var colors by remember(artwork) { mutableStateOf(fallback) }
    LaunchedEffect(artwork) {
        if (!artwork.isNullOrBlank()) {
            val extracted = withContext(Dispatchers.IO) {
                try {
                    val bitmap = context.imageLoader.execute(ImageRequest.Builder(context).data(artwork).size(96, 96).allowHardware(false).build()).image?.toBitmap()
                    bitmap?.let {
                        val palette = Palette.from(it).maximumColorCount(12).generate()
                        listOfNotNull(palette.vibrantSwatch, palette.dominantSwatch, palette.mutedSwatch, palette.darkVibrantSwatch).distinctBy { sw -> sw.rgb }.map { sw ->
                            val c = Color(sw.rgb)
                            Color(c.red * .74f, c.green * .74f, c.blue * .74f)
                        }
                    }.orEmpty()
                } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled } catch (_: Exception) { emptyList() }
            }
            colors = (extracted + fallback).distinct().take(4)
        }
    }
    return colors
}
