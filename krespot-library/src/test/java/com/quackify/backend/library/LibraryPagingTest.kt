package com.quackify.backend.library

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
}
