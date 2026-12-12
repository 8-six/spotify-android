package com.quackify.backend.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TtlCacheTest {
    private var now = 0L

    private fun cache(max: Int = 2, ttl: Long = 100) = TtlCache<String, Int>(max, ttl) { now }

    @Test fun returnsStoredValue() {
        val c = cache(); c.put("a", 1)
        assertEquals(1, c.get("a"))
    }

    @Test fun expiresAfterTtl() {
        val c = cache(); c.put("a", 1)
        now = 101
        assertNull(c.get("a"))
    }

    @Test fun evictsLeastRecentlyUsed() {
        val c = cache(); c.put("a", 1); c.put("b", 2)
        c.get("a")
        c.put("c", 3)
        assertNull(c.get("b"))
        assertEquals(1, c.get("a"))
    }

    @Test fun removeDropsEntry() {
        val c = cache(); c.put("a", 1); c.remove("a")
        assertNull(c.get("a"))
    }
}
