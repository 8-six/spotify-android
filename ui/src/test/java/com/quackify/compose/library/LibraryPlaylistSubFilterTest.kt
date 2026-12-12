package com.quackify.compose.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryPlaylistSubFilterTest {
    private val user = "Vesper"

    private fun item(
        subtitle: String,
        type: LibraryItemType = LibraryItemType.PLAYLIST,
    ) = LibraryItem(
        title = "Title",
        subtitle = subtitle,
        type = type,
        uri = "spotify:playlist:abc",
    )

    @Test
    fun ownPlaylistMatchesCreatedByYou() {
        val own = item("Playlist • Vesper")
        assertEquals(PlaylistOrigin.CREATED_BY_YOU, playlistOrigin(own, user))
        assertTrue(matchesPlaylistSubFilter(own, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(own, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun spotifyPlaylistMatchesRecommendedBySpotify() {
        val spotify = item("Playlist • Spotify")
        assertEquals(PlaylistOrigin.RECOMMENDED_BY_SPOTIFY, playlistOrigin(spotify, user))
        assertTrue(matchesPlaylistSubFilter(spotify, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
        assertFalse(matchesPlaylistSubFilter(spotify, PlaylistSubFilter.CREATED_BY_YOU, user))
    }

    @Test
    fun otherCreatorMatchesNeither() {
        val others = item("Playlist • Alice")
        assertEquals(null, playlistOrigin(others, user))
        assertFalse(matchesPlaylistSubFilter(others, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(others, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun likedSongsCountsAsCreatedByYou() {
        val liked = item("Playlist • 321 songs")
        assertTrue(matchesPlaylistSubFilter(liked, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(liked, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun ownerMatchIgnoresCase() {
        val own = item("Playlist • vesper")
        assertTrue(matchesPlaylistSubFilter(own, PlaylistSubFilter.CREATED_BY_YOU, "VESPER"))
    }

    @Test
    fun folderNeverMatchesSubFilter() {
        val folder = item("Playlist • Vesper", type = LibraryItemType.FOLDER)
        assertFalse(matchesPlaylistSubFilter(folder, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(folder, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun localFilesShelfMatchesNeither() {
        val local = item("Downloaded")
        assertFalse(matchesPlaylistSubFilter(local, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(local, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun allMatchesEverything() {
        assertTrue(matchesPlaylistSubFilter(item("Playlist • Alice"), PlaylistSubFilter.ALL, user))
        assertTrue(
            matchesPlaylistSubFilter(
                item("Artist", type = LibraryItemType.ARTIST),
                PlaylistSubFilter.ALL,
                user,
            )
        )
    }
}
