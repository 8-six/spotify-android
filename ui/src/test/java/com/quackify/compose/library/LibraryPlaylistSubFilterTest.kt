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
        ownerName: String = "",
        uri: String = "spotify:playlist:abc",
    ) = LibraryItem(
        title = "Title",
        subtitle = subtitle,
        type = type,
        uri = uri,
        ownerName = ownerName,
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

    @Test
    fun ownerNameSpotifyWinsOverContradictorySubtitle() {
        val item = item("Playlist • Vesper", ownerName = "Spotify")
        assertEquals(PlaylistOrigin.RECOMMENDED_BY_SPOTIFY, playlistOrigin(item, user))
        assertTrue(matchesPlaylistSubFilter(item, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
        assertFalse(matchesPlaylistSubFilter(item, PlaylistSubFilter.CREATED_BY_YOU, user))
    }

    @Test
    fun ownerNameUserWinsOverContradictorySubtitle() {
        val item = item("Playlist • Alice", ownerName = "Vesper")
        assertEquals(PlaylistOrigin.CREATED_BY_YOU, playlistOrigin(item, user))
        assertTrue(matchesPlaylistSubFilter(item, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(item, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun ownerNameThirdPartyWinsOverContradictorySubtitle() {
        val item = item("Playlist • Spotify", ownerName = "Alice")
        assertEquals(null, playlistOrigin(item, user))
        assertFalse(matchesPlaylistSubFilter(item, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(item, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun ownerNameMatchTrimsAndIgnoresCase() {
        val item = item("Playlist • Alice", ownerName = " vesper ")
        assertTrue(matchesPlaylistSubFilter(item, PlaylistSubFilter.CREATED_BY_YOU, "VESPER"))
    }

    @Test
    fun ownerNameEndingInSongsIsNotTreatedAsOwn() {
        // With an explicit owner, the legacy subtitle "songs" shortcut must not apply.
        val item = item("Playlist • 321 songs", ownerName = "321 songs")
        assertEquals(null, playlistOrigin(item, user))
    }

    @Test
    fun likedSongsByCanonicalUriCountsAsCreatedByYou() {
        val liked = item("Playlist • 321 músicas", uri = "spotify:collection:tracks")
        assertEquals(PlaylistOrigin.CREATED_BY_YOU, playlistOrigin(liked, user))
        assertTrue(matchesPlaylistSubFilter(liked, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(liked, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }

    @Test
    fun likedSongsByUserCollectionUriCountsAsCreatedByYou() {
        val liked = item("Liked Songs", uri = "spotify:user:vesper:collection")
        assertEquals(PlaylistOrigin.CREATED_BY_YOU, playlistOrigin(liked, user))
        assertTrue(matchesPlaylistSubFilter(liked, PlaylistSubFilter.CREATED_BY_YOU, user))
    }

    @Test
    fun folderWithOwnerNameNeverMatches() {
        val folder = item("Playlist • Alice", type = LibraryItemType.FOLDER, ownerName = "Vesper")
        assertEquals(null, playlistOrigin(folder, user))
        assertFalse(matchesPlaylistSubFilter(folder, PlaylistSubFilter.CREATED_BY_YOU, user))
        assertFalse(matchesPlaylistSubFilter(folder, PlaylistSubFilter.RECOMMENDED_BY_SPOTIFY, user))
    }
}
