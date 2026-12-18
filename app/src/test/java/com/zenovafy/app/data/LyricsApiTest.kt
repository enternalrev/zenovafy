package com.zenovafy.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsApiTest {

    @Test
    fun `clean title strips parenthetical and bracketed suffixes`() {
        assertEquals(
            "Tu Mil Jaaye",
            LyricsApi.cleanTitle("Tu Mil Jaaye (From \"KING\")"),
        )
        assertEquals(
            "Kesariya",
            LyricsApi.cleanTitle("Kesariya [Remastered] (Bonus Track)"),
        )
        assertEquals(
            "Tum Hi Ho",
            LyricsApi.cleanTitle("  Tum   Hi   Ho  "),
        )
        assertEquals("Lo-Fi Mix", LyricsApi.cleanTitle("Lo-Fi Mix"))
    }

    @Test
    fun `clean title falls back when everything is bracketed`() {
        assertEquals("(Intro)", LyricsApi.cleanTitle("(Intro)"))
    }

    @Test
    fun `primary artist takes the first credited name`() {
        assertEquals("Arijit Singh", LyricsApi.primaryArtist("Arijit Singh, Pritam"))
        assertEquals("Diljit Dosanjh", LyricsApi.primaryArtist("Diljit Dosanjh & Badshah"))
        assertEquals("Shreyas Puranik", LyricsApi.primaryArtist("Shreyas Puranik \u00b7 Arijit Singh"))
        assertEquals("Solo Artist", LyricsApi.primaryArtist("  Solo Artist  "))
    }
}
