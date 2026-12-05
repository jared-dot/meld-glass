@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.metrolist.music.ui.components.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import com.metrolist.music.ui.theme.LocalGlassAppearance

/** A single motion vocabulary for chrome and controls. */
object AppleMotion {
    const val Damping = .72f
    const val Stiffness = 380f
    const val PressScale = .94f
}

@Composable
fun Modifier.applePress(source: MutableInteractionSource, enabled: Boolean = true): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed && enabled) AppleMotion.PressScale else 1f,
        spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness),
        label = "applePress",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

@Composable
private fun CapsuleAction(
    onClick: () -> Unit, modifier: Modifier, enabled: Boolean, colors: ButtonColors,
    contentPadding: PaddingValues, interactionSource: MutableInteractionSource?,
    glass: Boolean, content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val fg = if (enabled) colors.contentColor else colors.disabledContentColor
    val bg = if (enabled) colors.containerColor else colors.disabledContainerColor
    val backdrop = LocalCollectionBackdrop.current
    Row(
        modifier.applePress(source, enabled).defaultMinSize(minHeight = 44.dp)
            .then(if (glass && enabled) Modifier.liquidGlass(GlassRole.FrostedPanel, backdrop, CircleShape, surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                  else Modifier.clip(CircleShape).background(bg))
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
        }
    }
}

@Composable
fun AppleButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                shape: Shape = CircleShape, colors: ButtonColors = ButtonDefaults.buttonColors(),
                contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                interactionSource: MutableInteractionSource? = null,
                content: @Composable RowScope.() -> Unit) =
    CapsuleAction(onClick, modifier, enabled, colors, contentPadding, interactionSource, false, content)

@Composable
fun AppleTextButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                    colors: ButtonColors = ButtonDefaults.textButtonColors(),
                    content: @Composable RowScope.() -> Unit) =
    CapsuleAction(onClick, modifier, enabled, colors, PaddingValues(horizontal = 14.dp, vertical = 8.dp), null, false, content)

@Composable
fun AppleGlassButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                     shape: Shape = CircleShape, colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
                     border: BorderStroke? = null,
                     contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                     interactionSource: MutableInteractionSource? = null,
                     content: @Composable RowScope.() -> Unit) =
    CapsuleAction(onClick, modifier, enabled, colors, contentPadding, interactionSource, true, content)

@Composable
fun AppleIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                    content: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val color = LocalContentColor.current
    Box(modifier.applePress(source, enabled).sizeIn(minWidth = 44.dp, minHeight = 44.dp).clip(CircleShape)
        .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides color.copy(alpha = if (enabled) color.alpha else .38f), content = content)
    }
}

@Composable
fun AppleToggleIcon(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier,
                    content: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(modifier.applePress(source).sizeIn(minWidth = 44.dp, minHeight = 44.dp).clip(CircleShape)
        .background(if (checked) AppleRed.copy(alpha = .12f) else Color.Transparent)
        .toggleable(checked, interactionSource = source, indication = null, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides if (checked) AppleRed else MaterialTheme.colorScheme.onSurface, content = content)
    }
}

@Composable
fun AppleFloatingAction(onClick: () -> Unit, modifier: Modifier = Modifier,
                        containerColor: Color = AppleRed, contentColor: Color = Color.White,
                        content: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(modifier.applePress(source).sizeIn(minWidth = 48.dp, minHeight = 48.dp)
        .clip(CircleShape).background(containerColor)
        .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides contentColor, content = content)
    }
}

@Composable
fun AppleExtendedAction(onClick: () -> Unit, icon: @Composable () -> Unit, text: @Composable () -> Unit,
                        containerColor: Color = AppleRed, contentColor: Color = Color.White) {
    AppleButton(onClick, colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor)) {
        icon(); Spacer(Modifier.width(8.dp)); text()
    }
}

