package io.github.darkstarworks

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProbeHistoryTest {

    private val steve = UUID.randomUUID()
    private val alex = UUID.randomUUID()

    @Test
    fun `the latest attempts of everybody come in the order they happened`() {
        val history = ProbeHistory()
        history.add(steve, "Steve", "/pl", 2, 1)
        history.add(alex, "Alex", "/lp", 1, 2)
        history.add(steve, "Steve", "/ver", 2, 3)
        assertEquals(listOf("/lp", "/ver"), history.latest(2).map { it.label })
        assertEquals(listOf("/pl", "/ver"), history.of(steve, 10).map { it.label })
        assertEquals(steve, history.find("sTEVE"))
        assertNull(history.find("Herobrine"))
    }

    @Test
    fun `a name two players had finds the one seen last`() {
        val history = ProbeHistory()
        history.add(steve, "Steve", "/pl", 2, 1)
        history.add(alex, "Steve", "/lp", 1, 2)
        assertEquals(alex, history.find("Steve"))
    }

    @Test
    fun `old attempts and inactive players make room for new ones`() {
        val history = ProbeHistory(maxPlayers = 2, maxPerPlayer = 2)
        val third = UUID.randomUUID()
        history.add(steve, "Steve", "/a", 1, 1)
        history.add(alex, "Alex", "/b", 1, 2)
        for (i in 3L..5L) history.add(steve, "Steve", "/$i", 1, i)
        history.add(third, "Third", "/c", 1, 6)
        assertEquals(listOf("/4", "/5"), history.of(steve, 10).map { it.label })
        assertEquals(emptyList(), history.of(alex, 10))
        assertEquals(setOf("Steve", "Third"), history.names().toSet())
    }
}
