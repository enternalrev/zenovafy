package com.zenovafy.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SaavnParserTest {

    // Real encrypted_media_url returned by JioSaavn for a Hindi track.
    private val encryptedSample =
        "ID2ieOjCrwfgWvL5sXl4B1ImC5QfbsDyj4ZDyRkajGN2q4KeBCxtREh4spXbqfrBgV8FtvB9QO2H160XU/sCaBw7tS9a8Gtq"

    @Test
    fun `decrypts JioSaavn media url`() {
        assertEquals(
            "https://aac.saavncdn.com/320/4d91932291471256b3c9313360ebb834_96.mp4",
            SaavnParser.decryptMediaUrl(encryptedSample),
        )
    }

    @Test
    fun `upgrades bitrate only when track advertises 320kbps`() {
        assertEquals(
            "https://aac.saavncdn.com/320/4d91932291471256b3c9313360ebb834_320.mp4",
            SaavnParser.streamUrl(encryptedSample, has320 = true),
        )
        assertEquals(
            "https://aac.saavncdn.com/320/4d91932291471256b3c9313360ebb834_96.mp4",
            SaavnParser.streamUrl(encryptedSample, has320 = false),
        )
    }

    @Test
    fun `unescapes named decimal and hex html entities`() {
        assertEquals(
            "Tu Mil Jaaye (From \"KING\") & More '90s",
            SaavnParser.unescapeHtml("Tu Mil Jaaye (From &quot;KING&quot;) &amp; More &#39;90s"),
        )
        assertEquals("It’s fine", SaavnParser.unescapeHtml("It&rsquo;s fine"))
        assertEquals("A\u00A0B", SaavnParser.unescapeHtml("A&nbsp;B"))
        assertEquals("Music \uD83C\uDFB5", SaavnParser.unescapeHtml("Music &#x1F3B5;"))
        assertEquals("Plain text", SaavnParser.unescapeHtml("Plain text"))
        assertEquals("&unknown; stays", SaavnParser.unescapeHtml("&unknown; stays"))
    }

    @Test
    fun `upgrades artwork resolution`() {
        assertEquals(
            "https://c.saavncdn.com/320/Cover-500x500.jpg",
            SaavnParser.highResImage("https://c.saavncdn.com/320/Cover-150x150.jpg"),
        )
        assertEquals(
            "https://c.saavncdn.com/320/Cover-500x500.jpg",
            SaavnParser.highResImage("https://c.saavncdn.com/320/Cover-50x50.jpg"),
        )
        assertEquals("", SaavnParser.highResImage(""))
    }

    @Test
    fun `parses search results with metadata and skips malformed rows`() {
        val body = """
            {
              "results": [
                {
                  "id": "QcfFd62t",
                  "title": "Tu Mil Jaaye (From &quot;KING&quot;)",
                  "subtitle": "Tu Mil Jaaye (From &quot;KING&quot;) - Shreyas Puranik",
                  "image": "https://c.saavncdn.com/320/Tu-Mil-Jaaye-Hindi-2026-150x150.jpg",
                  "language": "hindi",
                  "year": "2026",
                  "more_info": {
                    "album": "KING",
                    "duration": "214",
                    "encrypted_media_url": "$encryptedSample",
                    "320kbps": "true",
                    "artistMap": {
                      "primary_artists": [
                        {"name": "Shreyas Puranik"},
                        {"name": "Arijit Singh"}
                      ]
                    }
                  }
                },
                {
                  "id": "no-media",
                  "title": "Broken",
                  "more_info": {"encrypted_media_url": ""}
                },
                {
                  "id": "norun",
                  "title": "No more_info"
                },
                {
                  "id": "second01",
                  "title": "Second Track",
                  "subtitle": "Second Track - Some Artist",
                  "image": "",
                  "language": "english",
                  "year": 2024,
                  "more_info": {
                    "album": "",
                    "duration": 180,
                    "encrypted_media_url": "$encryptedSample",
                    "320kbps": false,
                    "artistMap": {"primary_artists": []}
                  }
                }
              ]
            }
        """.trimIndent()

        val songs = SaavnParser.parseSearch(body)

        assertEquals(2, songs.size)

        val first = songs[0]
        assertEquals("QcfFd62t", first.id)
        assertEquals("Tu Mil Jaaye (From \"KING\")", first.title)
        assertEquals("Shreyas Puranik, Arijit Singh", first.artist)
        assertEquals("KING", first.album)
        assertEquals(
            "https://c.saavncdn.com/320/Tu-Mil-Jaaye-Hindi-2026-500x500.jpg",
            first.imageUrl,
        )
        assertEquals(214, first.durationSec)
        assertEquals("hindi", first.language)
        assertEquals("2026", first.year)
        assertTrue(first.has320)
        assertEquals(encryptedSample, first.encryptedMediaUrl)

        val second = songs[1]
        assertEquals("second01", second.id)
        assertEquals("Some Artist", second.artist)
        assertEquals("Single", second.album)
        assertEquals(180, second.durationSec)
        assertEquals("2024", second.year)
        assertFalse(second.has320)
    }

    @Test
    fun `returns empty list for invalid or empty payloads`() {
        assertTrue(SaavnParser.parseSearch("not json").isEmpty())
        assertTrue(SaavnParser.parseSearch("{}").isEmpty())
        assertTrue(SaavnParser.parseSearch("""{"results": []}""").isEmpty())
    }
}
