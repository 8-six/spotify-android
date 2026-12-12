package com.quackify.app.bridge

import com.quackify.backend.connect.cluster.ClusterState
import com.quackify.backend.connect.cluster.ClusterTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QueueNavigatorTest {
    @Test
    fun explicitQueueEntryWinsOverContextExclusion() {
        val hidden = track("hidden").copy(hidden = true)
        val removedContext = track("repeated")
        val queued = removedContext.copy(uid = "queued", queued = true)
        val later = track("later")
        val cluster = cluster(listOf(hidden, removedContext, queued, later))
        val state = QueueNavigatorState(engineUri = "current", commandedUri = "")

        val first = targetFrom(cluster, 0, state, skipContext = setOf("repeated"))
        val second = targetFrom(cluster, 1, state, skipContext = setOf("repeated"))

        assertEquals("queued", first?.track?.uid)
        assertEquals(-1, first?.index)
        assertEquals("later", second?.track?.uri)
        assertNull(targetFrom(cluster, 2, state, skipContext = setOf("repeated")))
    }

    @Test
    fun followsTheEngineWhenItIsAheadOfTheCluster() {
        val cluster = cluster(listOf(track("engine"), track("next")))
        val state = QueueNavigatorState(engineUri = "engine", commandedUri = "current")

        assertEquals("next", targetFrom(cluster, 0, state)?.track?.uri)
        assertEquals(12, targetFrom(cluster, 0, state)?.index)
    }

    private fun cluster(next: List<ClusterTrack>) = ClusterState(
        track = track("current"), nextTracks = next, prevTracks = emptyList(),
        contextUri = "playlist", contextIndex = 10, pageIndex = 0, playbackId = "",
        sessionId = "", isPlaying = true, positionMs = 0, durationMs = 1,
        disallowSeeking = false, adBreak = null, updateReason = "",
    )

    private fun track(uri: String) = ClusterTrack(
        uri = uri, uid = uri, title = uri, artistName = "", artistUri = "", imageUrl = "",
        albumTitle = "", albumUri = "", durationMs = 1, explicit = false, creativeId = "",
    )
}
