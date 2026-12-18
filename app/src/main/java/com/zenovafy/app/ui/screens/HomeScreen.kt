package com.zenovafy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zenovafy.app.model.Song
import com.zenovafy.app.ui.components.GlassCard
import com.zenovafy.app.ui.components.GlassIconButton
import com.zenovafy.app.ui.components.GradientButton
import com.zenovafy.app.ui.components.SectionHeader
import com.zenovafy.app.ui.components.ShimmerBox
import com.zenovafy.app.ui.components.SongCard
import com.zenovafy.app.ui.currentGreeting
import com.zenovafy.app.ui.theme.ZenAccent
import com.zenovafy.app.ui.theme.ZenFg
import com.zenovafy.app.ui.theme.ZenMuted
import com.zenovafy.app.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    state: HomeUiState,
    recents: List<Song>,
    currentSongId: String?,
    onRefresh: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recentItems = recents.take(12)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 210.dp),
    ) {
        // Brand header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Zeno",
                            style = MaterialTheme.typography.displayMedium,
                            color = ZenFg,
                        )
                        Text(
                            text = "vafy",
                            style = MaterialTheme.typography.displayMedium,
                            color = ZenAccent,
                        )
                    }
                    Text(
                        text = "Liquid glass music, streaming free",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZenMuted,
                    )
                }
                GlassIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Refresh home feed",
                    onClick = onRefresh,
                )
            }
        }

        // Greeting + search entry
        item(key = "hero") {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${currentGreeting()}, listener",
                    style = MaterialTheme.typography.titleLarge,
                    color = ZenFg,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "What do you feel like playing today?",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZenMuted,
                )
                Spacer(Modifier.height(14.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    onClick = onSearchClick,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ZenMuted,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Search songs, artists, moods\u2026",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ZenMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = ZenAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // Loading skeletons
        if (state.loading && state.sections.isEmpty()) {
            items(2) { index ->
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ShimmerBox(modifier = Modifier.width(170.dp).height(22.dp))
                        Spacer(Modifier.height(8.dp))
                        ShimmerBox(modifier = Modifier.width(120.dp).height(12.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        repeat(3) {
                            Column(modifier = Modifier.width(148.dp)) {
                                ShimmerBox(
                                    modifier = Modifier.fillMaxWidth().height(148.dp),
                                    shape = RoundedCornerShape(24.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                ShimmerBox(modifier = Modifier.width(110.dp).height(12.dp))
                            }
                        }
                    }
                }
            }
        }

        // Error state
        val error = state.error
        if (error != null) {
            item(key = "error") {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    Column {
                        Text(
                            text = "Couldn't load your mix",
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
                            onClick = onRefresh,
                            icon = Icons.Rounded.Refresh,
                        )
                    }
                }
            }
        }

        // Catalog sections
        state.sections.forEach { section ->
            item(key = "section_header_${section.id}") {
                SectionHeader(
                    title = section.title,
                    subtitle = section.subtitle,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp).padding(top = 8.dp),
                )
            }
            item(key = "section_row_${section.id}") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(
                        items = section.songs,
                        key = { _, song -> "${section.id}_${song.id}" },
                    ) { index, song ->
                        SongCard(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            onClick = { onPlay(section.songs, index) },
                        )
                    }
                }
            }
        }

        // Recently played
        if (recentItems.isNotEmpty()) {
            item(key = "recents_header") {
                SectionHeader(
                    title = "Recently Played",
                    subtitle = "Pick up where you left off",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp).padding(top = 8.dp),
                )
            }
            item(key = "recents_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(
                        items = recentItems,
                        key = { _, song -> "recent_${song.id}" },
                    ) { index, song ->
                        SongCard(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            onClick = { onPlay(recentItems, index) },
                        )
                    }
                }
            }
        }

        // Footer accent
        item(key = "footer") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 26.dp, start = 20.dp, end = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Catalog by JioSaavn \u00b7 Lyrics by LRCLIB",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZenMuted.copy(alpha = 0.55f),
                )
            }
        }
    }
}
