package com.metrolist.music.ui.components.glass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import com.metrolist.music.ui.theme.rememberArtworkPalette
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.remember
import dev.chrisbanes.haze.HazeState

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import com.metrolist.music.R

val AppleRed = Color(0xFFFA243C)

@Composable
fun AppleIcon(icon: Int, description: String, onClick: () -> Unit, modifier: Modifier = Modifier,
              tint: Color = MaterialTheme.colorScheme.onSurface, iconSize: Dp = 24.dp,
              glass: Boolean = false, enabled: Boolean = true, fill: Color = Color.Transparent,
              backdrop: dev.chrisbanes.haze.HazeState? = LocalGlassBackdrop.current,
              glassTint: Color = MaterialTheme.colorScheme.surface) {
    val shape = CircleShape
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .88f else 1f, spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "controlPress")
    Box(modifier.graphicsLayer { scaleX = scale; scaleY = scale }.sizeIn(minWidth = 44.dp, minHeight = 44.dp).then(
        if (glass) Modifier.liquidGlass(GlassRole.ActiveControl, backdrop, shape, surfaceColor = glassTint)
        else Modifier.clip(shape).background(fill, shape)
    ).clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), description, Modifier.size(iconSize), tint = tint.copy(alpha = if (enabled) 1f else .32f))
    }
}

@Composable
fun AppleCapsule(label: String, icon: Int, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, backdrop: dev.chrisbanes.haze.HazeState? = LocalCollectionBackdrop.current) {
    val shape = RoundedCornerShape(28.dp)
    val interaction = remember { MutableInteractionSource() }
    Row(modifier.applePress(interaction, enabled).height(48.dp).then(Modifier.liquidGlass(GlassRole.FrostedPanel, backdrop, shape, surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh)).clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(20.dp), tint = AppleRed.copy(alpha = if (enabled) 1f else .35f))
        Spacer(Modifier.width(8.dp))
        Text(label, color = AppleRed.copy(alpha = if (enabled) 1f else .35f), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
fun AppleEditorialCard(title: String, subtitle: String, artwork: String?, modifier: Modifier = Modifier,
                       width: Dp = 150.dp, hero: Boolean = false, playable: Boolean = false) {
    Column(Modifier.width(width).then(modifier)) {
        val shape = RoundedCornerShape(if (hero) 16.dp else 12.dp)
        Box(Modifier.fillMaxWidth().height(if (hero) 280.dp else width).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant)) {
            val heroBackdrop = remember { HazeState() }
            Box(Modifier.fillMaxSize().then(if (hero) Modifier.liquidGlassSource(heroBackdrop) else Modifier)) {
                AsyncImage(artwork, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                if (hero) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, .28f to Color.Transparent, .52f to Color.Black.copy(alpha = .52f), .76f to Color.Black.copy(alpha = .86f), 1f to Color.Black.copy(alpha = .96f))))
            }
            if (hero) {
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 21.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (subtitle.isNotBlank()) Text(subtitle, color = Color.White.copy(alpha = .78f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (playable) {
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.liquidGlass(GlassRole.FrostedPanel, heroBackdrop, CircleShape, surfaceColor = Color(0xFF242426)).padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.play), null, Modifier.size(15.dp), tint = Color.White)
                            Text("Play", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        if (!hero) {
            Text(title, Modifier.padding(top = 7.dp), fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Full viewport cover wash with a contrast-safe surface at both ends. */
@Composable
fun Modifier.artworkWash(artwork: String?): Modifier {
    val palette = rememberArtworkPalette(artwork)
    val surface = MaterialTheme.colorScheme.surface
    val dark = com.metrolist.music.ui.theme.LocalGlassAppearance.current.darkTheme
    val top = if (artwork.isNullOrBlank()) surface else lerp(surface, palette.first(), if (dark) .65f else .36f)
    val bottom = if (artwork.isNullOrBlank()) surface else lerp(surface, palette.last(), if (dark) .44f else .18f)
    return this.background(Brush.verticalGradient(listOf(top, bottom, bottom)))
}

@Composable
fun ApplePlaylistArtwork(artwork: String?, title: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Box(modifier.size(220.dp).shadow(18.dp, shape).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        if (artwork.isNullOrBlank()) Icon(painterResource(R.drawable.queue_music), null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        else AsyncImage(artwork, title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

internal val LocalCollectionBackdrop = staticCompositionLocalOf<HazeState?> { null }

/** Separate captured artwork from collection UI to avoid self-refraction. */
@Composable
fun AppleCollectionSurface(artwork: String?, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val backdrop = remember { HazeState() }
    Box(modifier.fillMaxSize()) {
        Box(Modifier.matchParentSize().liquidGlassSource(backdrop).artworkWash(artwork))
        CompositionLocalProvider(LocalCollectionBackdrop provides backdrop) {
            content()
        }
    }
}
