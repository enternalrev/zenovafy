package com.zenovafy.app.data

import com.zenovafy.app.model.Playlist
import com.zenovafy.app.model.Song
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SongCodecTest {

    private fun song(id: String, title: String) = Song(
        id = id,
        title = title,
        artist = "Artist $id",
        album = "Album",
        imageUrl = "https://example.com/$id.jpg",
        durationSec = 201,
        language = "hindi",
        year = "2026",
        encryptedMediaUrl = "enc-$id",
        has320 = true,
    )

    @Test
    fun `song round trips through json`() {
        val original = song("s1", "Song One")
        val restored = SongCodec.fromJson(SongCodec.toJson(original))
        assertEquals(original, restored)
    }

    @Test
    fun `rejects songs without id`() {
        assertNull(SongCodec.fromJson(null))
        assertNull(SongCodec.fromJson(JSONObject().put("title", "No id")))
    }

    @Test
    fun `song list round trips and tolerates bad input`() {
        val songs = listOf(song("s1", "One"), song("s2", "Two"))
        assertEquals(songs, SongCodec.songsFromJson(SongCodec.songsToJson(songs)))
        assertTrue(SongCodec.songsFromJson(null).isEmpty())
        assertTrue(SongCodec.songsFromJson("not json").isEmpty())
        assertTrue(SongCodec.songsFromJson("{}").isEmpty())
    }

    @Test
    fun `playlist round trips through json`() {
        val playlists = listOf(
            Playlist(
                id = "pl_1",
                name = "Road trip",
                songs = listOf(song("s1", "One")),
                createdAt = 1_700_000_000_000L,
            ),
            Playlist(id = "pl_2", name = "Empty", songs = emptyList(), createdAt = 42L),
        )

        val restored = SongCodec.playlistsFromJson(SongCodec.playlistsToJson(playlists))

        assertEquals(playlists, restored)
    }

    @Test
    fun `playlist codec skips invalid rows and bad input`() {
        val raw = """
            [
              {"id": "", "name": "No id", "songs": []},
              {"id": "pl_ok", "name": "Kept", "songs": [{"id": "s1", "title": "One"}, {"title": "bad"}], "createdAt": 7},
              {"id": "pl_noname", "name": "   "}
            ]
        """.trimIndent()

        val restored = SongCodec.playlistsFromJson(raw)

        assertEquals(1, restored.size)
        assertEquals("pl_ok", restored[0].id)
        assertEquals(listOf("s1"), restored[0].songs.map { it.id })
        assertTrue(SongCodec.playlistsFromJson(null).isEmpty())
        assertTrue(SongCodec.playlistsFromJson("garbage").isEmpty())
    }
}
