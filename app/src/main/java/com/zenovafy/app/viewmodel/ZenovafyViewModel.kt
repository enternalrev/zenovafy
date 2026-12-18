package com.zenovafy.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import com.zenovafy.app.data.MusicRepository
import com.zenovafy.app.model.HomeSection
import com.zenovafy.app.model.LyricLine
import com.zenovafy.app.model.RepeatMode
import com.zenovafy.app.model.Song
import com.zenovafy.app.playback.PlayerConnection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = false,
    val sections: List<HomeSection> = emptyList(),
    val error: String? = null,
)

data class SearchUiState(
    val query: String = "",
    val loading: Boolean = false,
    val results: List<Song> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false,
)

data class PlayerUiState(
    val song: Song? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeat: RepeatMode = RepeatMode.OFF,
    val queue: List<Song> = emptyList(),
    val queueIndex: Int = -1,
)

data class LyricsUiState(
    val songId: String? = null,
    val loading: Boolean = false,
    val synced: List<LyricLine> = emptyList(),
    val plain: String? = null,
    val error: String? = null,
)

class ZenovafyViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = MusicRepository(app)
    private val connection = PlayerConnection(app)

    val favorites: StateFlow<List<Song>> = repository.favorites
    val playlists: StateFlow<List<com.zenovafy.app.model.Playlist>> = repository.playlists
    val recents: StateFlow<List<Song>> = repository.recents

    private val _home = MutableStateFlow(HomeUiState())
    val home: StateFlow<HomeUiState> = _home.asStateFlow()

    private val _search = MutableStateFlow(SearchUiState())
    val search: StateFlow<SearchUiState> = _search.asStateFlow()

    private val _player = MutableStateFlow(PlayerUiState())
    val player: StateFlow<PlayerUiState> = _player.asStateFlow()

    private val _lyrics = MutableStateFlow(LyricsUiState())
    val lyrics: StateFlow<LyricsUiState> = _lyrics.asStateFlow()

    private var searchJob: Job? = null
    private var lyricsJob: Job? = null
    private var attachedController: MediaController? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = refreshPlayerState()

        override fun onPlaybackStateChanged(playbackState: Int) = refreshPlayerState()

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            refreshPlayerState()
            repository.song(mediaItem?.mediaId)?.let { repository.addRecent(it) }
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) = refreshPlayerState()

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) = refreshPlayerState()

        override fun onRepeatModeChanged(repeatMode: Int) = refreshPlayerState()
    }

    init {
        connection.connect()
        viewModelScope.launch {
            val controller = runCatching { connection.await() }.getOrNull()
            if (controller != null) {
                attachedController = controller
                controller.addListener(playerListener)
                refreshPlayerState()
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(300)
                val controller = attachedController
                if (controller != null && controller.isPlaying) {
                    _player.update { state ->
                        state.copy(
                            positionMs = controller.currentPosition.coerceAtLeast(0L),
                            durationMs = controller.duration.takeIf { it > 0 } ?: state.durationMs,
                        )
                    }
                }
            }
        }
        loadHome()
    }

    // ---------------------------------------------------------------- Home

    fun loadHome(force: Boolean = false) {
        val current = _home.value
        if (!force && (current.loading || current.sections.isNotEmpty())) return
        _home.value = HomeUiState(loading = true, sections = current.sections, error = null)
        viewModelScope.launch {
            runCatching { repository.homeSections() }
                .onSuccess { sections ->
                    _home.value = HomeUiState(loading = false, sections = sections, error = null)
                }
                .onFailure { error ->
                    _home.value = HomeUiState(
                        loading = false,
                        sections = emptyList(),
                        error = error.message ?: "Could not load music right now.",
                    )
                }
        }
    }

    // ---------------------------------------------------------------- Search

    fun onSearchQueryChange(query: String) {
        _search.update { it.copy(query = query) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _search.value = SearchUiState(query = query)
            return
        }
        searchJob = viewModelScope.launch {
            delay(350)
            runSearch(trimmed)
        }
    }

    fun submitSearch(query: String = _search.value.query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        _search.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(trimmed) }
    }

    fun retrySearch() {
        val query = _search.value.query.trim()
        if (query.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(query) }
    }

    private suspend fun runSearch(query: String) {
        _search.update { it.copy(loading = true, error = null, hasSearched = true) }
        runCatching { repository.search(query, 30) }
            .onSuccess { results ->
                _search.update { state ->
                    if (state.query.trim() == query) state.copy(loading = false, results = results, error = null)
                    else state
                }
            }
            .onFailure { error ->
                _search.update { state ->
                    if (state.query.trim() == query) state.copy(
                        loading = false,
                        results = emptyList(),
                        error = error.message ?: "Search failed. Check your connection.",
                    ) else state
                }
            }
    }

    // ---------------------------------------------------------------- Player actions

    private fun withController(action: (MediaController) -> Unit) {
        viewModelScope.launch {
            val controller = runCatching { connection.await() }.getOrNull() ?: return@launch
            action(controller)
        }
    }

    fun playQueue(songs: List<Song>, startIndex: Int = 0) {
        if (songs.isEmpty()) return
        val distinct = songs.distinctBy { it.id }
        val requested = songs[startIndex.coerceIn(0, songs.lastIndex)]
        val safeIndex = distinct.indexOfFirst { it.id == requested.id }.coerceAtLeast(0)
        repository.register(distinct)
        withController { controller ->
            controller.setMediaItems(distinct.map { PlayerConnection.mediaItemFor(it) }, safeIndex, 0L)
            controller.prepare()
            controller.play()
            repository.addRecent(distinct[safeIndex])
            refreshPlayerState()
        }
    }

    fun togglePlayPause() = withController { controller ->
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_ENDED) controller.seekTo(0L)
            controller.play()
        }
    }

    fun next() = withController { controller -> controller.seekToNextMediaItem() }

    fun previous() = withController { controller ->
        if (controller.currentPosition > 3_000L) controller.seekTo(0L)
        else controller.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) = withController { controller ->
        controller.seekTo(positionMs.coerceAtLeast(0L))
        _player.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() = withController { controller ->
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeat() = withController { controller ->
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun jumpToQueueIndex(index: Int) = withController { controller ->
        if (index in 0 until controller.mediaItemCount) {
            controller.seekTo(index, 0L)
            controller.play()
        }
    }

    fun enqueue(song: Song, playNext: Boolean) {
        repository.register(listOf(song))
        withController { controller ->
            val item = PlayerConnection.mediaItemFor(song)
            if (controller.mediaItemCount == 0) {
                controller.setMediaItem(item)
                controller.prepare()
                controller.play()
            } else if (playNext) {
                controller.addMediaItem(controller.currentMediaItemIndex + 1, item)
            } else {
                controller.addMediaItem(item)
            }
            refreshPlayerState()
        }
    }

    private fun refreshPlayerState() {
        val controller = attachedController ?: return
        val songId = controller.currentMediaItem?.mediaId
        val queue = (0 until controller.mediaItemCount).mapNotNull { index ->
            repository.song(controller.getMediaItemAt(index).mediaId)
        }
        val fallbackDuration = (repository.song(songId)?.durationSec ?: 0) * 1_000L
        val duration = controller.duration.takeIf { it > 0 } ?: fallbackDuration
        _player.update { state ->
            state.copy(
                song = repository.song(songId),
                isPlaying = controller.isPlaying,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = duration,
                shuffle = controller.shuffleModeEnabled,
                repeat = when (controller.repeatMode) {
                    Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                    Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                    else -> RepeatMode.OFF
                },
                queue = queue,
                queueIndex = controller.currentMediaItemIndex,
            )
        }
    }

    // ---------------------------------------------------------------- Lyrics

    fun loadLyrics(song: Song) {
        lyricsJob?.cancel()
        _lyrics.value = LyricsUiState(songId = song.id, loading = true)
        lyricsJob = viewModelScope.launch {
            val fetched = runCatching { repository.lyrics(song) }.getOrNull()
            _lyrics.value = if (fetched == null || (fetched.synced.isEmpty() && fetched.plain.isNullOrBlank())) {
                LyricsUiState(songId = song.id, loading = false, error = "No lyrics found for this track")
            } else {
                LyricsUiState(
                    songId = song.id,
                    loading = false,
                    synced = fetched.synced,
                    plain = fetched.plain,
                )
            }
        }
    }

    // ---------------------------------------------------------------- Library

    fun toggleFavorite(song: Song) = repository.toggleFavorite(song)

    fun createPlaylist(name: String): com.zenovafy.app.model.Playlist = repository.createPlaylist(name)

    fun addToPlaylist(playlistId: String, song: Song) {
        repository.addToPlaylist(playlistId, song)
    }

    fun removeFromPlaylist(playlistId: String, songId: String) {
        repository.removeFromPlaylist(playlistId, songId)
    }

    fun deletePlaylist(playlistId: String) {
        repository.deletePlaylist(playlistId)
    }

    override fun onCleared() {
        searchJob?.cancel()
        lyricsJob?.cancel()
        attachedController?.removeListener(playerListener)
        connection.release()
        super.onCleared()
    }
}
