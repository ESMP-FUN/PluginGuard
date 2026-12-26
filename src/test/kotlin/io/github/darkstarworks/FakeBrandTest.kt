package io.github.darkstarworks

import kotlin.test.Test
import kotlin.test.assertEquals

class FakeBrandTest {

    @Test
    fun `vanilla answers like plain Minecraft`() {
        assertEquals("26.4.1", FakeBrand.serverListVersion("vanilla", "26.4.1"))
        assertEquals("", FakeBrand.querySoftware("Vanilla"))
    }

    @Test
    fun `a fake plugin list never comes with vanilla`() {
        assertEquals("Paper", FakeBrand.besidePlugins("vanilla"))
        assertEquals("Emerald", FakeBrand.besidePlugins("Emerald"))
    }

    @Test
    fun `any other brand is shown with the version`() {
        assertEquals("Emerald 26.4.1", FakeBrand.serverListVersion("Emerald", "26.4.1"))
        assertEquals("Emerald", FakeBrand.querySoftware("Emerald"))
    }
}
