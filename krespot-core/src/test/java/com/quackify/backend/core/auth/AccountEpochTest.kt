package com.quackify.backend.core.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AccountEpochTest {

    @Test
    fun advanceIncrementsByOneAndCurrentFollows() {
        val before = AccountEpoch.current()

        assertEquals(before + 1, AccountEpoch.advance())
        assertEquals(before + 1, AccountEpoch.current())
    }

    @Test
    fun capturedEpochNeverMatchesAgainAfterAdvance() {
        // Caches guard on epoch equality (HomeFeed, FriendActivityFeed):
        // once an account switch advances the epoch, a snapshot taken under
        // the previous account must stay stale forever.
        val captured = AccountEpoch.current()

        AccountEpoch.advance()
        assertNotEquals(captured, AccountEpoch.current())

        AccountEpoch.advance()
        assertNotEquals(captured, AccountEpoch.current())
    }

    @Test
    fun concurrentAdvancesAreNotLost() {
        val start = AccountEpoch.current()
        val threads = (1..8).map {
            Thread { repeat(100) { AccountEpoch.advance() } }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }

        assertEquals(start + 800, AccountEpoch.current())
    }
}
