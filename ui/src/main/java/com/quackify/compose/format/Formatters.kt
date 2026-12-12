package com.quackify.compose.format

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.quackify.compose.R

import java.text.NumberFormat
import java.util.Locale
import com.quackify.backend.core.util.runSuspendCatching

fun formatDuration(ms: Long): String {
    val seconds = ms / 1000
    if (seconds <= 0L) return ""
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return when {
        hours > 0L -> "$hours hr $minutes min"
        minutes > 0L -> "$minutes min"
        else -> "$seconds sec"
    }
}

fun formatCollectionDuration(ms: Long, isEstimate: Boolean = false): String {
    if (ms <= 0L) return ""
    val rounded = ms - ms % 60_000L
    val text = formatDuration(rounded)
    if (text.isBlank()) return ""
    return if (isEstimate) "about $text" else text
}

/** Locale-aware variant of [formatCollectionDuration] for screens that have a [Context]. */
fun formatCollectionDuration(context: Context, ms: Long, isEstimate: Boolean = false): String {
    if (ms <= 0L) return ""
    val totalMinutes = (ms / 60_000L).toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val text = when {
        hours > 0 -> context.getString(R.string.duration_hours_minutes, hours, minutes)
        minutes > 0 -> context.getString(R.string.duration_minutes, minutes)
        else -> return ""
    }
    return if (isEstimate) context.getString(R.string.duration_about, text) else text
}

private val SONG_COUNT = Regex("""^(\d+) songs?$""")
private val SAVE_COUNT = Regex("""^([\d,.]+) saves?$""")

/** The backend builds "50 songs" / "1,234 saves" in English; render them in the app locale. */
fun localizeCollectionCount(context: Context, raw: String): String {
    SONG_COUNT.find(raw)?.let {
        val n = it.groupValues[1].toInt()
        return context.resources.getQuantityString(R.plurals.song_count, n, n)
    }
    SAVE_COUNT.find(raw)?.let {
        val n = it.groupValues[1].replace(Regex("[,.]"), "").toLongOrNull() ?: return raw
        val shown = NumberFormat.getIntegerInstance().format(n)
        return context.resources.getQuantityString(R.plurals.save_count, if (n == 1L) 1 else 2, shown)
    }
    return raw
}

fun formatTrackLength(ms: Long): String {
    if (ms <= 0L) return ""
    val seconds = ms / 1000
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return if (hours > 0L) "%d:%02d:%02d".format(hours, minutes, seconds % 60)
    else "%d:%02d".format(minutes, seconds % 60)
}

fun formatExactCount(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).format(value)

fun formatCount(value: Long): String = when {
    value >= 1_000_000_000L -> "%.1fB".format(value / 1_000_000_000.0)
    value >= 1_000_000L -> "%.1fM".format(value / 1_000_000.0)
    value >= 1_000L -> "%.1fK".format(value / 1_000.0)
    else -> value.toString()
}

fun parseHexColor(hex: String?): Color? {
    if (hex == null || hex.length != 7 || hex[0] != '#') return null
    return runSuspendCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
}
