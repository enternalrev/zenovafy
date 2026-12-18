package com.zenovafy.app.data

import com.zenovafy.app.model.LyricLine

/**
 * Parser for the LRC synced-lyrics format served by LRCLIB.
 *
 * Handles multiple timestamps per line (`[00:12.34][00:15.00] text`), 1-3 digit
 * fractional seconds, metadata tags (`[ar:...]`) and the optional `[offset:..]` tag.
 */
object LrcParser {

    private val LINE_REGEX = Regex("""^((?:\[[^\]]+\])+)\s*(.*)$""")
    private val TIME_TAG = Regex("""\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?]""")
    private val OFFSET_TAG = Regex("""^\[offset:\s*([+-]?\d+)]$""", RegexOption.IGNORE_CASE)

    fun parse(text: String?): List<LyricLine> {
        if (text.isNullOrBlank()) return emptyList()
        val lines = ArrayList<LyricLine>()
        var offsetMs = 0L
        for (raw in text.lines()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val offset = OFFSET_TAG.matchEntire(line)
            if (offset != null) {
                offsetMs = offset.groupValues[1].toLongOrNull() ?: 0L
                continue
            }
            val match = LINE_REGEX.matchEntire(line) ?: continue
            val tags = match.groupValues[1]
            val content = match.groupValues[2].trim()
            if (content.isEmpty()) continue
            val times = TIME_TAG.findAll(tags).mapNotNull { tag ->
                val minutes = tag.groupValues[1].toLongOrNull() ?: return@mapNotNull null
                val seconds = tag.groupValues[2].toLongOrNull() ?: return@mapNotNull null
                val fraction = tag.groupValues[3]
                val millis = when {
                    fraction.isEmpty() -> 0L
                    fraction.length == 1 -> fraction.toLong() * 100L
                    fraction.length == 2 -> fraction.toLong() * 10L
                    else -> fraction.take(3).toLong()
                }
                minutes * 60_000L + seconds * 1_000L + millis
            }.toList()
            if (times.isEmpty()) continue
            for (time in times) {
                lines.add(LyricLine(timeMs = (time + offsetMs).coerceAtLeast(0L), text = content))
            }
        }
        lines.sortBy { it.timeMs }
        return lines
    }

    /** Splits plain (unsynced) lyrics into trimmed, non-empty lines. */
    fun plainLines(text: String?): List<String> =
        text?.lines()?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

    /** Index of the line active at [positionMs], or -1 before the first line. */
    fun activeIndex(lines: List<LyricLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var result = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) result = i else break
        }
        return result
    }
}
