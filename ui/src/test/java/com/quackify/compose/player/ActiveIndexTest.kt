package com.quackify.compose.player

import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveIndexTest {
    private val starts = listOf(0L, 1_000L, 2_500L, 2_500L, 9_000L)

    private fun at(ms: Long) = activeIndexBy(starts, ms) { it }

    @Test fun beforeTheFirstLineIsZero() = assertEquals(0, at(-5))

    @Test fun exactStartSelectsThatLine() = assertEquals(1, at(1_000))

    @Test fun betweenLinesKeepsTheEarlier() = assertEquals(1, at(2_499))

    @Test fun duplicateStartsTakeTheLast() = assertEquals(3, at(2_500))

    @Test fun afterTheEndIsTheLastLine() = assertEquals(4, at(600_000))

    @Test fun emptyListIsZero() = assertEquals(0, activeIndexBy(emptyList<Long>(), 10) { it })

    @Test fun matchesTheLinearScan() {
        for (ms in -10L..10_000L step 37) {
            assertEquals(starts.indexOfLast { ms >= it }.coerceAtLeast(0), at(ms))
        }
    }
}
