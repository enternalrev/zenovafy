package com.zenovafy.app.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.zenovafy.app.data.LrcParser
import com.zenovafy.app.model.LyricLine
import com.zenovafy.app.model.RepeatMode
import com.zenovafy.app.model.Song
import com.zenovafy.app.ui.components.Artwork
import com.zenovafy.app.ui.components.GlassIconButton
import com.zenovafy.app.ui.components.GlassPillButton
import com.zenovafy.app.ui.components.LiquidBackground
import com.zenovafy.app.ui.formatMillis
import com.zenovafy.app.ui.theme.Poppins
import com.zenovafy.app.ui.theme.ZenAccent
import com.zenovafy.app.ui.theme.ZenAccentDeep
import com.zenovafy.app.ui.theme.ZenAccentLight
import com.zenovafy.app.ui.theme.ZenBg
import com.zenovafy.app.ui.theme.ZenFg
import com.zenovafy.app.ui.theme.ZenMuted
import com.zenovafy.app.ui.theme.ZenMutedDim
import com.zenovafy.app.viewmodel.LyricsUiState
import com.zenovafy.app.viewmodel.PlayerUiState

@Composable
fun PlayerScreen(
    state: PlayerUiState,
    favoriteIds: Set<String>,
    lyrics: LyricsUiState,
    onClose: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onLoadLyrics: (Song) -> Unit,
    onJumpQueue: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    val song = state.song ?: return
    var dragMs by remember(song.id) { mutableStateOf<Long?>(null) }
    val isFavorite = song.id in favoriteIds

    LaunchedEffect(showLyrics, song.id) {
        if (showLyrics && lyrics.songId != song.id) onLoadLyrics(song)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZenBg)
    ) {
        LiquidBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Close player",
                    onClick = onClose,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                        color = ZenMuted,
                    )
                    Text(
                        text = song.album.ifBlank { "Zenovafy" },
                        style = MaterialTheme.typography.bodySmall,
                        color = ZenMutedDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = "Open queue",
                    onClick = { showQueue = true },
                )
            }

            // Artwork frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.06f))
                            ),
                            shape = RoundedCornerShape(32.dp),
                        )
                        .padding(8.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(song.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Album artwork for ${song.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(26.dp)),
                    )
                }
            }

            // Title + favourite
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ZenFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZenMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(10.dp))
                GlassIconButton(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove from Liked Songs" else "Add to Liked Songs",
                    onClick = { onToggleFavorite(song) },
                    active = isFavorite,
                )
            }

            Spacer(Modifier.height(14.dp))

            // Seek bar
            val duration = state.durationMs.coerceAtLeast(1L)
            val shownPosition = (dragMs ?: state.positionMs).coerceIn(0L, duration)
            Slider(
                value = shownPosition.toFloat().coerceIn(0f, duration.toFloat()),
                onValueChange = { dragMs = it.toLong() },
                onValueChangeFinished = {
                    dragMs?.let(onSeek)
                    dragMs = null
                },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = ZenAccent,
                    activeTrackColor = ZenAccent,
                    inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatMillis(shownPosition),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZenMuted,
                )
                Text(
                    text = formatMillis(duration),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZenMuted,
                )
            }

            Spacer(Modifier.height(8.dp))

            // Transport controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.Shuffle,
                    contentDescription = if (state.shuffle) "Shuffle on" else "Shuffle off",
                    onClick = onToggleShuffle,
                    active = state.shuffle,
                    size = 46.dp,
                    iconSize = 20.dp,
                )
                GlassIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous track",
                    onClick = onPrevious,
                    size = 54.dp,
                    iconSize = 28.dp,
                )
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ZenAccentLight, ZenAccent, ZenAccentDeep)))
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable(role = Role.Button, onClick = onTogglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = Color(0xFF06200E),
                        modifier = Modifier.size(38.dp),
                    )
                }
                GlassIconButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = "Next track",
                    onClick = onNext,
                    size = 54.dp,
                    iconSize = 28.dp,
                )
                GlassIconButton(
                    icon = if (state.repeat == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = when (state.repeat) {
                        RepeatMode.OFF -> "Repeat off"
                        RepeatMode.ALL -> "Repeat all"
                        RepeatMode.ONE -> "Repeat one"
                    },
                    onClick = onCycleRepeat,
                    active = state.repeat != RepeatMode.OFF,
                    size = 46.dp,
                    iconSize = 20.dp,
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassPillButton(
                    text = "Lyrics",
                    icon = Icons.Rounded.Lyrics,
                    onClick = { showLyrics = true },
                    modifier = Modifier.weight(1f),
                )
                GlassPillButton(
                    text = "Queue ${state.queue.size}",
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    onClick = { showQueue = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (showLyrics) {
            LyricsSheet(
                state = state,
                lyrics = lyrics,
                onDismiss = { showLyrics = false },
            )
        }
        if (showQueue) {
            QueueSheet(
                state = state,
                onJump = { index ->
                    onJumpQueue(index)
                    showQueue = false
                },
                onDismiss = { showQueue = false },
            )
        }
    }
}

@Composable
private fun LyricsSheet(
    state: PlayerUiState,
    lyrics: LyricsUiState,
    onDismiss: () -> Unit,
) {
    val songId = state.song?.id
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14132E),
        contentColor = ZenFg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.3f)) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Lyrics",
                style = MaterialTheme.typography.headlineMedium,
                color = ZenFg,
            )
            Text(
                text = state.song?.title.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = ZenMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(14.dp))
            val matchesCurrent = lyrics.songId == songId
            when {
                lyrics.loading || !matchesCurrent && lyrics.error == null && lyrics.synced.isEmpty() && lyrics.plain == null -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(220.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = ZenAccent)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Looking for lyrics\u2026",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ZenMuted,
                            )
                        }
                    }
                }

                matchesCurrent && lyrics.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = lyrics.error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZenMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                matchesCurrent && lyrics.synced.isNotEmpty() -> {
                    SyncedLyrics(lines = lyrics.synced, positionMs = state.positionMs)
                }

                matchesCurrent && lyrics.plain != null -> {
                    PlainLyrics(plain = lyrics.plain)
                }

                else -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No lyrics found for this track",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZenMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyrics(lines: List<LyricLine>, positionMs: Long) {
    val activeIndex = LrcParser.activeIndex(lines, positionMs)
    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex, lines.size) {
        if (activeIndex >= 0) {
            listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 260.dp, max = 440.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        itemsIndexed(lines) { index, line ->
            val isActive = index == activeIndex
            val isPast = index < activeIndex
            Text(
                text = line.text,
                color = when {
                    isActive -> ZenAccent
                    isPast -> ZenMutedDim
                    else -> ZenFg.copy(alpha = 0.88f)
                },
                style = TextStyle(
                    fontFamily = Poppins,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    fontSize = if (isActive) 21.sp else 17.sp,
                    lineHeight = 27.sp,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
            )
        }
    }
}

@Composable
private fun PlainLyrics(plain: String) {
    val lines = remember(plain) { LrcParser.plainLines(plain) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 440.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
    ) {
        lines.forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 27.sp),
                color = ZenFg.copy(alpha = 0.88f),
                modifier = Modifier.padding(vertical = 5.dp),
            )
        }
    }
}

@Composable
private fun QueueSheet(
    state: PlayerUiState,
    onJump: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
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
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = "Up next",
                style = MaterialTheme.typography.headlineMedium,
                color = ZenFg,
            )
            Text(
                text = "${state.queue.size} ${if (state.queue.size == 1) "track" else "tracks"} in queue",
                style = MaterialTheme.typography.bodySmall,
                color = ZenMuted,
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                itemsIndexed(state.queue) { index, song ->
                    val isCurrent = index == state.queueIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) { onJump(index) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Artwork(
                            url = song.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            corner = 14.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCurrent) ZenAccent else ZenFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = song.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = ZenMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Now playing",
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
