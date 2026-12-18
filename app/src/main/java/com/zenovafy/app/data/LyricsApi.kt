package com.zenovafy.app.data

import com.zenovafy.app.model.Lyrics
import com.zenovafy.app.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lyrics provider backed by LRCLIB (open, free, community-maintained lyrics database).
 * Returns time-synced lyrics when available, with plain-text lyrics as a fallback.
 */
class LyricsApi(private val client: OkHttpClient) {

    suspend fun fetch(song: Song): Lyrics? = withContext(Dispatchers.IO) {
        val title = cleanTitle(song.title)
        val artist = primaryArtist(song.artist)
        searchLrclib(title, artist)
            ?: searchLrclib(title, null)
            ?: searchLrclib("$title $artist", null)
    }

    private fun searchLrclib(trackName: String, artistName: String?): Lyrics? {
        val urlBuilder = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
            .addQueryParameter("track_name", trackName)
        if (artistName != null) urlBuilder.addQueryParameter("artist_name", artistName)
        urlBuilder.addQueryParameter("limit", "8")
        val request = Request.Builder()
            .url(urlBuilder.build())
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string().orEmpty()
                parseResults(body)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun parseResults(body: String): Lyrics? {
        val array: JSONArray = try {
            JSONArray(body)
        } catch (e: Exception) {
            return null
        }
        var plainFallback: String? = null
        for (i in 0 until array.length()) {
            val row: JSONObject = array.optJSONObject(i) ?: continue
            val syncedRaw = row.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
            val plainRaw = row.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
            if (syncedRaw != null) {
                val synced = LrcParser.parse(syncedRaw)
                if (synced.isNotEmpty()) {
                    return Lyrics(synced = synced, plain = plainRaw)
                }
            }
            if (plainFallback == null && plainRaw != null) {
                plainFallback = plainRaw
            }
        }
        return plainFallback?.let { Lyrics(synced = emptyList(), plain = it) }
    }

    companion object {
        const val USER_AGENT = "Zenovafy/1.0 (https://github.com/enternalrev/zenovafy)"

        private val BRACKETS = Regex("""[\(\[][^)\]]*[\)\]]""")

        fun cleanTitle(title: String): String {
            val cleaned = title.replace(BRACKETS, " ").replace(Regex("""\s+"""), " ").trim()
            return cleaned.ifBlank { title.trim() }
        }

        fun primaryArtist(artist: String): String =
            artist.substringBefore(",").substringBefore("&").substringBefore("·").trim()
    }
}
