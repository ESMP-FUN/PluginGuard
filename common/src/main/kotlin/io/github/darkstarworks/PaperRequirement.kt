package io.github.darkstarworks

import com.mojang.brigadier.tree.CommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.command.Command
import org.bukkit.entity.Player
import org.bukkit.permissions.Permission
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

/** Commands registered through Paper's own command API keep their permission in a check, not on the command. */
object PaperRequirement {

    /** Whether somebody with these permissions passes the check of [command]; true if that can't be told. */
    fun allows(command: Command, has: (String) -> Boolean): Boolean = try {
        val node = command.javaClass.getField("vanillaCommand").get(command) as CommandNode<*>
        test(node, has)
    } catch (_: Exception) {
        true
    } catch (_: LinkageError) {
        true
    }

    @Suppress("UNCHECKED_CAST")
    fun test(node: CommandNode<*>, has: (String) -> Boolean): Boolean {
        val check = node.requirement
        // Paper's own hasPermission check only takes the server's classes, but says which permission it wants.
        if (check.javaClass.simpleName == "BukkitPermissionPredicate") {
            return has(check.javaClass.getMethod("permission").invoke(check) as String)
        }
        return (node as CommandNode<Any>).canUse(sourceOf(playerWith(has)))
    }

    private fun sourceOf(player: Player): CommandSourceStack = proxy { _, method, _ ->
        if (method.name == "getSender" || method.name == "getExecutor") player else nothing(method.returnType)
    }

    private fun playerWith(has: (String) -> Boolean): Player = proxy { _, method, args ->
        when (method.name) {
            "hasPermission" -> has((args[0] as? Permission)?.name ?: args[0] as String)
            "isOp" -> false
            else -> nothing(method.returnType)
        }
    }

    // A check that needs more than permissions fails here, which counts as "can't be told".
    private fun nothing(type: Class<*>): Any? =
        if (type == Void.TYPE) null else throw UnsupportedOperationException()

    private inline fun <reified T> proxy(handler: InvocationHandler): T =
        Proxy.newProxyInstance(PaperRequirement::class.java.classLoader, arrayOf(T::class.java), handler) as T
}
