package com.zenovafy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.zenovafy.app.model.Song
import com.zenovafy.app.ui.components.EmptyState
import com.zenovafy.app.ui.components.GlassCard
import com.zenovafy.app.ui.components.GlassIconButton
import com.zenovafy.app.ui.components.GradientButton
import com.zenovafy.app.ui.components.ShimmerBox
import com.zenovafy.app.ui.components.SongRow
import com.zenovafy.app.ui.theme.ZenAccent
import com.zenovafy.app.ui.theme.ZenFg
import com.zenovafy.app.ui.theme.ZenMuted
import com.zenovafy.app.viewmodel.SearchUiState

private val SUGGESTIONS = listOf(
    "Arijit Singh",
    "Diljit Dosanjh",
    "Taylor Swift",
    "Lo-Fi",
    "Punjabi",
    "90s Bollywood",
    "K-Pop",
    "The Weeknd",
)

@Composable
fun SearchScreen(
    state: SearchUiState,
    favorites: Set<String>,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onEnqueue: (Song, Boolean) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val suggestions = remember { SUGGESTIONS }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 210.dp),
    ) {
        item(key = "search_header") {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.displayMedium,
                    color = ZenFg,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Millions of songs, one glass away.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZenMuted,
                )
                Spacer(Modifier.height(14.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (state.loading) ZenAccent else ZenMuted,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp)
                        ) {
                            if (state.query.isEmpty()) {
                                Text(
                                    text = "Songs, artists, albums\u2026",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ZenMuted,
                                )
                            }
                            BasicTextField(
                                value = state.query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = ZenFg),
                                cursorBrush = SolidColor(ZenAccent),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    focusManager.clearFocus()
                                    onSubmit()
                                }),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = ZenMuted,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Search",
                            onClick = {
                                focusManager.clearFocus()
                                onSubmit()
                            },
                            size = 44.dp,
                            iconSize = 20.dp,
                            active = true,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        if (!state.hasSearched && !state.loading) {
            item(key = "suggestions") {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 16.dp)
                ) {
                    Text(
                        text = "Trending searches",
                        style = MaterialTheme.typography.titleMedium,
                        color = ZenFg,
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        suggestions.forEach { suggestion ->
                            SuggestionChip(text = suggestion, onClick = { onQueryChange(suggestion); onSubmit() })
                        }
                    }
                }
            }
        }

        if (state.hasSearched) {
            val error = state.error
            when {
                state.loading -> items(6) { index ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ShimmerBox(modifier = Modifier.size(54.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            ShimmerBox(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp))
                            Spacer(Modifier.height(8.dp))
                            ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(11.dp))
                        }
                    }
                }

                error != null -> item(key = "search_error") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        Column {
                            Text(
                                text = "Search hit a snag",
                                style = MaterialTheme.typography.titleMedium,
                                color = ZenFg,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = ZenMuted,
                            )
                            Spacer(Modifier.height(14.dp))
                            GradientButton(
                                text = "Try again",
                                onClick = onSubmit,
                                icon = Icons.Rounded.Search,
                            )
                        }
                    }
                }

                state.results.isEmpty() -> item(key = "search_empty") {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "No matches for \"${state.query.trim()}\"",
                        message = "Try a different spelling, a shorter title, or search by artist.",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    )
                }

                else -> {
                    item(key = "search_results_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${state.results.size} songs",
                                style = MaterialTheme.typography.bodySmall,
                                color = ZenMuted,
                                modifier = Modifier.weight(1f),
                            )
                            GradientButton(
                                text = "Play all",
                                onClick = { onPlay(state.results, 0) },
                                icon = Icons.Rounded.PlayArrow,
                            )
                        }
                    }
                    itemsIndexed(
                        items = state.results,
                        key = { _, song -> "result_${song.id}" },
                    ) { index, song ->
                        SongRow(
                            song = song,
                            isCurrent = false,
                            isFavorite = song.id in favorites,
                            onClick = { onPlay(state.results, index) },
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
}

@Composable
private fun SuggestionChip(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = ZenFg,
        )
    }
}
