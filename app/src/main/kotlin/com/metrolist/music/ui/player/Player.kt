/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.player
import com.metrolist.music.ui.components.glass.AppleMotion
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import com.metrolist.music.ui.theme.LocalGlassAppearance
import com.metrolist.music.ui.theme.MetrolistTheme
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.window.Dialog
import com.metrolist.music.ui.components.glass.liquidGlass
import com.metrolist.music.ui.components.glass.GlassRole
import androidx.compose.runtime.snapshotFlow
import com.metrolist.music.ui.components.glass.AppleIcon
import com.metrolist.music.ui.components.glass.liquidGlassSource
import com.metrolist.music.ui.theme.rememberArtworkPalette
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer

import com.metrolist.music.ui.theme.ArtworkMesh
import androidx.activity.compose.BackHandler
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import com.metrolist.music.ui.components.glass.AppleDialog as AlertDialog
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import com.metrolist.music.ui.components.glass.AppleTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Player.STATE_ENDED
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import com.metrolist.music.LocalNavController
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalDownloadUtil
import com.metrolist.music.LocalListenTogetherManager
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.CropAlbumArtKey
import com.metrolist.music.constants.DarkModeKey
import com.metrolist.music.constants.HidePlayerThumbnailKey
import com.metrolist.music.constants.HideStatusBarOnFullscreenKey
import com.metrolist.music.constants.KeepScreenOn
import com.metrolist.music.constants.PlayerBackgroundStyle
import com.metrolist.music.constants.PlayerBackgroundStyleKey
import com.metrolist.music.constants.PlayerButtonsStyle
import com.metrolist.music.constants.PlayerButtonsStyleKey
import com.metrolist.music.constants.PlayerHorizontalPadding
import com.metrolist.music.constants.QueuePeekHeight
import com.metrolist.music.constants.SimilarContent
import com.metrolist.music.constants.SleepTimerDefaultKey
import com.metrolist.music.constants.SleepTimerFadeOutKey
import com.metrolist.music.constants.SleepTimerStopAfterCurrentSongKey
import com.metrolist.music.constants.SliderStyle
import com.metrolist.music.constants.SliderStyleKey
import com.metrolist.music.constants.SquigglySliderKey
import com.metrolist.music.constants.ThumbnailCornerRadius
import com.metrolist.music.constants.UseNewPlayerDesignKey
import com.metrolist.music.db.entities.LyricsEntity
import com.metrolist.music.extensions.metadata
import com.metrolist.music.extensions.togglePlayPause
import com.metrolist.music.extensions.toggleRepeatMode
import com.metrolist.music.listentogether.RoomRole
import com.metrolist.music.models.MediaMetadata
import com.metrolist.music.ui.component.BottomSheet
import com.metrolist.music.ui.component.BottomSheetState
import com.metrolist.music.ui.component.LocalBottomSheetPageState
import com.metrolist.music.ui.component.LocalMenuState
import com.metrolist.music.ui.component.Lyrics
import com.metrolist.music.ui.component.PlayerSliderTrack
import com.metrolist.music.ui.component.ResizableIconButton
import com.metrolist.music.ui.component.SquigglySlider
import com.metrolist.music.ui.component.WavySlider
import com.metrolist.music.ui.component.rememberBottomSheetState
import com.metrolist.music.ui.menu.PlayerMenu
import com.metrolist.music.ui.screens.settings.DarkMode
import com.metrolist.music.ui.theme.PlayerColorExtractor
import com.metrolist.music.ui.theme.PlayerSliderColors
import com.metrolist.music.ui.utils.ShowMediaInfo
import com.metrolist.music.ui.utils.ShowOffsetDialog
import com.metrolist.music.utils.dataStore
import com.metrolist.music.utils.makeTimeString
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import com.metrolist.music.utils.safeDataStoreEdit
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt
import com.metrolist.music.ui.component.Icon as MIcon
import androidx.compose.ui.focus.focusRequester


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetPlayer(
    state: BottomSheetState,
    navController: NavController,
    modifier: Modifier = Modifier,
    pureBlack: Boolean,
) {
    val context = LocalContext.current
    val connection = LocalPlayerConnection.current ?: return
    val metadata by connection.mediaMetadata.collectAsStateWithLifecycle()
    val playing by connection.isEffectivelyPlaying.collectAsStateWithLifecycle()
    val currentSong by connection.currentSong.collectAsStateWithLifecycle(initialValue = null)
    val canPrev by connection.canSkipPrevious.collectAsStateWithLifecycle()
    val canNext by connection.canSkipNext.collectAsStateWithLifecycle()
    val room = LocalListenTogetherManager.current
    val role = room?.role?.collectAsStateWithLifecycle(initialValue = RoomRole.NONE)
    val guest = role?.value == RoomRole.GUEST
    val castHandler = remember(connection) { runCatching { connection.service.castConnectionHandler }.getOrNull() }
    val casting by castHandler?.isCasting?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val castPosition by castHandler?.castPosition?.collectAsStateWithLifecycle() ?: remember { mutableLongStateOf(0L) }
    val castDuration by castHandler?.castDuration?.collectAsStateWithLifecycle() ?: remember { mutableLongStateOf(0L) }
    val castPlaying by castHandler?.castIsPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val effectivePlaying = if (casting) castPlaying else playing
    val castVolume by castHandler?.castVolume?.collectAsStateWithLifecycle() ?: remember { mutableFloatStateOf(1f) }
    val muted by connection.isMuted.collectAsStateWithLifecycle()
    val playbackState by connection.playbackState.collectAsStateWithLifecycle()
    val repeatMode by connection.repeatMode.collectAsStateWithLifecycle()
    var previousMediaId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(metadata?.id, playbackState) {
        val id = metadata?.id
        if (id != null && previousMediaId != null && id != previousMediaId && playbackState == Player.STATE_ENDED && repeatMode == Player.REPEAT_MODE_ONE && !guest) connection.player.setRepeatMode(Player.REPEAT_MODE_ALL)
        previousMediaId = id
    }
    val positionState = remember { mutableLongStateOf(0L) }
    val durationState = remember { mutableLongStateOf(0L) }
    var position by positionState
    var duration by durationState
    var seek by remember(metadata?.id) { mutableStateOf<Long?>(null) }
    var lyrics by rememberSaveable { mutableStateOf(false) }
    var queueVisible by rememberSaveable { mutableStateOf(false) }
    var outputVisible by rememberSaveable { mutableStateOf(false) }
    val volume by connection.service.playerVolume.collectAsStateWithLifecycle()
    val automix by connection.service.automixItems.collectAsStateWithLifecycle()
    val similarContentEnabled by rememberPreference(SimilarContent, true)
    LaunchedEffect(similarContentEnabled, canNext, automix) {
        if (similarContentEnabled && !canNext && automix.isNotEmpty()) connection.service.addToQueueAutomix(automix[0], 0)
        else if (!similarContentEnabled && automix.isNotEmpty()) connection.service.clearAutomix()
    }
    LaunchedEffect(metadata?.id, casting, castPosition, castDuration) {
        if (casting) { position = castPosition; duration = castDuration.coerceAtLeast(0) }
        else {
            while (isActive) {
                position = connection.player.currentPosition.coerceAtLeast(0)
                duration = connection.player.duration.takeIf { it > 0 } ?: (metadata?.duration?.takeIf { it > 0 }?.toLong()?.times(1000L) ?: 0L)
                delay(if (effectivePlaying) 120L else 350L)
            }
        }
    }
    val queueState = rememberBottomSheetState(dismissedBound = 0.dp, expandedBound = state.expandedBound, collapsedBound = 1.dp, initialAnchor = 1)
    LaunchedEffect(queueVisible) {
        if (queueVisible) {
            queueState.expandSoft()
            snapshotFlow { queueState.isExpanded }.first { it }
            snapshotFlow { queueState.isCollapsed || queueState.isDismissed }.first { it }
            queueVisible = false
        }
    }
    BackHandler(state.isExpanded) { if (queueVisible) { queueVisible = false; queueState.collapseSoft() } else if (lyrics) lyrics = false else state.collapseSoft() }
    val keepScreenOn by rememberPreference(KeepScreenOn, false)
    val darkTheme = LocalGlassAppearance.current.darkTheme
    DisposableEffect(state.isExpanded, effectivePlaying, keepScreenOn, darkTheme) {
        val window = (context as? android.app.Activity)?.window
        val wasExpanded = state.isExpanded
        if (wasExpanded && window != null) {
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
            if (effectivePlaying && keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { if (window != null && wasExpanded) { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !darkTheme } }
    }
    val backdrop = remember { dev.chrisbanes.haze.HazeState() }
    val colors = rememberArtworkPalette(metadata?.thumbnailUrl)
    val trackGlass = lerp(colors.first(), Color.Black, .32f)
    val artworkScale by animateFloatAsState(if (effectivePlaying) 1f else .88f, spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "artworkScale")
    BottomSheet(state = state, modifier = modifier, background = {
        Box(Modifier.fillMaxSize().liquidGlassSource(backdrop)) {
            ArtworkMesh(colors, Modifier.fillMaxSize(), animated = state.isExpanded, scrim = Color.Black.copy(alpha = .32f))
        }
    }, onDismiss = if (guest) null else ({ connection.service.clearAutomix(); connection.player.stop(); connection.player.clearMediaItems() }), collapsedContent = {
        MiniPlayer(positionState, durationState, onClick = { state.expandSoft() })
    }) {
        val song = metadata
        if (song != null) {
            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
                val landscape = maxWidth > maxHeight
                val controls: @Composable () -> Unit = {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(song.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee().clickable { song.album?.let { state.collapseSoft(); navController.navigate("album/${it.id}") } })
                                Text(song.artists.joinToString(", ") { it.name }, color = Color.White.copy(alpha = .72f), fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { song.artists.firstOrNull()?.id?.let { state.collapseSoft(); navController.navigate("artist/$it") } })
                            }
                            AppleIcon(if (currentSong?.song?.liked == true) R.drawable.favorite else R.drawable.favorite_border, "Favorite", connection::toggleLike, tint = Color.White, glass = true, backdrop = backdrop, glassTint = trackGlass)
                            Spacer(Modifier.width(7.dp))
                            PlayerMoreMenuButton(song, state, trackGlass, Color.White, backdrop)
                        }
                        Spacer(Modifier.height(12.dp))
                        val displayed = seek ?: position
                        AppleSlider(value = if (duration > 0) displayed.toFloat() / duration else 0f, enabled = !guest && duration > 0, onChange = { seek = (it * duration).toLong() }, onFinish = { seek?.let { connection.seekTo(it); position = it }; seek = null }, modifier = Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(makeTimeString(displayed), color = Color.White.copy(alpha = .65f), fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                            Text("-" + makeTimeString((duration - displayed).coerceAtLeast(0)), color = Color.White.copy(alpha = .65f), fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        }
                        Row(Modifier.fillMaxWidth().height(80.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            AppleIcon(R.drawable.skip_previous, "Previous", connection::seekToPrevious, modifier = Modifier.size(62.dp), tint = Color.White, iconSize = 42.dp, enabled = canPrev && !guest)
                            val transportInteraction = remember { MutableInteractionSource() }
                            val transportPressed by transportInteraction.collectIsPressedAsState()
                            val transportScale by animateFloatAsState(if (transportPressed) .86f else 1f, spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "transportPress")
                            val transportIcon = if (guest) { if (muted) R.drawable.volume_off else R.drawable.volume_up } else if (effectivePlaying) R.drawable.pause else R.drawable.play
                            Box(Modifier.size(80.dp).graphicsLayer { scaleX = transportScale; scaleY = transportScale }
                                .clip(CircleShape).clickable(interactionSource = transportInteraction, indication = null, role = androidx.compose.ui.semantics.Role.Button) { if (guest) connection.toggleMute() else connection.togglePlayPause() }, contentAlignment = Alignment.Center) {
                                AnimatedContent(targetState = transportIcon, transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(initialScale = .76f, animationSpec = spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness))) togetherWith (fadeOut(tween(100)) + scaleOut(targetScale = .82f, animationSpec = tween(100)))
                                }, label = "playPauseMorph") { icon ->
                                    Icon(painterResource(icon), if (guest) "Mute or unmute" else if (icon == R.drawable.pause) "Pause" else "Play", Modifier.size(64.dp), tint = Color.White)
                                }
                            }
                            AppleIcon(R.drawable.skip_next, "Next", connection::seekToNext, modifier = Modifier.size(62.dp), tint = Color.White, iconSize = 42.dp, enabled = canNext && !guest)
                        }
                        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.volume_down), "Volume", Modifier.size(18.dp), tint = Color.White.copy(alpha = .65f))
                            AppleSlider(if (casting) castVolume else volume, true, { if (casting) castHandler?.setVolume(it) else connection.service.playerVolume.value = it }, {}, Modifier.weight(1f).padding(horizontal = 12.dp))
                            Icon(painterResource(R.drawable.volume_up), null, Modifier.size(20.dp), tint = Color.White.copy(alpha = .65f))
                        }
                        Row(Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            AppleIcon(R.drawable.lyrics, "Lyrics", { lyrics = !lyrics }, tint = Color.White, glass = lyrics, backdrop = backdrop, glassTint = trackGlass)
                            AppleIcon(R.drawable.cast, "Audio output", { outputVisible = true }, tint = Color.White, glass = outputVisible, backdrop = backdrop, glassTint = trackGlass)
                            AppleIcon(R.drawable.queue_music, "Queue", { queueVisible = !queueVisible; if (!queueVisible) queueState.collapseSoft() }, tint = Color.White, glass = queueVisible, backdrop = backdrop, glassTint = trackGlass)
                        }
                    }
                }
                val artwork: @Composable () -> Unit = {
                    if (lyrics) MetrolistTheme(darkTheme = true) { CompositionLocalProvider(LocalContentColor provides Color.White) { InlineLyricsView(song, true, { seek ?: position }) } }
                    else BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val artworkSize = minOf(maxWidth, maxHeight)
                        AsyncImage(model = song.thumbnailUrl, contentDescription = song.title, contentScale = ContentScale.Crop,
                            modifier = Modifier.size(artworkSize).graphicsLayer { scaleX = artworkScale; scaleY = artworkScale }.shadow(26.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)))
                    }
                }
                Column(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.width(36.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = .45f)).clickable { state.collapseSoft() })
                    Spacer(Modifier.height(8.dp))
                    if (landscape) Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight()) { artwork() }
                        Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { controls() }
                    } else {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { artwork() }
                        Spacer(Modifier.height(14.dp))
                        controls()
                    }
                }
            }
        }
        if (queueVisible) MetrolistTheme(darkTheme = true, pureBlack = pureBlack) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                Queue(state = queueState, playerBottomSheetState = state, background = lerp(trackGlass, Color.Black, .45f), onBackgroundColor = Color.White, TextBackgroundColor = Color.White, textButtonColor = Color.White, iconButtonColor = Color.Black, pureBlack = pureBlack, showInlineLyrics = lyrics, playerBackground = PlayerBackgroundStyle.GRADIENT, onToggleLyrics = { lyrics = !lyrics; queueVisible = false })
            }
        }
        if (outputVisible) {
            MetrolistTheme(darkTheme = true) {
                Dialog(onDismissRequest = { outputVisible = false }) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(lerp(trackGlass, Color.Black, .35f)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Audio output", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(14.dp))
                        Text(if (casting) "Cast session" else "Playback device", color = Color.White.copy(alpha = .76f))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.volume_down), null, tint = Color.White)
                            AppleSlider(if (casting) castVolume else volume, true, { if (casting) castHandler?.setVolume(it) else connection.service.playerVolume.value = it }, {}, Modifier.weight(1f).padding(horizontal = 10.dp))
                            Icon(painterResource(R.drawable.volume_up), null, tint = Color.White)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth().liquidGlass(GlassRole.ActiveControl, shape = CircleShape, surfaceColor = trackGlass).clickable {
                            outputVisible = false
                            val opened = if (android.os.Build.VERSION.SDK_INT >= 34) runCatching { android.media.MediaRouter2.getInstance(context).showSystemOutputSwitcher() }.getOrDefault(false) else false
                            if (!opened) runCatching { context.startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)) }
                        }.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(painterResource(R.drawable.cast), null, tint = Color.White)
                            Text("Choose playback device", color = Color.White, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { outputVisible = false }) { Text("Done", color = Color.White) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppleSlider(value: Float, enabled: Boolean, onChange: (Float) -> Unit, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val dragging by interaction.collectIsDraggedAsState()
    val pressed by interaction.collectIsPressedAsState()
    val height by animateDpAsState(if (dragging || pressed) 10.dp else 6.dp, spring(dampingRatio = AppleMotion.Damping, stiffness = AppleMotion.Stiffness), label = "scrubberHeight")
    Slider(value = value.coerceIn(0f, 1f), onValueChange = onChange, onValueChangeFinished = onFinish, enabled = enabled,
        interactionSource = interaction, modifier = modifier.height(32.dp), thumb = {}, track = { slider ->
            Box(Modifier.fillMaxWidth().height(height).clip(CircleShape).background(Color.White.copy(alpha = .24f))) {
                Box(Modifier.fillMaxWidth(slider.value.coerceIn(0f, 1f)).fillMaxHeight().background(Color.White, CircleShape))
            }
        })
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InlineLyricsView(
    mediaMetadata: MediaMetadata?,
    showLyrics: Boolean,
    positionProvider: () -> Long,
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val currentLyrics by playerConnection.currentLyrics.collectAsStateWithLifecycle(initialValue = null)
    val queueWindows by playerConnection.queueWindows.collectAsStateWithLifecycle(initialValue = emptyList())
    val currentWindowIndex by playerConnection.currentWindowIndex.collectAsStateWithLifecycle(initialValue = -1)
    val lyrics = remember(currentLyrics) { currentLyrics?.lyrics?.trim() }
    val context = LocalContext.current
    val database = LocalDatabase.current
    val coroutineScope = rememberCoroutineScope()

    var appInForeground by remember {
        mutableStateOf(
            ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED),
        )
    }
    DisposableEffect(Unit) {
        val lifecycle = ProcessLifecycleOwner.get().lifecycle
        val observer =
            LifecycleEventObserver { _, _ ->
                appInForeground = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val nextMetadata =
        remember(queueWindows, currentWindowIndex) {
            if (currentWindowIndex >= 0 && currentWindowIndex + 1 < queueWindows.size) {
                queueWindows[currentWindowIndex + 1].mediaItem.metadata
            } else {
                null
            }
        }

    LaunchedEffect(mediaMetadata?.id, currentLyrics) {
        if (mediaMetadata != null && currentLyrics == null) {
            delay(500)
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val entryPoint =
                        EntryPointAccessors.fromApplication(
                            context.applicationContext,
                            com.metrolist.music.di.LyricsHelperEntryPoint::class.java,
                        )
                    val lyricsHelper = entryPoint.lyricsHelper()
                    val fetchedLyricsWithProvider = lyricsHelper.getLyrics(mediaMetadata)
                    database.query {
                        upsert(LyricsEntity(mediaMetadata.id, fetchedLyricsWithProvider.lyrics, fetchedLyricsWithProvider.provider))
                    }
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }

    // Prefetch lyrics for the next queue item only while the lyrics pane is visible, the app is in the
    // foreground, and the current track's lyrics row has finished loading (avoids competing with the
    // active fetch).
    LaunchedEffect(
        nextMetadata?.id,
        showLyrics,
        appInForeground,
        mediaMetadata?.id,
        currentLyrics,
    ) {
        if (!showLyrics || !appInForeground || nextMetadata == null) return@LaunchedEffect
        val loadedForCurrent =
            currentLyrics?.let { lyrics ->
                mediaMetadata == null || lyrics.id == mediaMetadata.id
            } == true
        if (mediaMetadata != null && !loadedForCurrent) return@LaunchedEffect
        val nextId = nextMetadata.id
        delay(400)
        if (!showLyrics || !appInForeground || !isActive) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            try {
                val existing = database.lyrics(nextId).first()
                if (existing != null) return@withContext
                val entryPoint =
                    EntryPointAccessors.fromApplication(
                        context.applicationContext,
                        com.metrolist.music.di.LyricsHelperEntryPoint::class.java,
                    )
                val lyricsHelper = entryPoint.lyricsHelper()
                val fetched = lyricsHelper.getLyrics(nextMetadata)
                database.query {
                    upsert(LyricsEntity(nextId, fetched.lyrics, fetched.provider))
                }
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            lyrics == null -> {
                ContainedLoadingIndicator()
            }

            lyrics == LyricsEntity.LYRICS_NOT_FOUND -> {
                Text(
                    text = stringResource(R.string.lyrics_not_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            }

            else -> {
                val lyricsContent: @Composable () -> Unit = {
                    Lyrics(
                        sliderPositionProvider = positionProvider,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        showLyrics = showLyrics,
                    )
                }
                ProvideTextStyle(
                    value =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        ),
                ) {
                    lyricsContent()
                }
            }
        }
    }
}

@Composable
private fun PlayerMoreMenuButton(
    mediaMetadata: MediaMetadata,
    state: BottomSheetState,
    textButtonColor: Color,
    iconButtonColor: Color,
    backdrop: dev.chrisbanes.haze.HazeState,
) {
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    AppleIcon(R.drawable.more_horiz, "More", {
        menuState.show {
            PlayerMenu(mediaMetadata = mediaMetadata, playerBottomSheetState = state,
                onShowDetailsDialog = { bottomSheetPageState.show { ShowMediaInfo(mediaMetadata.id) } },
                onDismiss = menuState::dismiss)
        }
    }, tint = iconButtonColor, glass = true, backdrop = backdrop, glassTint = textButtonColor)
}
