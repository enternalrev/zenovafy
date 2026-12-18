package com.zenovafy.app.model

/** A playable track resolved from JioSaavn search results. */
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val imageUrl: String,
    val durationSec: Int,
    val language: String,
    val year: String,
    val encryptedMediaUrl: String,
    val has320: Boolean,
)

/** A named row of songs on the Home feed. */
data class HomeSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val songs: List<Song>,
)

/** A user-curated playlist stored locally on device. */
data class Playlist(
    val id: String,
    val name: String,
    val songs: List<Song> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)

/** A single timed lyric line (LRC format). */
data class LyricLine(
    val timeMs: Long,
    val text: String,
)

/** Fetched lyrics: synced lines when available, plus optional plain text. */
data class Lyrics(
    val synced: List<LyricLine> = emptyList(),
    val plain: String? = null,
)

enum class RepeatMode { OFF, ALL, ONE }
