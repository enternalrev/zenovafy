package com.zenovafy.app.ui

import java.util.Calendar
import java.util.Locale

/** Formats a song length in seconds as `m:ss` (or `h:mm:ss` for long mixes). */
fun formatDuration(seconds: Int): String {
    val total = seconds.coerceAtLeast(0)
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val secs = total % 60
    return if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    else String.format(Locale.US, "%d:%02d", minutes, secs)
}

/** Formats a playback position in milliseconds as `m:ss`. */
fun formatMillis(ms: Long): String = formatDuration((ms / 1000L).toInt())

/** Time-of-day greeting for the Home header. */
fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Late night vibes"
}

fun currentGreeting(): String = greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
