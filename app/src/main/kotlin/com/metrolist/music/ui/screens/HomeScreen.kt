/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.screens
import com.metrolist.music.ui.components.glass.AppleEditorialCard
import androidx.compose.ui.unit.sp

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.metrolist.music.ui.components.glass.AppleButton as Button
import com.metrolist.music.ui.components.glass.AppleCard as Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import com.metrolist.music.ui.components.glass.AppleIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.music.LocalNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.metrolist.innertube.YouTube
import com.metrolist.innertube.models.AlbumItem
import com.metrolist.innertube.models.ArtistItem
import com.metrolist.innertube.models.EpisodeItem
import com.metrolist.innertube.models.PlaylistItem
import com.metrolist.innertube.models.PodcastItem
import com.metrolist.innertube.models.SongItem
import com.metrolist.innertube.models.WatchEndpoint
import com.metrolist.innertube.models.YTItem
import com.metrolist.innertube.utils.completed
import com.metrolist.innertube.utils.parseCookieString
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalArtistNameAliases
import com.metrolist.music.LocalListenTogetherManager
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.AutoRadioQueueKey
import com.metrolist.music.constants.GridItemSize
import com.metrolist.music.constants.GridItemsSizeKey
import com.metrolist.music.constants.GridThumbnailHeight
import com.metrolist.music.constants.InnerTubeCookieKey
import com.metrolist.music.constants.ListItemHeight
import com.metrolist.music.constants.ListThumbnailSize
import com.metrolist.music.constants.RandomizeHomeOrderKey
import com.metrolist.music.constants.ShowPlayRandomButtonKey
import com.metrolist.music.constants.ShowRecognizeButtonKey
import com.metrolist.music.constants.SmallGridThumbnailHeight
import com.metrolist.music.constants.ThumbnailCornerRadius
import com.metrolist.music.db.entities.Album
import com.metrolist.music.db.entities.Artist
import com.metrolist.music.db.entities.LocalItem
import com.metrolist.music.db.entities.Playlist
import com.metrolist.music.db.entities.PlaylistEntity
import com.metrolist.music.db.entities.PlaylistSongMap
import com.metrolist.music.db.entities.Song
import com.metrolist.music.extensions.toMediaItem
import com.metrolist.music.models.toMediaMetadata
import com.metrolist.music.playback.queues.ListQueue
import com.metrolist.music.playback.queues.LocalAlbumRadio
import com.metrolist.music.playback.queues.YouTubeAlbumRadio
import com.metrolist.music.playback.queues.YouTubeQueue
import com.metrolist.music.models.SectionType
import com.metrolist.music.playback.SpotifyYouTubeMapper
import com.metrolist.music.playback.queues.SpotifyPlaylistQueue
import com.metrolist.music.playback.queues.SpotifyQueue
import com.metrolist.spotify.Spotify
import timber.log.Timber
import com.metrolist.music.ui.component.YouTubeListItem
import com.metrolist.music.ui.component.AlbumGridItem
import com.metrolist.music.ui.component.ArtistGridItem
import com.metrolist.music.ui.component.LocalBottomSheetPageState
import com.metrolist.music.ui.component.LocalMenuState
import com.metrolist.music.ui.menu.SpotifyPlaylistMenu
import com.metrolist.music.ui.component.NavigationTitle
import com.metrolist.music.ui.component.SpotifyAlbumSectionRow
import com.metrolist.music.ui.component.SpotifyArtistSectionRow
import com.metrolist.music.ui.component.SpotifyPlaylistSectionRow
import com.metrolist.music.ui.component.SpotifyTrackSectionRow
import com.metrolist.music.ui.component.resolveSpotifySectionTitle
import com.metrolist.music.ui.component.shimmer.GridItemPlaceHolder
import com.metrolist.music.ui.component.shimmer.ShimmerHost
import com.metrolist.music.ui.component.shimmer.TextPlaceholder
import com.metrolist.music.ui.component.SongGridItem
import com.metrolist.music.ui.component.SongListItem
import com.metrolist.music.ui.component.YouTubeGridItem
import com.metrolist.music.ui.menu.AlbumMenu
import com.metrolist.music.ui.menu.ArtistMenu
import com.metrolist.music.ui.menu.SongMenu
import com.metrolist.music.ui.menu.YouTubeAlbumMenu
import com.metrolist.music.ui.menu.YouTubeArtistMenu
import com.metrolist.music.ui.menu.YouTubePlaylistMenu
import com.metrolist.music.ui.menu.YouTubeSongMenu
import com.metrolist.music.ui.utils.SnapLayoutInfoProvider
import com.metrolist.music.utils.isSpotifyId
import com.metrolist.music.ui.utils.resize
import com.metrolist.music.utils.joinByBullet
import com.metrolist.music.utils.joinToArtistString
import com.metrolist.music.utils.ArtistNameAliases
import com.metrolist.music.utils.makeTimeString
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import com.metrolist.music.utils.stripSpotifyPrefix
import com.metrolist.music.viewmodels.CommunityPlaylistItem
import com.metrolist.music.viewmodels.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.random.Random
import androidx.navigation.NavController

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    snackbarHostState: SnackbarHostState,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val navController = LocalNavController.current
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val haptic = LocalHapticFeedback.current
    val listenTogetherManager = LocalListenTogetherManager.current
    val isListenTogetherGuest = listenTogetherManager?.let { it.isInRoom && !it.isHost } ?: false

    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val forgottenFavorites by viewModel.forgottenFavorites.collectAsStateWithLifecycle()
    val keepListening by viewModel.keepListening.collectAsStateWithLifecycle()
    val similarRecommendations by viewModel.similarRecommendations.collectAsStateWithLifecycle()
    val accountPlaylists by viewModel.accountPlaylists.collectAsStateWithLifecycle()
    val homePage by viewModel.homePage.collectAsStateWithLifecycle()
    val explorePage by viewModel.explorePage.collectAsStateWithLifecycle()
    val dailyDiscover by viewModel.dailyDiscover.collectAsStateWithLifecycle()
    val communityPlaylists by viewModel.communityPlaylists.collectAsStateWithLifecycle()


    // Official podcast API data
    val savedPodcastShows by viewModel.savedPodcastShows.collectAsStateWithLifecycle()
    val episodesForLater by viewModel.episodesForLater.collectAsStateWithLifecycle()

    val spotifyHomeSections by viewModel.spotifyHomeSections.collectAsStateWithLifecycle()
    val isSpotifyHome by viewModel.useSpotifyHome.collectAsStateWithLifecycle()
    val isSpotifyHomeOnly by viewModel.spotifyHomeOnly.collectAsStateWithLifecycle()
    val spotifyMapper = remember { SpotifyYouTubeMapper(database) }

    val isLoading: Boolean by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val pullRefreshState = rememberPullToRefreshState()


    val accountName by viewModel.accountName.collectAsStateWithLifecycle()
    val accountImageUrl by viewModel.accountImageUrl.collectAsStateWithLifecycle()
    val innerTubeCookie by rememberPreference(InnerTubeCookieKey, "")
    val (randomizeHomeOrder) = rememberPreference(RandomizeHomeOrderKey, true)
    val autoRadioQueue by rememberPreference(AutoRadioQueueKey, defaultValue = true)

    LaunchedEffect(Unit) { viewModel.loadHomeData() }

    val shouldShowWrappedCard by viewModel.showWrappedCard.collectAsStateWithLifecycle()
    val wrappedState by viewModel.wrappedManager.state.collectAsStateWithLifecycle()
    val isWrappedDataReady = wrappedState.isDataReady

    val isLoggedIn =
        remember(innerTubeCookie) {
            "SAPISID" in parseCookieString(innerTubeCookie)
        }
    val url = if (isLoggedIn) accountImageUrl else null

    val scope = rememberCoroutineScope()

    val navigateToPlaylist: (String) -> Unit = remember(navController) {
        { playlistId: String ->
            if (playlistId.isSpotifyId()) {
                val strippedId = playlistId.stripSpotifyPrefix()
                if (strippedId == "liked_songs") {
                    navController.navigate("spotify_liked_songs")
                } else {
                    navController.navigate("spotify_playlist/$strippedId")
                }
            } else {
                scope.launch(Dispatchers.IO) {
                    val localById = database.playlist(playlistId).first()
                    val localByBrowseId = if (localById == null) database.playlistByBrowseId(playlistId).first() else null
                    val localPlaylist = localById ?: localByBrowseId
                    withContext(Dispatchers.Main) {
                        if (localPlaylist != null) {
                            navController.navigate("local_playlist/${localPlaylist.id}")
                        } else {
                            navController.navigate("online_playlist/$playlistId")
                        }
                    }
                }
            }
        }
    }

    val localGridItem: @Composable (LocalItem, Boolean, androidx.compose.ui.unit.Dp) -> Unit = { it, hero, cardWidth ->
        when (it) {
            is Song -> {
                AppleEditorialCard(title = it.title, subtitle = it.artists.joinToString(", ") { a -> a.name }, artwork = it.thumbnailUrl, width = cardWidth, hero = hero, playable = true, modifier =
                        Modifier
                            .combinedClickable(
                                onClick = {
                                    if (!isListenTogetherGuest) {
                                        if (it.id == mediaMetadata?.id) {
                                            playerConnection.togglePlayPause()
                                        } else {
                                            playerConnection.playQueue(
                                                if (autoRadioQueue) {
                                                    YouTubeQueue.radio(it.toMediaMetadata())
                                                } else {
                                                    ListQueue(
                                                        title = it.title,
                                                        items = listOf(it.toMediaItem())
                                                    )
                                                }
                                            )
                                        }
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.LongPress,
                                    )
                                    menuState.show {
                                        SongMenu(
                                            originalSong = it,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ),
                )
            }

            is Album -> {
                AppleEditorialCard(title = it.title, subtitle = it.artists.joinToString(", ") { a -> a.name }, artwork = it.thumbnailUrl, width = cardWidth, hero = hero, modifier =
                        Modifier
                            .combinedClickable(
                                onClick = {
                                    navController.navigate("album/${it.id}")
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        AlbumMenu(
                                            originalAlbum = it,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ),
                )
            }

            is Artist -> {
                AppleEditorialCard(title = it.title, subtitle = "Artist", artwork = it.thumbnailUrl, width = cardWidth, hero = hero, modifier =
                        Modifier
                            .combinedClickable(
                                onClick = {
                                    navController.navigate("artist/${it.id}")
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.LongPress,
                                    )
                                    menuState.show {
                                        ArtistMenu(
                                            originalArtist = it,
                                            coroutineScope = scope,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ),
                )
            }

            is Playlist -> AppleEditorialCard(it.title, "Playlist", it.thumbnails.firstOrNull(), width = cardWidth, hero = hero, modifier = Modifier.combinedClickable(onClick = { navigateToPlaylist(it.id) }))
        }
    }

    val ytGridItem: @Composable (YTItem, Boolean, androidx.compose.ui.unit.Dp) -> Unit = { item, hero, cardWidth ->
        AppleEditorialCard(title = item.title, subtitle = when (item) { is SongItem -> item.artists.joinToString(", ") { it.name }; is AlbumItem -> item.artists.orEmpty().joinToString(", ") { it.name }; is ArtistItem -> "Artist"; is PlaylistItem -> "Playlist"; else -> "Podcast" }, artwork = item.thumbnail, width = cardWidth, hero = hero, playable = item is SongItem, modifier =
                Modifier
                    .combinedClickable(
                        onClick = {
                            when (item) {
                                is SongItem -> {
                                    if (!isListenTogetherGuest) {
                                        playerConnection.playQueue(
                                            if (autoRadioQueue) {
                                                YouTubeQueue(
                                                    item.endpoint ?: WatchEndpoint(
                                                        videoId = item.id,
                                                    ),
                                                    item.toMediaMetadata(),
                                                )
                                            } else {
                                                ListQueue(
                                                    title = item.title,
                                                    items = listOf(item.toMediaItem())
                                                )
                                            }
                                        )
                                    }
                                }

                                is AlbumItem -> {
                                    navController.navigate("album/${item.id}")
                                }

                                is ArtistItem -> {
                                    navController.navigate("artist/${item.id}")
                                }

                                is PlaylistItem -> {
                                    navigateToPlaylist(item.id)
                                }

                                is PodcastItem -> {
                                    navController.navigate("online_podcast/${item.id}")
                                }

                                is EpisodeItem -> {
                                    if (!isListenTogetherGuest) {
                                        playerConnection.playQueue(
                                            ListQueue(
                                                title = item.title,
                                                items = listOf(item.toMediaMetadata().toMediaItem()),
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuState.show {
                                when (item) {
                                    is SongItem -> {
                                        YouTubeSongMenu(
                                            song = item,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }

                                    is AlbumItem -> {
                                        YouTubeAlbumMenu(
                                            albumItem = item,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }

                                    is ArtistItem -> {
                                        YouTubeArtistMenu(
                                            artist = item,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }

                                    is PlaylistItem -> {
                                        YouTubePlaylistMenu(
                                            playlist = item,
                                            coroutineScope = scope,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }

                                    is PodcastItem -> {
                                        YouTubePlaylistMenu(
                                            playlist = item.asPlaylistItem(),
                                            coroutineScope = scope,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }

                                    is EpisodeItem -> {
                                        YouTubeSongMenu(
                                            song = item.asSongItem(),
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                }
                            }
                        },
                    ),
        )
    }

    val listState = rememberLazyListState()
    val entry by navController.currentBackStackEntryAsState()
    val scrollToTop = entry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsStateWithLifecycle()
    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) { listState.animateScrollToItem(0); entry?.savedStateHandle?.set("scrollToTop", false) }
    }
    LaunchedEffect(listState, homePage?.continuation) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }.collect { index ->
            if (index != null && index >= listState.layoutInfo.totalItemsCount - 3) viewModel.loadMoreYouTubeItems(homePage?.continuation)
        }
    }
    PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = viewModel::refresh, state = pullRefreshState) {
        LazyColumn(state = listState, contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(), verticalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (!isSpotifyHomeOnly) {
                val picks = (quickPicks.orEmpty() + keepListening.orEmpty()).distinctBy { it.id }
                val remotePicks = homePage?.sections.orEmpty().flatMap { it.items }.distinctBy { it.id }.take(12)
                if (picks.isNotEmpty() || remotePicks.isNotEmpty()) item("top_picks") {
                    Column { AppleHomeHeading("Top Picks for You")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (picks.isNotEmpty()) items(picks.take(12)) { localGridItem(it, true, 220.dp) }
                            else items(remotePicks) { ytGridItem(it, true, 220.dp) }
                        }
                    }
                }
                if (recentlyPlayed.orEmpty().isNotEmpty()) item("recent") {
                    Column { AppleHomeHeading("Recently Played")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(recentlyPlayed.orEmpty().distinctBy { it.id }) { localGridItem(it, false, 150.dp) }
                        }
                    }
                }
                val mixes = homePage?.sections.orEmpty().flatMap { it.items }.filterIsInstance<PlaylistItem>().distinctBy { it.id }
                if (mixes.isNotEmpty()) item("stations") {
                    Column { AppleHomeHeading("Stations & Mixes")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(mixes.take(16)) { ytGridItem(it, false, 165.dp) }
                        }
                    }
                }
                if (dailyDiscover.orEmpty().isNotEmpty()) item("made_for_you") {
                    Column { AppleHomeHeading("Made For You")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dailyDiscover.orEmpty()) { ytGridItem(it.recommendation, false, 165.dp) }
                        }
                    }
                }
                if (forgottenFavorites.orEmpty().isNotEmpty()) item("favorites") {
                    Column { AppleHomeHeading("Rediscover Favorites")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(forgottenFavorites.orEmpty().distinctBy { it.id }) { localGridItem(it, false, 150.dp) }
                        }
                    }
                }
                val personalPlaylists = accountPlaylists.orEmpty() + communityPlaylists.orEmpty().map { it.playlist }
                if (personalPlaylists.isNotEmpty()) item("your_playlists") {
                    Column { AppleHomeHeading("Playlists for You")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(personalPlaylists.distinctBy { it.id }) { ytGridItem(it, false, 165.dp) }
                        }
                    }
                }
                if (savedPodcastShows.isNotEmpty()) item("podcasts") {
                    Column { AppleHomeHeading("Your Shows")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(savedPodcastShows.distinctBy { it.id }) { ytGridItem(it, false, 150.dp) }
                        }
                    }
                }
                if (episodesForLater.isNotEmpty()) item("episodes") {
                    Column { AppleHomeHeading("Episodes for Later")
                        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(episodesForLater.distinctBy { it.id }) { ytGridItem(it, false, 150.dp) }
                        }
                    }
                }
                similarRecommendations.orEmpty().forEachIndexed { index, recommendation ->
                    if (recommendation.items.isNotEmpty()) item("similar_$index") {
                        Column { AppleHomeHeading("Because you like ${recommendation.title.title}")
                            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(recommendation.items.distinctBy { it.id }) { ytGridItem(it, false, 165.dp) }
                            }
                        }
                    }
                }
                homePage?.sections?.forEachIndexed { index, section ->
                    if (section.items.isNotEmpty()) item("feed_$index") {
                        Column { AppleHomeHeading(section.title)
                            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(section.items.distinctBy { it.id }) { ytGridItem(it, false, 165.dp) }
                            }
                        }
                    }
                }
            }
            if (isSpotifyHome || isSpotifyHomeOnly) {
                    spotifyHomeSections?.forEachIndexed { index, section ->
                        item(key = "spotify_section_title_$index") {
                            NavigationTitle(
                                title = resolveSpotifySectionTitle(section),
                                onClick = if (section.title == "spotify_new_releases") {
                                    { navController.navigate("new_release") }
                                } else null,
                                modifier = Modifier.animateItem()
                            )
                        }

                        item(key = "spotify_section_content_$index") {
                            when (section.type) {
                                SectionType.TRACKS -> {
                                    SpotifyTrackSectionRow(
                                        tracks = section.tracks,
                                        horizontalItemWidth = 150.dp,
                                        isPlaying = isPlaying,
                                        currentMediaId = mediaMetadata?.id,
                                        onTrackClick = { track ->
                                            playerConnection.playQueue(
                                                SpotifyQueue(
                                                    initialTrack = track,
                                                    mapper = spotifyMapper,
                                                    context = viewModel.context,
                                                    database = database,
                                                )
                                            )
                                        },
                                        onTrackLongClick = { },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                                SectionType.ARTISTS -> {
                                    SpotifyArtistSectionRow(
                                        artists = section.artists,
                                        onArtistClick = { artist ->
                                            scope.launch(Dispatchers.IO) {
                                                val ytResult = YouTube.search(
                                                    artist.name,
                                                    YouTube.SearchFilter.FILTER_ARTIST,
                                                ).getOrNull()
                                                val ytArtist = ytResult?.items
                                                    ?.firstOrNull { it is ArtistItem }
                                                if (ytArtist != null) {
                                                    withContext(Dispatchers.Main) {
                                                        navController.navigate("artist/${ytArtist.id}")
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                                SectionType.ALBUMS -> {
                                    SpotifyAlbumSectionRow(
                                        albums = section.albums,
                                        onAlbumClick = { album ->
                                            navController.navigate("spotify_album/${album.id}")
                                        },
                                        onAlbumPlay = { album ->
                                            // Spotify-native album playback: resolve the
                                            // album's tracks then hand them to the
                                            // existing playlist queue with initialTracks
                                            // so we don't need a dedicated album queue.
                                            scope.launch(Dispatchers.IO) {
                                                val tracks = Spotify.album(album.id)
                                                    .getOrNull()
                                                    ?.tracks
                                                    ?.items
                                                    ?.filter { !it.isLocal && it.id.isNotEmpty() }
                                                    .orEmpty()
                                                if (tracks.isEmpty()) {
                                                    Timber.w("HomeScreen: no playable tracks for Spotify album ${album.id}")
                                                    return@launch
                                                }
                                                withContext(Dispatchers.Main) {
                                                    playerConnection.playQueue(
                                                        SpotifyPlaylistQueue(
                                                            playlistId = "album_${album.id}",
                                                            initialTracks = tracks,
                                                            startIndex = 0,
                                                            mapper = spotifyMapper,
                                                        ),
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                                SectionType.PLAYLISTS -> {
                                    SpotifyPlaylistSectionRow(
                                        playlists = section.playlists,
                                        onPlaylistClick = { playlist ->
                                            navController.navigate("spotify_playlist/${playlist.id}")
                                        },
                                        onPlaylistLongClick = { playlist ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            menuState.show {
                                                SpotifyPlaylistMenu(
                                                    playlist = playlist,
                                                    onNavigate = { navController.navigate("spotify_playlist/${playlist.id}") },
                                                    onDismiss = menuState::dismiss,
                                                )
                                            }
                                        },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }
                        }
                    }
            }
            if (isLoading) item("loading") { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { ContainedLoadingIndicator() } }
            item("footer") { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AppleHomeHeading(title: String) {
    Text(title, modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp), fontSize = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, letterSpacing = (-0.5).sp)
}
