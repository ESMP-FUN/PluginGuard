package io.github.darkstarworks

import java.util.Optional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SuggestionFilterTest {

    // The shape of the server's own packet.
    @JvmRecord
    data class Entry(val text: String, val tooltip: Optional<String>)

    @JvmRecord
    data class Packet(val id: Int, val start: Int, val length: Int, val suggestions: List<Entry>)

    private fun packet(start: Int, vararg names: String) = Packet(7, start, 0, names.map { Entry(it, Optional.empty()) })

    private val hidden = { name: String -> name == "lp" || ':' in name }

    @Test
    fun `hidden names are taken out of a list of command names`() {
        assertEquals(packet(1, "home", "msg"), SuggestionFilter.filter(packet(1, "home", "lp", "essentials:home", "msg"), hidden))
        assertEquals(packet(0, "home"), SuggestionFilter.filter(packet(0, "home", "/lp"), hidden))
        assertEquals(packet(1), SuggestionFilter.filter(packet(1, "lp"), hidden))
    }

    @Test
    fun `arguments and clean lists are left alone`() {
        assertNull(SuggestionFilter.filter(packet(5, "lp"), hidden))
        assertNull(SuggestionFilter.filter(packet(1, "home"), hidden))
    }
}