@Composable
fun AppleFilter(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit,
                modifier: Modifier = Modifier, enabled: Boolean = true, leadingIcon: (@Composable () -> Unit)? = null,
                trailingIcon: (@Composable () -> Unit)? = null, shape: Shape = CircleShape,
                colors: SelectableChipColors = FilterChipDefaults.filterChipColors(), border: BorderStroke? = null) {
    val source = remember { MutableInteractionSource() }
    val foreground = if (selected) AppleRed else MaterialTheme.colorScheme.onSurface
    Row(modifier.applePress(source, enabled).heightIn(min = 36.dp).clip(CircleShape)
        .background(if (selected) AppleRed.copy(alpha = .12f) else MaterialTheme.colorScheme.surfaceVariant)
        .toggleable(selected, interactionSource = source, indication = null, enabled = enabled, role = Role.Checkbox, onValueChange = { onClick() })
        .padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        CompositionLocalProvider(LocalContentColor provides foreground.copy(alpha = if (enabled) 1f else .38f)) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                leadingIcon?.let { it(); Spacer(Modifier.width(6.dp)) }; label(); trailingIcon?.let { Spacer(Modifier.width(6.dp)); it() }
            }
        }
    }
}

@Composable
fun AppleAssist(onClick: () -> Unit, label: @Composable () -> Unit, modifier: Modifier = Modifier,
                leadingIcon: (@Composable () -> Unit)? = null, trailingIcon: (@Composable () -> Unit)? = null,
                shape: Shape = CircleShape, border: BorderStroke? = null, colors: ChipColors = AssistChipDefaults.assistChipColors()) {
    val source = remember { MutableInteractionSource() }
    Row(modifier.applePress(source).heightIn(min = 36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
        .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                leadingIcon?.let { it(); Spacer(Modifier.width(6.dp)) }; label(); trailingIcon?.let { Spacer(Modifier.width(6.dp)); it() }
            }
        }
    }
}

@Composable
fun AppleCard(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(20.dp),
              colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              elevation: CardElevation = CardDefaults.cardElevation(), border: BorderStroke? = null,
              content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(shape).background(colors.containerColor).then(if (border != null) Modifier.border(border, shape) else Modifier)) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor) { content() }
    }
}

@Composable
fun AppleCard(onClick: () -> Unit, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(20.dp),
              colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              content: @Composable ColumnScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    AppleCard(modifier.applePress(source).clip(shape).clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick), shape, colors, content = content)
}

@Composable
fun AppleMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
              properties: PopupProperties = PopupProperties(focusable = true), content: @Composable ColumnScope.() -> Unit) {
    // Native popup placement keeps menus inside the window and accessible to keyboard users.
    androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest, modifier = modifier,
        properties = properties, shape = RoundedCornerShape(22.dp), containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp, shadowElevation = 4.dp, content = content)
}

@Composable
fun AppleMenuItem(text: @Composable () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier,
                  leadingIcon: (@Composable () -> Unit)? = null, trailingIcon: (@Composable () -> Unit)? = null, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    Row(modifier.applePress(source, enabled).fillMaxWidth().heightIn(min = 44.dp)
        .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .38f)) {
            leadingIcon?.let { it(); Spacer(Modifier.width(12.dp)) }
            Box(Modifier.weight(1f)) { ProvideTextStyle(MaterialTheme.typography.bodyLarge, text) }
            trailingIcon?.let { Spacer(Modifier.width(12.dp)); it() }
        }
    }
}

@Composable
fun AppleDialog(onDismissRequest: () -> Unit, confirmButton: @Composable () -> Unit,
                title: (@Composable () -> Unit)? = null, text: (@Composable () -> Unit)? = null,
                dismissButton: (@Composable () -> Unit)? = null, icon: (@Composable () -> Unit)? = null,
                properties: DialogProperties = DialogProperties()) {
    // Platform dialogs are separate windows; use a contrast-safe solid surface, not cross-window Haze.
    Dialog(onDismissRequest, properties = properties) {
        val surface = MaterialTheme.colorScheme.surfaceContainerHigh
        val fg = MaterialTheme.colorScheme.onSurface
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(surface).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            CompositionLocalProvider(LocalContentColor provides fg) {
                icon?.invoke()
                title?.let { ProvideTextStyle(MaterialTheme.typography.titleLarge, it); Spacer(Modifier.height(12.dp)) }
                text?.let { Box(Modifier.weight(1f, fill = false).fillMaxWidth()) { ProvideTextStyle(MaterialTheme.typography.bodyMedium, it) }; Spacer(Modifier.height(12.dp)) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    dismissButton?.invoke(); confirmButton()
                }
            }
        }
    }
}
