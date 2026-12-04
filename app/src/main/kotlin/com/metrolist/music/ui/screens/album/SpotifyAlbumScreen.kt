/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.screens.album
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import com.metrolist.music.ui.components.glass.AppleCollectionSurface
import com.metrolist.music.ui.components.glass.AppleIcon
import com.metrolist.music.ui.components.glass.AppleCapsule
import com.metrolist.music.ui.components.glass.AppleRed
import com.metrolist.music.ui.component.LocalMenuState
import com.metrolist.music.ui.menu.SpotifyTrackMenu
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp

import com.metrolist.music.ui.theme.ArtworkHeader
import com.metrolist.music.ui.theme.EditorialTitle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.ListThumbnailSize
import com.metrolist.music.constants.ThumbnailCornerRadius
import com.metrolist.music.playback.queues.SpotifyPlaylistQueue
import com.metrolist.music.ui.component.IconButton
import com.metrolist.music.ui.component.ItemThumbnail
import com.metrolist.music.ui.component.ListItem
import com.metrolist.music.ui.utils.backToMain
import com.metrolist.music.utils.joinByBullet
import com.metrolist.music.utils.makeTimeString
import com.metrolist.music.LocalDatabase
import com.metrolist.music.viewmodels.SpotifyAlbumViewModel
import com.metrolist.spotify.SpotifyMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyAlbumScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: SpotifyAlbumViewModel = hiltViewModel(),
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val database = LocalDatabase.current

    val album by viewModel.album.collectAsState()
    val tracks by viewModel.tracks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val isPlaying by playerConnection.isPlaying.collectAsState()
    val currentSpotifyId by produceState<String?>(initialValue = null, mediaMetadata?.id) {
        val ytId = mediaMetadata?.id
        value = if (ytId != null) {
            withContext(Dispatchers.IO) { database.getSpotifyMatchByYouTubeId(ytId)?.spotifyId }
        } else {
            null
        }
    }

    val lazyListState = rememberLazyListState()

    AppleCollectionSurface(album?.images?.firstOrNull()?.url) {
        LazyColumn(
            state = lazyListState,
            contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
        ) {
            item(key = "header") {
                ArtworkHeader(album?.images?.firstOrNull()?.url) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        val thumbnailUrl = album?.images
                            ?.firstOrNull { (it.width ?: 0) >= 300 }?.url
                            ?: album?.images?.firstOrNull()?.url

                        if (thumbnailUrl != null) {
                            AsyncImage(
                                model = thumbnailUrl,
                                contentDescription = album?.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(220.dp)
                                    .shadow(20.dp, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp)),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        Text(
                            text = album?.name ?: "",
                            style = EditorialTitle,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = album?.artists?.joinToString { it.name } ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppleRed,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        val metaInfo = buildList {
                            album?.albumType?.replaceFirstChar { it.uppercase() }?.let { add(it) }
                            album?.releaseDate?.take(4)?.let { add(it) }
                            if (tracks.isNotEmpty()) {
                                add(pluralStringResource(R.plurals.n_song, tracks.size, tracks.size))
                            }
                        }
                        if (metaInfo.isNotEmpty()) {
                            Text(
                                text = metaInfo.joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (!isLoading && tracks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AppleCapsule(stringResource(R.string.play), R.drawable.play, {
                                    album?.id?.let { id -> playerConnection.playQueue(SpotifyPlaylistQueue("album_$id", tracks, 0, viewModel.mapper)) }
                                }, Modifier.weight(1f))
                                AppleCapsule(stringResource(R.string.shuffle), R.drawable.shuffle, {
                                    album?.id?.let { id -> playerConnection.playQueue(SpotifyPlaylistQueue("album_$id", tracks.shuffled(), 0, viewModel.mapper)) }
                                }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (error != null) {
                item(key = "error") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = error ?: "",
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AppleCapsule(stringResource(R.string.retry_button), R.drawable.replay, { viewModel.retry() })
                    }
                }
            }

            if (!isLoading && error == null && tracks.isEmpty()) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.spotify_no_tracks),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            itemsIndexed(
                items = tracks,
                key = { index, track -> "track_${track.id}_$index" },
            ) { index, track ->
                val isActive = currentSpotifyId == track.id
                val menu = LocalMenuState.current
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable {
                        album?.id?.let { id -> playerConnection.playQueue(SpotifyPlaylistQueue("album_$id", tracks, index, viewModel.mapper)) }
                    }, verticalAlignment = Alignment.CenterVertically) {
                        Text((index + 1).toString(), modifier = Modifier.width(30.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        Text(track.name, modifier = Modifier.weight(1f), color = if (isActive) AppleRed else MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        AppleIcon(R.drawable.more_horiz, "Track options", { menu.show { SpotifyTrackMenu(track, viewModel.mapper, onDismiss = menu::dismiss, navController = navController) } })
                    }
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = .13f)))
                }
            }
        }

        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, scrolledContainerColor = MaterialTheme.colorScheme.surface),
            title = { Text(album?.name ?: stringResource(R.string.albums)) },
            navigationIcon = {
                IconButton(
                    onClick = navController::navigateUp,
                    onLongClick = navController::backToMain,
                ) {
                    Icon(
                        painterResource(R.drawable.arrow_back),
                        contentDescription = null,
                    )
                }
            },
        )
    }
}
