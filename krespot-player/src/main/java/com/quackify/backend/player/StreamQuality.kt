package com.quackify.backend.player

import android.content.Context
import android.net.ConnectivityManager
import com.quackify.backend.core.store.AppPrefs

/** What the listener asked for on one kind of network. Automatic follows the connection. */
enum class StreamQuality {
    AUTOMATIC,
    NORMAL,
    HIGH;

    companion object {
        const val STORE = "quackify.client"
        const val PREF_WIFI = "streamQualityWifi"
        const val PREF_MOBILE = "streamQualityMobile"

        fun fromPref(value: Int): StreamQuality = entries.getOrElse(value) { AUTOMATIC }

        fun forNetwork(context: Context): StreamQuality {
            val metered = (context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager)
                ?.isActiveNetworkMetered == true
            val key = if (metered) PREF_MOBILE else PREF_WIFI
            return fromPref(AppPrefs.getInt(context, STORE, key, AUTOMATIC.ordinal))
        }
    }
}

private const val NORMAL_BITRATE = 128_000

/**
 * Orders files best-first for the requested quality. Free accounts stream the
 * free tier whatever was asked, and every file stays in the list so a missing
 * rendition falls back to the nearest one instead of failing.
 */
internal fun <T> rankByQuality(
    files: List<T>,
    bitrateOf: (T) -> Int,
    premium: Boolean,
    quality: StreamQuality,
    metered: Boolean,
    freeBitrate: Int,
): List<T> {
    if (!premium) return files.sortedBy { kotlin.math.abs(bitrateOf(it) - freeBitrate) }
    val effective = when (quality) {
        StreamQuality.AUTOMATIC -> if (metered) StreamQuality.NORMAL else StreamQuality.HIGH
        else -> quality
    }
    return if (effective == StreamQuality.NORMAL) {
        files.sortedBy { kotlin.math.abs(bitrateOf(it) - NORMAL_BITRATE) }
    } else {
        files.sortedByDescending(bitrateOf)
    }
}
