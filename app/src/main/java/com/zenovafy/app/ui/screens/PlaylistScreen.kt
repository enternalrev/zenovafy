package com.zenovafy.app.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenovafy.app.model.Playlist
import com.zenovafy.app.model.Song
import com.zenovafy.app.ui.components.EmptyState
import com.zenovafy.app.ui.components.GlassIconButton
import com.zenovafy.app.ui.components.GradientButton
import com.zenovafy.app.ui.components.SongRow
import com.zenovafy.app.ui.theme.ZenFg
import com.zenovafy.app.ui.theme.ZenMuted

@Composable
fun PlaylistScreen(
    playlist: Playlist,
    favoriteIds: Set<String>,
    currentSongId: String?,
    onBack: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onRemoveSong: (Song) -> Unit,
    onDeletePlaylist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 210.dp),
    ) {
        item(key = "playlist_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to library",
                    onClick = onBack,
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ZenFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Playlist \u00b7 ${playlist.songs.size} ${if (playlist.songs.size == 1) "song" else "songs"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZenMuted,
                    )
                }
                GlassIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete playlist",
                    onClick = { confirmDelete = true },
                )
            }
        }

        item(key = "playlist_actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GradientButton(
                    text = "Play all",
                    onClick = { if (playlist.songs.isNotEmpty()) onPlay(playlist.songs, 0) },
                    icon = Icons.Rounded.PlayArrow,
                    enabled = playlist.songs.isNotEmpty(),
                )
            }
        }

        if (playlist.songs.isEmpty()) {
            item(key = "playlist_empty") {
                EmptyState(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    title = "This playlist is empty",
                    message = "Find a song in Search, tap its menu, and choose \"Add to playlist\".",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        } else {
            itemsIndexed(
                items = playlist.songs,
                key = { _, song -> "${playlist.id}_${song.id}" },
            ) { index, song ->
                SongRow(
                    song = song,
                    isCurrent = song.id == currentSongId,
                    isFavorite = song.id in favoriteIds,
                    onClick = { onPlay(playlist.songs, index) },
                    onToggleFavorite = { onToggleFavorite(song) },
                    moreActions = listOf("Remove from playlist" to { onRemoveSong(song) }),
                    modifier = Modifier.padding(horizontal = 14.dp),
                )
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete \"${playlist.name}\"?",
            message = "This removes the playlist from your library. The songs stay on Zenovafy.",
            confirmText = "Delete",
            onConfirm = {
                confirmDelete = false
                onDeletePlaylist()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
