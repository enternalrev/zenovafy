package com.zenovafy.app.data

import com.zenovafy.app.model.Song
import org.json.JSONObject
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.DESKeySpec

/**
 * Pure Kotlin parsing helpers for the JioSaavn catalog API.
 *
 * JioSaavn returns `encrypted_media_url` values encrypted with DES/ECB/PKCS5 and the
 * well-known shared key. Decrypting yields a 96 kbps MP4 audio URL; for tracks flagged
 * `320kbps` the same path serves a 320 kbps rendition when `_96.mp4` is swapped for
 * `_320.mp4`. Everything here is Android-free so it can be covered by JVM unit tests.
 */
object SaavnParser {

    private val DES_KEY = "38346591".toByteArray(Charsets.US_ASCII)

    private val ENTITY_REGEX = Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z]+);")

    private val NAMED_ENTITIES = mapOf(
        "quot" to "\"",
        "apos" to "'",
        "amp" to "&",
        "lt" to "<",
        "gt" to ">",
        "nbsp" to " ",
        "ndash" to "\u2013",
        "mdash" to "\u2014",
        "hellip" to "\u2026",
        "lsquo" to "\u2018",
        "rsquo" to "\u2019",
        "ldquo" to "\u201C",
        "rdquo" to "\u201D",
    )

    /** Decode HTML entities that JioSaavn embeds in titles, albums and artist names. */
    fun unescapeHtml(input: String): String {
        if (input.indexOf('&') < 0) return input
        return ENTITY_REGEX.replace(input) { match ->
            val code = match.groupValues[1]
            when {
                code.startsWith("#x", ignoreCase = true) ->
                    code.substring(2).toIntOrNull(16)?.let { safeCodePoint(it) } ?: match.value
                code.startsWith("#") ->
                    code.substring(1).toIntOrNull()?.let { safeCodePoint(it) } ?: match.value
                else -> NAMED_ENTITIES[code.lowercase()] ?: match.value
            }
        }
    }

    private fun safeCodePoint(cp: Int): String =
        try {
            String(Character.toChars(cp))
        } catch (e: IllegalArgumentException) {
            ""
        }

    /** Upgrades the tiny 150x150 cover URLs to 500x500 artwork. */
    fun highResImage(url: String): String {
        if (url.isBlank()) return url
        return url.replace("150x150", "500x500").replace("50x50", "500x500")
    }

    /** Decrypts a JioSaavn `encrypted_media_url` into a plain HTTPS media URL. */
    fun decryptMediaUrl(encrypted: String): String {
        val keySpec = DESKeySpec(DES_KEY)
        val key = SecretKeyFactory.getInstance("DES").generateSecret(keySpec)
        val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, key)
        val decoded = java.util.Base64.getDecoder().decode(encrypted.trim())
        return String(cipher.doFinal(decoded), Charsets.UTF_8).trim()
    }

    /** Full playable URL, preferring 320 kbps when the track advertises it. */
    fun streamUrl(encrypted: String, has320: Boolean): String {
        val decrypted = decryptMediaUrl(encrypted)
        return if (has320 && decrypted.contains("_96.mp4")) decrypted.replace("_96.mp4", "_320.mp4") else decrypted
    }

    fun streamUrl(song: Song): String = streamUrl(song.encryptedMediaUrl, song.has320)

    /** Parses a `search.getResults` payload into [Song]s, skipping malformed rows. */
    fun parseSearch(body: String): List<Song> {
        val root = try {
            JSONObject(body)
        } catch (e: Exception) {
            return emptyList()
        }
        val results = root.optJSONArray("results") ?: return emptyList()
        val songs = ArrayList<Song>(results.length())
        for (i in 0 until results.length()) {
            val row = results.optJSONObject(i) ?: continue
            val info = row.optJSONObject("more_info") ?: continue
            val id = row.optString("id").trim()
            val encrypted = info.optString("encrypted_media_url").trim()
            if (id.isEmpty() || encrypted.isEmpty()) continue
            val title = unescapeHtml(row.optString("title")).trim()
            if (title.isEmpty()) continue

            val subtitle = unescapeHtml(row.optString("subtitle")).trim()
            val artist = collectPrimaryArtists(info).ifEmpty {
                subtitle.substringAfter(" - ", "").trim().ifEmpty { subtitle.trim() }.ifEmpty { "Unknown artist" }
            }
            val album = unescapeHtml(info.optString("album")).trim().ifEmpty { "Single" }
            val image = highResImage(row.optString("image").trim())
            val duration = info.optString("duration").toIntOrNull() ?: info.optInt("duration", 0)
            val has320 = info.optBoolean("320kbps", false) || info.optString("320kbps").equals("true", true)

            songs.add(
                Song(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    imageUrl = image,
                    durationSec = duration,
                    language = row.optString("language").trim(),
                    year = row.optString("year").trim(),
                    encryptedMediaUrl = encrypted,
                    has320 = has320,
                )
            )
        }
        return songs
    }

    private fun collectPrimaryArtists(info: JSONObject): String {
        val map = info.optJSONObject("artistMap") ?: return ""
        val primary = map.optJSONArray("primary_artists") ?: return ""
        val names = LinkedHashSet<String>()
        for (i in 0 until primary.length()) {
            val name = primary.optJSONObject(i)?.optString("name")?.let { unescapeHtml(it).trim() }
            if (!name.isNullOrEmpty()) names.add(name)
        }
        return names.joinToString(", ")
    }
}
