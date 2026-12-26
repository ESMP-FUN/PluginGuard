package io.github.darkstarworks

import kotlin.test.Test
import kotlin.test.assertEquals

class MessageTextTest {

    @Test
    fun `an empty message shows nothing`() {
        assertEquals(emptyList(), MessageText.linesOf(""))
        assertEquals(emptyList(), MessageText.linesOf(null))
        assertEquals(listOf("Hi"), MessageText.linesOf("Hi"))
    }

    @Test
    fun `only the plugin's own words bring colours along`() {
        val word = MessageText.Colored(MessageText.color("&aOn"))
        assertEquals("§7TAB: §aOn", MessageText.fill("&7TAB: {tab}", listOf("tab" to word)))
        assertEquals("§7Tried: &c/pl", MessageText.fill("&7Tried: {tried}", listOf("tried" to "&c§/pl")))
    }
}
