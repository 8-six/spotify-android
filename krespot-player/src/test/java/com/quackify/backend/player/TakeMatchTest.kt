package com.quackify.backend.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TakeMatchTest {
    private fun agree(wanted: String, have: String) = takesAgree(
        YtMusicStreams.TitleParts.of(wanted).versions,
        YtMusicStreams.TitleParts.of(have).versions,
    )

    @Test
    fun studioMatchesStudio() = assertTrue(agree("Midnight City", "Midnight City"))

    @Test
    fun studioRefusesLive() = assertFalse(agree("Midnight City", "Midnight City (Live)"))

    @Test
    fun liveRefusesStudio() = assertFalse(agree("Midnight City (Live)", "Midnight City"))

    @Test
    fun studioRefusesInstrumentalAndRemix() {
        assertFalse(agree("Midnight City", "Midnight City (Instrumental)"))
        assertFalse(agree("Midnight City", "Midnight City - Remix"))
    }

    @Test
    fun sameTakeOnBothSidesAgrees() = assertTrue(agree("Midnight City (Live)", "Midnight City [Live]"))

    @Test
    fun remasterIsTheSameRecording() = assertTrue(agree("Midnight City", "Midnight City (2011 Remaster)"))
}
