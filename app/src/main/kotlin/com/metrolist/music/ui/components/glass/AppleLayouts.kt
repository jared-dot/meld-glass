package com.metrolist.music.ui.components.glass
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
              backdrop: dev.chrisbanes.haze.HazeState? = LocalGlassBackdrop.current) {
    val shape = CircleShape
    Box(modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp).then(
        if (glass) Modifier.liquidGlass(GlassRole.ActiveControl, backdrop, shape, surfaceColor = if (tint == Color.White) Color(0xFF242426) else MaterialTheme.colorScheme.surface)
        else Modifier.clip(shape).background(fill, shape)
    ).clickable(enabled = enabled, role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), description, Modifier.size(iconSize), tint = tint.copy(alpha = if (enabled) 1f else .32f))
    }
}

@Composable
fun AppleCapsule(label: String, icon: Int, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, backdrop: dev.chrisbanes.haze.HazeState? = null) {
    val shape = RoundedCornerShape(28.dp)
    Row(modifier.height(48.dp).then(if (backdrop != null) Modifier.liquidGlass(GlassRole.FrostedPanel, backdrop, shape) else Modifier.clip(shape).background(MaterialTheme.colorScheme.onSurface.copy(alpha = .075f)).border(1.dp, Color.White.copy(alpha = .45f), shape)).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(20.dp), tint = AppleRed)
        Spacer(Modifier.width(8.dp))
        Text(label, color = AppleRed, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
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
                if (hero) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = .88f)))))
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
