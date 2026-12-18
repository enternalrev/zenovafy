package com.zenovafy.app.data

import android.content.Context
import com.zenovafy.app.model.HomeSection
import com.zenovafy.app.model.Lyrics
import com.zenovafy.app.model.Playlist
import com.zenovafy.app.model.Song
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Single source of truth for catalog access, the local library (favorites,
 * playlists, recents) and lyrics. Keeps an in-memory song registry so the player
 * can resolve media ids back to full [Song] objects, including after restarts.
 */
class MusicRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("zenovafy_store", Context.MODE_PRIVATE)

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val saavn = SaavnApi(okHttp)
    private val lyricsApi = LyricsApi(okHttp)

    private val songs = ConcurrentHashMap<String, Song>()
    private val searchCache = ConcurrentHashMap<String, List<Song>>()
    private val lyricsCache = ConcurrentHashMap<String, Lyrics>()

    private val _favorites = MutableStateFlow<List<Song>>(emptyList())
    val favorites: StateFlow<List<Song>> = _favorites.asStateFlow()

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _recents = MutableStateFlow<List<Song>>(emptyList())
    val recents: StateFlow<List<Song>> = _recents.asStateFlow()

    init {
        val storedFavorites = SongCodec.songsFromJson(prefs.getString(KEY_FAVORITES, null))
        val storedRecents = SongCodec.songsFromJson(prefs.getString(KEY_RECENTS, null))
        val storedPlaylists = SongCodec.playlistsFromJson(prefs.getString(KEY_PLAYLISTS, null))
        storedFavorites.forEach { songs[it.id] = it }
        storedRecents.forEach { songs[it.id] = it }
        storedPlaylists.forEach { pl -> pl.songs.forEach { songs[it.id] = it } }
        _favorites.value = storedFavorites
        _recents.value = storedRecents
        _playlists.value = storedPlaylists
    }

    fun song(id: String?): Song? = if (id == null) null else songs[id]

    fun register(list: List<Song>) {
        list.forEach { songs[it.id] = it }
    }

    // ---------------------------------------------------------------- Catalog

    suspend fun search(query: String, limit: Int = 30): List<Song> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val key = "${trimmed.lowercase()}|$limit"
        searchCache[key]?.let {
            register(it)
            return it
        }
        val result = saavn.search(trimmed, limit)
        register(result)
        searchCache[key] = result
        return result
    }

    suspend fun homeSections(): List<HomeSection> = coroutineScope {
        val specs = HOME_SPECS
        val results = specs.map { spec ->
            async {
                val songsForSection = runCatching { search(spec.query, 12) }.getOrDefault(emptyList())
                HomeSection(id = spec.id, title = spec.title, subtitle = spec.subtitle, songs = songsForSection)
            }
        }.awaitAll()
        val nonEmpty = results.filter { it.songs.isNotEmpty() }
        if (nonEmpty.isEmpty()) {
            // Surface the first real failure instead of returning silent emptiness.
            throw IllegalStateException("Could not load music right now. Check your connection and try again.")
        }
        nonEmpty
    }

    // ---------------------------------------------------------------- Lyrics

    suspend fun lyrics(song: Song): Lyrics? {
        lyricsCache[song.id]?.let { return it }
        val fetched = lyricsApi.fetch(song)
        if (fetched != null) lyricsCache[song.id] = fetched
        return fetched
    }

    // ---------------------------------------------------------------- Library

    fun toggleFavorite(song: Song) {
        val current = _favorites.value
        val next = if (current.any { it.id == song.id }) {
            current.filterNot { it.id == song.id }
        } else {
            listOf(song) + current
        }
        _favorites.value = next
        prefs.edit().putString(KEY_FAVORITES, SongCodec.songsToJson(next)).apply()
    }

    fun isFavorite(songId: String): Boolean = _favorites.value.any { it.id == songId }

    fun addRecent(song: Song) {
        val current = _recents.value
        val next = (listOf(song) + current.filterNot { it.id == song.id }).take(MAX_RECENTS)
        _recents.value = next
        prefs.edit().putString(KEY_RECENTS, SongCodec.songsToJson(next)).apply()
    }

    fun createPlaylist(name: String): Playlist {
        val playlist = Playlist(
            id = "pl_${System.currentTimeMillis()}",
            name = name.trim().ifEmpty { "New playlist" },
            songs = emptyList(),
            createdAt = System.currentTimeMillis(),
        )
        val next = _playlists.value + playlist
        _playlists.value = next
        persistPlaylists(next)
        return playlist
    }

    fun deletePlaylist(playlistId: String) {
        val next = _playlists.value.filterNot { it.id == playlistId }
        _playlists.value = next
        persistPlaylists(next)
    }

    fun addToPlaylist(playlistId: String, song: Song) {
        val next = _playlists.value.map { playlist ->
            if (playlist.id != playlistId || playlist.songs.any { it.id == song.id }) playlist
            else playlist.copy(songs = playlist.songs + song)
        }
        _playlists.value = next
        persistPlaylists(next)
    }

    fun removeFromPlaylist(playlistId: String, songId: String) {
        val next = _playlists.value.map { playlist ->
            if (playlist.id != playlistId) playlist
            else playlist.copy(songs = playlist.songs.filterNot { it.id == songId })
        }
        _playlists.value = next
        persistPlaylists(next)
    }

    fun playlist(playlistId: String): Playlist? = _playlists.value.firstOrNull { it.id == playlistId }

    private fun persistPlaylists(list: List<Playlist>) {
        prefs.edit().putString(KEY_PLAYLISTS, SongCodec.playlistsToJson(list)).apply()
    }

    data class HomeSpec(val id: String, val title: String, val subtitle: String, val query: String)

    companion object {
        private const val KEY_FAVORITES = "favorites_v1"
        private const val KEY_PLAYLISTS = "playlists_v1"
        private const val KEY_RECENTS = "recents_v1"
        private const val MAX_RECENTS = 30

        val HOME_SPECS = listOf(
            HomeSpec("made_for_you", "Made for You", "Fresh picks to start the day", "arijit singh hits"),
            HomeSpec("trending", "Trending Now", "Hot right now on Zenovafy", "trending 2026 hits"),
            HomeSpec("bollywood", "Bollywood Goes Big", "Latest Hindi chartbusters", "new hindi songs 2026"),
            HomeSpec("global", "Global Charts", "Pop, hip-hop & more", "top english hits 2026"),
            HomeSpec("punjabi", "Punjabi Party", "Bhangra & beyond", "punjabi hits"),
            HomeSpec("lofi", "Lo-Fi & Chill", "Late-night study loops", "lofi chill"),
        )
    }
}
