package com.zenovafy.app.data

import com.zenovafy.app.model.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {

    @Test
    fun `parses synced lines with mixed timestamp precision and offset`() {
        val lrc = """
            [ar:Test Artist]
            [ti:Test Song]
            [offset:500]
            [00:10.00]First line
            [00:12.345]Second line
            [00:20.5]Third line
            [00:25.25]Fourth line
        """.trimIndent()

        val lines = LrcParser.parse(lrc)

        assertEquals(
            listOf(
                LyricLine(10_500L, "First line"),
                LyricLine(12_845L, "Second line"),
                LyricLine(21_000L, "Third line"),
                LyricLine(25_750L, "Fourth line"),
            ),
            lines,
        )
    }

    @Test
    fun `expands repeated timestamps and sorts by time`() {
        val lrc = """
            [00:20.00]Chorus
            [00:05.00][00:25.00]Tagged echo
            [00:10.00]Verse
        """.trimIndent()

        val lines = LrcParser.parse(lrc)

        assertEquals(
            listOf(
                LyricLine(5_000L, "Tagged echo"),
                LyricLine(10_000L, "Verse"),
                LyricLine(20_000L, "Chorus"),
                LyricLine(25_000L, "Tagged echo"),
            ),
            lines,
        )
    }

    @Test
    fun `ignores metadata blank and contentless lines`() {
        val lrc = """
            [ar:Someone]
            [by:Someone else]

            [00:01.00]
            [00:02.00]Kept
            plain text without timestamps
        """.trimIndent()

        assertEquals(listOf(LyricLine(2_000L, "Kept")), LrcParser.parse(lrc))
    }

    @Test
    fun `handles empty or null input`() {
        assertTrue(LrcParser.parse(null).isEmpty())
        assertTrue(LrcParser.parse("").isEmpty())
        assertTrue(LrcParser.parse("   \n  ").isEmpty())
    }

    @Test
    fun `active index tracks playback position`() {
        val lines = listOf(
            LyricLine(5_000L, "one"),
            LyricLine(10_000L, "two"),
            LyricLine(15_000L, "three"),
        )

        assertEquals(-1, LrcParser.activeIndex(lines, 0L))
        assertEquals(-1, LrcParser.activeIndex(lines, 4_999L))
        assertEquals(0, LrcParser.activeIndex(lines, 5_000L))
        assertEquals(0, LrcParser.activeIndex(lines, 9_999L))
        assertEquals(1, LrcParser.activeIndex(lines, 10_000L))
        assertEquals(2, LrcParser.activeIndex(lines, 99_000L))
        assertEquals(-1, LrcParser.activeIndex(emptyList(), 1_000L))
    }

    @Test
    fun `plain lines are trimmed and drop blanks`() {
        assertEquals(
            listOf("Line one", "Line two", "Line three"),
            LrcParser.plainLines("\n Line one \n\nLine two\n   \nLine three\n"),
        )
        assertTrue(LrcParser.plainLines(null).isEmpty())
    }
}
