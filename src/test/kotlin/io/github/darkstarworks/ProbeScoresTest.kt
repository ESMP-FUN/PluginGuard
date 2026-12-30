package io.github.darkstarworks

import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ProbeScoresTest {

    private val scores = ProbeScores()
    private val player = UUID.randomUUID()

    private fun add(weight: Int, now: Long) =
        scores.add(player, "/pl", weight, now, threshold = 5, windowMs = 60_000, cooldownMs = 300_000)?.alert

    // What happens each time somebody leaves.
    private fun leave(now: Long) = scores.prune(now, windowMs = 60_000, cooldownMs = 300_000)

    @Test
    fun `points survive leaving and rejoining`() {
        assertNull(add(4, 1_000))
        leave(2_000)
        assertEquals(6, assertNotNull(add(2, 3_000)).score)
    }

    @Test
    fun `the wait after a warning survives leaving and rejoining`() {
        assertNotNull(add(5, 1_000))
        leave(2_000)
        assertNull(add(5, 3_000))
        leave(100_000)
        assertNull(add(5, 200_000))
        assertNotNull(add(5, 301_000))
    }

    @Test
    fun `points run out after the window`() {
        assertNull(add(4, 1_000))
        assertNull(add(4, 62_000))
    }

    @Test
    fun `players are forgotten once nothing counts any more`() {
        add(5, 1_000)
        leave(200_000)
        assertEquals(1, scores.size)
        leave(301_000)
        assertEquals(0, scores.size)
    }

    @Test
    fun `current points run out with the window`() {
        add(4, 1_000)
        assertEquals(4, scores.score(player, 2_000, 60_000))
        assertEquals(0, scores.score(player, 62_000, 60_000))
        assertEquals(0, scores.score(UUID.randomUUID(), 2_000, 60_000))
    }

    @Test
    fun `a label that counts once does so even when asked from many threads`() {
        fun once(now: Long) = scores.add(player, "TAB /", 1, now, threshold = 5, windowMs = 60_000, cooldownMs = 300_000, once = true)
        val counted = AtomicInteger()
        List(8) { thread { repeat(200) { if (once(1_000) != null) counted.incrementAndGet() } } }.forEach { it.join() }
        assertEquals(1, counted.get())
        assertEquals(1, scores.score(player, 1_000, 60_000))
        assertNotNull(once(62_000))
    }
}
