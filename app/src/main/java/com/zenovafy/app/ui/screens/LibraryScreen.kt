package com.zenovafy.app.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenovafy.app.model.Playlist
import com.zenovafy.app.model.Song
import com.zenovafy.app.ui.components.EmptyState
import com.zenovafy.app.ui.components.GlassCard
import com.zenovafy.app.ui.components.GradientButton
import com.zenovafy.app.ui.components.SectionHeader
import com.zenovafy.app.ui.components.SongRow
import com.zenovafy.app.ui.theme.ZenAccent
import com.zenovafy.app.ui.theme.ZenCard
import com.zenovafy.app.ui.theme.ZenDanger
import com.zenovafy.app.ui.theme.ZenFg
import com.zenovafy.app.ui.theme.ZenIndigo
import com.zenovafy.app.ui.theme.ZenMuted
import com.zenovafy.app.ui.theme.ZenMutedDim
import com.zenovafy.app.ui.theme.ZenViolet

private val LIB_TABS = listOf("Liked", "Playlists", "Recent")

@Composable
fun LibraryScreen(
    favorites: List<Song>,
    playlists: List<Playlist>,
    recents: List<Song>,
    currentSongId: String?,
    onPlay: (List<Song>, Int) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onEnqueue: (Song, Boolean) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Playlist?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 210.dp),
    ) {
        item(key = "library_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.displayMedium,
                        color = ZenFg,
                    )
                    Text(
                        text = "Your collection, saved on device",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZenMuted,
                    )
                }
                GradientButton(
                    text = "New",
                    onClick = { showCreateDialog = true },
                    icon = Icons.Rounded.Add,
                )
            }
        }

        item(key = "library_stats") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard(value = favorites.size.toString(), label = "Liked", modifier = Modifier.weight(1f))
                StatCard(value = playlists.size.toString(), label = "Playlists", modifier = Modifier.weight(1f))
                StatCard(value = recents.size.toString(), label = "Recent", modifier = Modifier.weight(1f))
            }
        }

        item(key = "library_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LIB_TABS.forEachIndexed { index, label ->
                    SegmentChip(
                        text = label,
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (favorites.isEmpty()) {
                    item(key = "liked_empty") {
                        EmptyState(
                            icon = Icons.Rounded.FavoriteBorder,
                            title = "Nothing liked yet",
                            message = "Tap the heart on any song to save it here for quick listening.",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    item(key = "liked_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${favorites.size} liked songs",
                                style = MaterialTheme.typography.bodySmall,
                                color = ZenMuted,
                                modifier = Modifier.weight(1f),
                            )
                            GradientButton(
                                text = "Play all",
                                onClick = { onPlay(favorites, 0) },
                                icon = Icons.Rounded.PlayArrow,
                            )
                        }
                    }
                    itemsIndexed(
                        items = favorites,
                        key = { _, song -> "liked_${song.id}" },
                    ) { index, song ->
                        SongRow(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            isFavorite = true,
                            onClick = { onPlay(favorites, index) },
                            onToggleFavorite = { onToggleFavorite(song) },
                            moreActions = listOf(
                                "Play next" to { onEnqueue(song, true) },
                                "Add to queue" to { onEnqueue(song, false) },
                                "Add to playlist" to { onAddToPlaylist(song) },
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                }
            }

            1 -> {
                if (playlists.isEmpty()) {
                    item(key = "playlists_empty") {
                        EmptyState(
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            title = "No playlists yet",
                            message = "Create a playlist and start collecting tracks for every mood.",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    items(playlists, key = { "playlist_${it.id}" }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onClick = { onOpenPlaylist(playlist.id) },
                            onPlay = {
                                if (playlist.songs.isNotEmpty()) onPlay(playlist.songs, 0)
                            },
                            onDelete = { pendingDelete = playlist },
                        )
                    }
                }
            }

            2 -> {
                if (recents.isEmpty()) {
                    item(key = "recents_empty") {
                        EmptyState(
                            icon = Icons.Rounded.History,
                            title = "No listening history yet",
                            message = "Songs you play will show up here so you can jump back in.",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    item(key = "recents_header") {
                        SectionHeader(
                            title = "Recently Played",
                            subtitle = "Your last ${recents.size} tracks",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                    itemsIndexed(
                        items = recents,
                        key = { _, song -> "recent_row_${song.id}" },
                    ) { index, song ->
                        SongRow(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            isFavorite = favorites.any { it.id == song.id },
                            onClick = { onPlay(recents, index) },
                            onToggleFavorite = { onToggleFavorite(song) },
                            moreActions = listOf(
                                "Play next" to { onEnqueue(song, true) },
                                "Add to queue" to { onEnqueue(song, false) },
                                "Add to playlist" to { onAddToPlaylist(song) },
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name ->
                onCreatePlaylist(name)
                showCreateDialog = false
                selectedTab = 1
            },
        )
    }

    val toDelete = pendingDelete
    if (toDelete != null) {
        ConfirmDialog(
            title = "Delete \"${toDelete.name}\"?",
            message = "This removes the playlist from your library. The songs stay on Zenovafy.",
            confirmText = "Delete",
            onConfirm = {
                onDeletePlaylist(toDelete.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = ZenAccent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ZenMuted,
            )
        }
    }
}

@Composable
private fun SegmentChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) ZenAccent.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (selected) ZenAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f), shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) ZenAccent else ZenFg,
        )
    }
}

@Composable
private fun PlaylistCard(
    playlist: Playlist,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(ZenViolet, ZenIndigo)))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = ZenFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${playlist.songs.size} ${if (playlist.songs.size == 1) "song" else "songs"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZenMuted,
                )
            }
            if (playlist.songs.isNotEmpty()) {
                IconButton(onClick = onPlay, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${playlist.name}",
                        tint = ZenAccent,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete ${playlist.name}",
                    tint = ZenMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZenCard,
        titleContentColor = ZenFg,
        textContentColor = ZenMuted,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "New playlist",
                style = MaterialTheme.typography.headlineMedium,
                color = ZenFg,
            )
        },
        text = {
            Column {
                Text(
                    text = "Give it a name \u2014 you can add songs from Search or your Library.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZenMuted,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    singleLine = true,
                    placeholder = { Text("Playlist name", color = ZenMutedDim) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = ZenFg),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ZenAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                        cursorColor = ZenAccent,
                        focusedContainerColor = Color.White.copy(alpha = 0.05f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                    ),
                )
            }
        },
        confirmButton = {
            GradientButton(
                text = "Create",
                onClick = { if (name.isNotBlank()) onCreate(name.trim()) },
                enabled = name.isNotBlank(),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = ZenMuted,
                )
            }
        },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZenCard,
        titleContentColor = ZenFg,
        textContentColor = ZenMuted,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ZenFg,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ZenMuted,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    style = MaterialTheme.typography.labelLarge,
                    color = ZenDanger,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = ZenMuted,
                )
            }
        },
    )
}
