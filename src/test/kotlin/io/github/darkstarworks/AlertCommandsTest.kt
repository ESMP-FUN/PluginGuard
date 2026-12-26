package io.github.darkstarworks

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AlertCommandsTest {

    private val uuid = UUID.fromString("00000000-0000-0000-0000-000000000001")

    @Test
    fun `placeholders are filled in`() {
        assertEquals("kick .Steve_1 $uuid 5", AlertCommands.fill("/kick %player% %uuid% %score%", ".Steve_1", uuid, 5))
    }

    @Test
    fun `a name that could mean another player is never used`() {
        for (name in listOf("*Steve", "-Steve", "Ste ve", "@a", "")) {
            assertNull(AlertCommands.fill("ban %player%", name, uuid, 5), name)
            assertEquals("ban $uuid", AlertCommands.fill("ban %uuid%", name, uuid, 5))
        }
    }
}
