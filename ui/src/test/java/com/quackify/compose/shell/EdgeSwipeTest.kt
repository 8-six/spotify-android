package com.quackify.compose.shell

import org.junit.Assert.assertEquals
import org.junit.Test

class EdgeSwipeTest {
    private val slop = 8f

    @Test
    fun opensOnInwardHorizontalDrag() =
        assertEquals(EdgeSwipe.Open, edgeSwipeOutcome(inward = 12f, vertical = 3f, slop = slop))

    @Test
    fun waitsWithinSlop() =
        assertEquals(EdgeSwipe.Pending, edgeSwipeOutcome(inward = 5f, vertical = 2f, slop = slop))

    @Test
    fun yieldsToVerticalScroll() =
        assertEquals(EdgeSwipe.Cancel, edgeSwipeOutcome(inward = 20f, vertical = 9f, slop = slop))

    @Test
    fun yieldsToOutwardDrag() =
        assertEquals(EdgeSwipe.Cancel, edgeSwipeOutcome(inward = -9f, vertical = 0f, slop = slop))

    @Test
    fun settleFollowsFlingThenNearestEnd() {
        assertEquals(1f, profileSidebarSettleTarget(0.2f, 1200f))
        assertEquals(0f, profileSidebarSettleTarget(0.8f, -1200f))
        assertEquals(1f, profileSidebarSettleTarget(0.6f, 100f))
        assertEquals(0f, profileSidebarSettleTarget(0.4f, -100f))
    }
}
