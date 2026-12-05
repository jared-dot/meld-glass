/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.component
import com.metrolist.music.ui.components.glass.applePress
import com.metrolist.music.ui.components.glass.AppleMotion
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.ExperimentalFoundationApi
import com.metrolist.music.ui.components.glass.AppleRed
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.dp
import com.metrolist.music.ui.components.glass.GlassRole
import com.metrolist.music.ui.components.glass.LocalGlassBackdrop
import com.metrolist.music.ui.components.glass.liquidGlass
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.metrolist.music.ui.screens.Screens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Stable
private fun isRouteSelected(currentRoute: String?, screenRoute: String, navigationItems: List<Screens>): Boolean {
    if (currentRoute == null) return false
    if (currentRoute == screenRoute) return true
    if (navigationItems.any { it.route == screenRoute } &&
        currentRoute.startsWith("$screenRoute/")) return true

    // Fix: match the route template, not the resolved route
    if (screenRoute == "search_input" &&
        (currentRoute.startsWith("search/") || currentRoute == "search/{query}")) return true

    return false
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppNavigationRail(
    navigationItems: List<Screens>,
    currentRoute: String?,
    onItemClick: (Screens, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    onSearchLongClick: (() -> Unit)? = null,
    onHomeLongHold: (() -> Unit)? = null,
) {
    if (navigationItems.isEmpty()) return
    val selectedIndex = navigationItems.indexOfFirst { isRouteSelected(currentRoute, it.route, navigationItems) }
    val backdrop = LocalGlassBackdrop.current
    Column(modifier.fillMaxHeight().padding(horizontal = 6.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.width(72.dp).liquidGlass(GlassRole.Navigation, backdrop, CircleShape).padding(4.dp).selectableGroup()) {
            val offset by animateDpAsState(60.dp * selectedIndex.coerceAtLeast(0).toFloat(),
                spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "railLens")
            if (selectedIndex >= 0) Box(Modifier.offset(y = offset).fillMaxWidth().height(60.dp)
                .liquidGlass(GlassRole.ActiveControl, backdrop, CircleShape))
            Column {
                navigationItems.forEachIndexed { index, screen ->
                    val selected = index == selectedIndex
                    val source = remember { MutableInteractionSource() }
                    Column(Modifier.fillMaxWidth().height(60.dp).applePress(source).clip(CircleShape)
                        .semantics { this.selected = selected }
                        .combinedClickable(interactionSource = source, indication = null,
                            onClick = { onItemClick(screen, selected) },
                            onLongClick = when (screen) { Screens.Search -> onSearchLongClick; Screens.Home -> onHomeLongHold; else -> null }),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        val tint = if (selected) AppleRed else MaterialTheme.colorScheme.onSurface
                        Icon(painterResource(if (selected) screen.iconIdActive else screen.iconIdInactive), stringResource(screen.titleId), Modifier.size(24.dp), tint = tint)
                        Text(stringResource(screen.titleId), fontSize = 10.sp, color = tint, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppNavigationBar(
    navigationItems: List<Screens>,
    currentRoute: String?,
    onItemClick: (Screens, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
    slimNav: Boolean = false,
    backdropEnabled: Boolean = true,
    onSearchLongClick: (() -> Unit)? = null,
    onHomeLongHold: (() -> Unit)? = null,
) {
    if (navigationItems.isEmpty()) return
    val backdrop = if (backdropEnabled) LocalGlassBackdrop.current else null
    val selectedIndex = navigationItems.indexOfFirst { isRouteSelected(currentRoute, it.route, navigationItems) }
    BoxWithConstraints(modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
        .padding(horizontal = 12.dp, vertical = 4.dp).fillMaxWidth().height(64.dp)
        .liquidGlass(GlassRole.Navigation, backdrop, surfaceColor = MaterialTheme.colorScheme.surface)
        .padding(horizontal = 5.dp, vertical = 4.dp).selectableGroup()) {
        val tabWidth = maxWidth / navigationItems.size.toFloat()
        val offset by animateDpAsState(tabWidth * selectedIndex.coerceAtLeast(0).toFloat(), spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "slidingGlassLens")
        val lensAlpha by animateFloatAsState(if (selectedIndex < 0) 0f else 1f, spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "lensVisibility")
        if (lensAlpha > 0f) {
            Box(Modifier.offset(x = offset).width(tabWidth).fillMaxHeight().graphicsLayer { alpha = lensAlpha }
                .liquidGlass(GlassRole.ActiveControl, backdrop, CircleShape, surfaceColor = MaterialTheme.colorScheme.surface)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .065f), CircleShape))
        }
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            navigationItems.forEachIndexed { index, screen ->
                val selected = index == selectedIndex
                val tint = if (selected) AppleRed else MaterialTheme.colorScheme.onSurface.copy(alpha = .78f)
                val scale by animateFloatAsState(if (selected) 1.10f else 1f, spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "tabMagnification")
                val source = remember { MutableInteractionSource() }
                Column(Modifier.weight(1f).fillMaxHeight().applePress(source).clip(CircleShape).semantics { this.selected = selected }
                    .combinedClickable(interactionSource = source, indication = null, onClick = { onItemClick(screen, selected) }, onLongClick = when (screen) { Screens.Search -> onSearchLongClick; Screens.Home -> onHomeLongHold; else -> null }),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(painterResource(if (selected) screen.iconIdActive else screen.iconIdInactive), stringResource(screen.titleId), Modifier.size(24.dp).graphicsLayer { scaleX = scale; scaleY = scale }, tint = tint)
                    Text(stringResource(screen.titleId), fontSize = 11.sp, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
