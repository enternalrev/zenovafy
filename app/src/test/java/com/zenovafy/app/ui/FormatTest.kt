package com.zenovafy.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {

    @Test
    fun `formats durations under an hour`() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("0:05", formatDuration(5))
        assertEquals("3:34", formatDuration(214))
        assertEquals("59:59", formatDuration(3599))
    }

    @Test
    fun `formats durations over an hour and clamps negatives`() {
        assertEquals("1:00:00", formatDuration(3600))
        assertEquals("1:02:03", formatDuration(3723))
        assertEquals("0:00", formatDuration(-10))
    }

    @Test
    fun `formats millisecond playback positions`() {
        assertEquals("0:00", formatMillis(0L))
        assertEquals("0:00", formatMillis(999L))
        assertEquals("1:01", formatMillis(61_000L))
        assertEquals("1:00:05", formatMillis(3_605_000L))
    }

    @Test
    fun `greets according to time of day`() {
        assertEquals("Good morning", greetingForHour(5))
        assertEquals("Good morning", greetingForHour(11))
        assertEquals("Good afternoon", greetingForHour(12))
        assertEquals("Good afternoon", greetingForHour(16))
        assertEquals("Good evening", greetingForHour(17))
        assertEquals("Good evening", greetingForHour(21))
        assertEquals("Late night vibes", greetingForHour(22))
        assertEquals("Late night vibes", greetingForHour(2))
    }
}
