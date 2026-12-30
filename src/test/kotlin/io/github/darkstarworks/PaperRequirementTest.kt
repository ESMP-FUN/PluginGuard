package io.github.darkstarworks

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.entity.Player
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PaperRequirementTest {

    // Named and shaped like the class Paper uses for its own commands.
    class BukkitPermissionPredicate(private val permission: String) : java.util.function.Predicate<CommandSourceStack> {
        fun permission() = permission
        override fun test(t: CommandSourceStack) = error("only the server can run this")
    }

    private fun node(check: java.util.function.Predicate<CommandSourceStack>) =
        LiteralArgumentBuilder.literal<CommandSourceStack>("home").requires(check).build()

    @Test
    fun `a plugin's own check is asked`() {
        val node = node { it.sender is Player && it.sender.hasPermission("homes.use") }
        assertTrue(PaperRequirement.test(node) { it == "homes.use" })
        assertFalse(PaperRequirement.test(node) { false })
    }

    @Test
    fun `Paper's own check says which permission it wants`() {
        val node = node(BukkitPermissionPredicate("bukkit.command.mspt"))
        assertTrue(PaperRequirement.test(node) { it == "bukkit.command.mspt" })
        assertFalse(PaperRequirement.test(node) { false })
    }

    @Test
    fun `a check that needs more than permissions can't be answered`() {
        assertFailsWith<UnsupportedOperationException> { PaperRequirement.test(node { (it.sender as Player).level > 3 }) { true } }
    }
}
