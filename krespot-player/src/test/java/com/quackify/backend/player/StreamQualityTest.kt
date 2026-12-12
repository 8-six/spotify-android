package com.quackify.backend.player

import org.junit.Assert.assertEquals
import org.junit.Test

class StreamQualityTest {
    private val files = listOf(128_000, 256_000)

    private fun rank(premium: Boolean, quality: StreamQuality, metered: Boolean) =
        rankByQuality(files, { it }, premium, quality, metered, freeBitrate = 128_000)

    @Test
    fun highPrefersTheBestRendition() =
        assertEquals(listOf(256_000, 128_000), rank(true, StreamQuality.HIGH, metered = true))

    @Test
    fun normalPrefersTheNearestToStandard() =
        assertEquals(listOf(128_000, 256_000), rank(true, StreamQuality.NORMAL, metered = false))

    @Test
    fun automaticFollowsTheConnection() {
        assertEquals(listOf(256_000, 128_000), rank(true, StreamQuality.AUTOMATIC, metered = false))
        assertEquals(listOf(128_000, 256_000), rank(true, StreamQuality.AUTOMATIC, metered = true))
    }

    @Test
    fun freeAccountsKeepTheFreeTier() =
        assertEquals(listOf(128_000, 256_000), rank(false, StreamQuality.HIGH, metered = false))

    @Test
    fun missingRenditionFallsBackInsteadOfDropping() =
        assertEquals(listOf(256_000), rankByQuality(listOf(256_000), { it }, true, StreamQuality.NORMAL, false, 128_000))

    @Test
    fun unknownPreferenceMeansAutomatic() = assertEquals(StreamQuality.AUTOMATIC, StreamQuality.fromPref(99))
}
