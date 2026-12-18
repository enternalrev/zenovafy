package com.zenovafy.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zenovafy.app.model.Playlist
import com.zenovafy.app.model.Song
import com.zenovafy.app.ui.components.GlassCard
import com.zenovafy.app.ui.components.LiquidBackground
import com.zenovafy.app.ui.components.MiniPlayer
import com.zenovafy.app.ui.components.ZenBottomBar
import com.zenovafy.app.ui.components.ZenTab
import com.zenovafy.app.ui.screens.CreatePlaylistDialog
import com.zenovafy.app.ui.screens.HomeScreen
import com.zenovafy.app.ui.screens.LibraryScreen
import com.zenovafy.app.ui.screens.PlayerScreen
import com.zenovafy.app.ui.screens.PlaylistScreen
import com.zenovafy.app.ui.screens.SearchScreen
import com.zenovafy.app.ui.theme.ZenAccent
import com.zenovafy.app.ui.theme.ZenFg
import com.zenovafy.app.ui.theme.ZenMuted
import com.zenovafy.app.viewmodel.ZenovafyViewModel

@Composable
fun ZenovafyApp(viewModel: ZenovafyViewModel = viewModel()) {
    val home by viewModel.home.collectAsStateWithLifecycle()
    val search by viewModel.search.collectAsStateWithLifecycle()
    val player by viewModel.player.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val recents by viewModel.recents.collectAsStateWithLifecycle()
    val lyrics by viewModel.lyrics.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(ZenTab.HOME) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var openPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    var songForPlaylist by remember { mutableStateOf<Song?>(null) }

    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Playback works even if notifications are declined. */ }

    val requestPlay: (List<Song>, Int) -> Unit = { songs, index ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.playQueue(songs, index)
    }

    val playlist = openPlaylistId?.let { id -> playlists.firstOrNull { it.id == id } }

    BackHandler(enabled = showPlayer) { showPlayer = false }
    BackHandler(enabled = !showPlayer && openPlaylistId != null) { openPlaylistId = null }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackground()

        when {
            playlist != null -> PlaylistScreen(
                playlist = playlist,
                favoriteIds = favoriteIds,
                currentSongId = player.song?.id,
                onBack = { openPlaylistId = null },
                onPlay = requestPlay,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onRemoveSong = { song -> viewModel.removeFromPlaylist(playlist.id, song.id) },
                onDeletePlaylist = {
                    viewModel.deletePlaylist(playlist.id)
                    openPlaylistId = null
                },
            )

            selectedTab == ZenTab.HOME -> HomeScreen(
                state = home,
                recents = recents,
                currentSongId = player.song?.id,
                onRefresh = { viewModel.loadHome(force = true) },
                onPlay = requestPlay,
                onSearchClick = { selectedTab = ZenTab.SEARCH },
            )

            selectedTab == ZenTab.SEARCH -> SearchScreen(
                state = search,
                favorites = favoriteIds,
                onQueryChange = viewModel::onSearchQueryChange,
                onSubmit = { viewModel.submitSearch() },
                onPlay = requestPlay,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onEnqueue = { song, next -> viewModel.enqueue(song, next) },
                onAddToPlaylist = { songForPlaylist = it },
            )

            else -> LibraryScreen(
                favorites = favorites,
                playlists = playlists,
                recents = recents,
                currentSongId = player.song?.id,
                onPlay = requestPlay,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                onDeletePlaylist = { viewModel.deletePlaylist(it) },
                onOpenPlaylist = { openPlaylistId = it },
                onEnqueue = { song, next -> viewModel.enqueue(song, next) },
                onAddToPlaylist = { songForPlaylist = it },
            )
        }

        // Bottom docks: mini-player + navigation
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            AnimatedVisibility(
                visible = player.song != null && !showPlayer,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
            ) {
                MiniPlayer(
                    state = player,
                    onOpen = { showPlayer = true },
                    onTogglePlay = viewModel::togglePlayPause,
                    onNext = viewModel::next,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            if (playlist == null) {
                ZenBottomBar(
                    current = selectedTab,
                    onSelect = { selectedTab = it },
                )
            }
        }

        // Full-screen player overlay
        AnimatedVisibility(
            visible = showPlayer && player.song != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            PlayerScreen(
                state = player,
                favoriteIds = favoriteIds,
                lyrics = lyrics,
                onClose = { showPlayer = false },
                onTogglePlay = viewModel::togglePlayPause,
                onNext = viewModel::next,
                onPrevious = viewModel::previous,
                onSeek = { viewModel.seekTo(it) },
                onToggleShuffle = viewModel::toggleShuffle,
                onCycleRepeat = viewModel::cycleRepeat,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onLoadLyrics = { viewModel.loadLyrics(it) },
                onJumpQueue = { viewModel.jumpToQueueIndex(it) },
            )
        }
    }

    val pickSong = songForPlaylist
    if (pickSong != null) {
        AddToPlaylistSheet(
            song = pickSong,
            playlists = playlists,
            onAdd = { playlistId ->
                viewModel.addToPlaylist(playlistId, pickSong)
                songForPlaylist = null
            },
            onCreate = { name ->
                val created = viewModel.createPlaylist(name)
                viewModel.addToPlaylist(created.id, pickSong)
                songForPlaylist = null
            },
            onDismiss = { songForPlaylist = null },
        )
    }
}

@Composable
private fun AddToPlaylistSheet(
    song: Song,
    playlists: List<Playlist>,
    onAdd: (String) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14132E),
        contentColor = ZenFg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.3f)) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Add to playlist",
                style = MaterialTheme.typography.headlineMedium,
                color = ZenFg,
            )
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodySmall,
                color = ZenMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.heightIn(min = 12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "new_playlist") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                        onClick = { creating = true },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ZenAccent.copy(alpha = 0.18f))
                                    .border(1.dp, ZenAccent.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = ZenAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "New playlist",
                                style = MaterialTheme.typography.titleMedium,
                                color = ZenFg,
                            )
                        }
                    }
                }
                items(playlists, key = { it.id }) { pl ->
                    val contains = pl.songs.any { it.id == song.id }
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                        onClick = { if (contains) onDismiss() else onAdd(pl.id) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(ZenAccent.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f)))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                    contentDescription = null,
                                    tint = ZenFg,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pl.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ZenFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${pl.songs.size} ${if (pl.songs.size == 1) "song" else "songs"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ZenMuted,
                                )
                            }
                            if (contains) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Already in playlist",
                                    tint = ZenAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        CreatePlaylistDialog(
            onDismiss = { creating = false },
            onCreate = { name ->
                creating = false
                onCreate(name)
            },
        )
    }
}
