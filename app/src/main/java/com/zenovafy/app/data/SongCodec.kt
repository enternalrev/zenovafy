package com.zenovafy.app.data

import com.zenovafy.app.model.Playlist
import com.zenovafy.app.model.Song
import org.json.JSONArray
import org.json.JSONObject

/** JSON codecs for locally persisted favorites, recents and playlists. */
object SongCodec {

    fun toJson(song: Song): JSONObject = JSONObject().apply {
        put("id", song.id)
        put("title", song.title)
        put("artist", song.artist)
        put("album", song.album)
        put("imageUrl", song.imageUrl)
        put("durationSec", song.durationSec)
        put("language", song.language)
        put("year", song.year)
        put("encryptedMediaUrl", song.encryptedMediaUrl)
        put("has320", song.has320)
    }

    fun fromJson(obj: JSONObject?): Song? {
        if (obj == null) return null
        val id = obj.optString("id").trim()
        val encrypted = obj.optString("encryptedMediaUrl").trim()
        if (id.isEmpty()) return null
        return Song(
            id = id,
            title = obj.optString("title"),
            artist = obj.optString("artist"),
            album = obj.optString("album"),
            imageUrl = obj.optString("imageUrl"),
            durationSec = obj.optInt("durationSec", 0),
            language = obj.optString("language"),
            year = obj.optString("year"),
            encryptedMediaUrl = encrypted,
            has320 = obj.optBoolean("has320", false),
        )
    }

    fun songsToJson(songs: List<Song>): String = JSONArray().apply {
        songs.forEach { put(toJson(it)) }
    }.toString()

    fun songsFromJson(raw: String?): List<Song> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { fromJson(array.optJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun playlistsToJson(playlists: List<Playlist>): String = JSONArray().apply {
        playlists.forEach { playlist ->
            put(JSONObject().apply {
                put("id", playlist.id)
                put("name", playlist.name)
                put("createdAt", playlist.createdAt)
                put("songs", JSONArray().apply { playlist.songs.forEach { put(toJson(it)) } })
            })
        }
    }.toString()

    fun playlistsFromJson(raw: String?): List<Playlist> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                if (id.isEmpty() || name.isEmpty()) return@mapNotNull null
                val songsArray = obj.optJSONArray("songs")
                val songs = ArrayList<Song>()
                if (songsArray != null) {
                    for (i in 0 until songsArray.length()) {
                        songs.add(fromJson(songsArray.optJSONObject(i)) ?: continue)
                    }
                }
                Playlist(
                    id = id,
                    name = name,
                    songs = songs,
                    createdAt = obj.optLong("createdAt", 0L),
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
