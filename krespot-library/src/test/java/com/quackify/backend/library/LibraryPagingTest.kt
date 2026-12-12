package com.quackify.backend.library

import com.quackify.backend.model.ShelfKind
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryPagingTest {
    private fun folder(n: Int) = JSONObject().put(
        "item", JSONObject().put("data", JSONObject()
            .put("uri", "spotify:start-group:$n:f$n").put("__typename", "Folder").put("name", "f$n"))
    )

    private fun lib(total: Int, items: List<JSONObject>) = JSONObject()
        .put("totalCount", total)
        .put("items", JSONArray(items))

    @Test
    fun fetchedCountsRawRowsEvenWhenOneIsUnreadable() {
        val broken = JSONObject().put("item", JSONObject())
        val page = LibraryPageSource.pageFrom(lib(120, listOf(folder(1), broken, folder(2))), offset = 50)

        assertEquals(2, page.items.size)
        assertEquals(3, page.fetched)
        assertEquals(50, page.offset)
    }

    @Test
    fun nextOffsetAdvancesByRawRowsSoNothingIsSkipped() {
        val first = LibraryPageSource.pageFrom(lib(5, listOf(folder(1), JSONObject(), folder(3))), offset = 0)
        assertTrue(first.hasMore)
        assertEquals(3, first.offset + first.fetched)

        val last = LibraryPageSource.pageFrom(lib(5, listOf(folder(4), folder(5))), offset = 3)
        assertFalse(last.hasMore)
    }

    @Test
    fun emptyPageNeverLoopsForever() {
        val page = LibraryPageSource.pageFrom(lib(40, emptyList()), offset = 10)
        assertFalse(page.hasMore)
    }

    @Test
    fun totalFallsBackToParsedShelvesWhenServerOmitsIt() {
        val raw = JSONObject().put("items", JSONArray(listOf(folder(1), folder(2))))
        val page = LibraryPageSource.pageFrom(raw, offset = 0)

        assertEquals(2, page.total)
        assertFalse(page.hasMore)
    }

    @Test
    fun missingItemsArrayParsesAsEmptyFinishedPage() {
        val page = LibraryPageSource.pageFrom(JSONObject(), offset = 20)

        assertEquals(0, page.items.size)
        assertEquals(0, page.fetched)
        assertEquals(0, page.total)
        assertFalse(page.hasMore)
    }

    @Test
    fun blankAndMissingFilterNamesAreSkippedAndSortIsCarried() {
        val raw = lib(0, emptyList())
            .put(
                "availableFilters",
                JSONArray(
                    listOf(
                        JSONObject().put("name", "Playlists"),
                        JSONObject().put("name", "  "),
                        JSONObject(),
                        JSONObject().put("name", "Albums"),
                    )
                ),
            )
            .put("selectedSortOrder", JSONObject().put("id", "RECENTLY_ADDED"))

        val page = LibraryPageSource.pageFrom(raw, offset = 0)

        assertEquals(listOf("Playlists", "Albums"), page.filters)
        assertEquals("RECENTLY_ADDED", page.sort)
    }

    @Test
    fun unknownTypenameFallsBackToUriKindForShowsAndFolders() {
        fun row(uri: String) = JSONObject().put(
            "item",
            JSONObject().put(
                "data",
                JSONObject().put("uri", uri).put("__typename", "Mystery").put("name", "X"),
            ),
        )

        val page = LibraryPageSource.pageFrom(
            lib(2, listOf(row("spotify:show:abc"), row("spotify:start-group:h1:MyList"))),
            offset = 0,
        )

        assertEquals(ShelfKind.SHOW, page.items[0].kind)
        assertEquals("Podcast", page.items[0].subtitle)
        assertEquals(ShelfKind.FOLDER, page.items[1].kind)
    }

    @Test
    fun likedSongsPseudoPlaylistCarriesItsCount() {
        val liked = JSONObject().put(
            "item",
            JSONObject().put(
                "data",
                JSONObject()
                    .put("uri", "spotify:collection:tracks")
                    .put("__typename", "PseudoPlaylist")
                    .put("name", "Liked Songs")
                    .put("count", 42),
            ),
        )

        val item = LibraryPageSource.pageFrom(lib(1, listOf(liked)), offset = 0).items.single()

        assertEquals(ShelfKind.LIKED, item.kind)
        assertEquals(42, item.count)
        assertEquals("Playlist • 42 songs", item.subtitle)
    }

    @Test
    fun playlistOwnerNameLandsInSubtitleAndOwnerField() {
        val playlist = JSONObject().put(
            "item",
            JSONObject().put(
                "data",
                JSONObject()
                    .put("uri", "spotify:playlist:p1")
                    .put("__typename", "Playlist")
                    .put("name", "Mix")
                    .put("ownerV2", JSONObject().put("data", JSONObject().put("name", "Alice"))),
            ),
        )

        val item = LibraryPageSource.pageFrom(lib(1, listOf(playlist)), offset = 0).items.single()

        assertEquals(ShelfKind.PLAYLIST, item.kind)
        assertEquals("Playlist • Alice", item.subtitle)
        assertEquals("Alice", item.ownerName)
    }
}
