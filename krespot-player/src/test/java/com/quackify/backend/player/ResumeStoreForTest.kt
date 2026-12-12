package com.quackify.backend.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ResumeStoreForTest {

    @Test
    fun blankAccountUsesTheSharedLegacyStore() {
        // Before multi-account, every resume point lived in this one store.
        assertEquals("quackify.player", resumeStoreFor(""))
        assertEquals("quackify.player", resumeStoreFor("   "))
    }

    @Test
    fun eachAccountGetsItsOwnStore() {
        assertEquals("quackify.player.alice", resumeStoreFor("alice"))
        assertNotEquals(resumeStoreFor("alice"), resumeStoreFor("bob"))
    }

    @Test
    fun sameAccountAlwaysResolvesToTheSameStore() {
        assertEquals(resumeStoreFor("alice"), resumeStoreFor("alice"))
    }
}
