package io.github.darkstarworks

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandMap
import org.bukkit.command.PluginCommand
import org.bukkit.command.PluginIdentifiableCommand
import org.bukkit.plugin.Plugin

/** Looks up commands however they were registered, not only those listed in a plugin.yml. */
class ServerCommands(private val own: Plugin) {

    // Server.getCommandMap() is Paper only; Spigot has it on the server class itself.
    private val map: CommandMap? by lazy {
        try {
            val server = Bukkit.getServer()
            server.javaClass.getMethod("getCommandMap").invoke(server) as CommandMap
        } catch (_: ReflectiveOperationException) {
            null
        }
    }

    fun find(name: String): Command? = map?.getCommand(name) ?: own.server.getPluginCommand(name)

    /** The plugin's name if [command] says which one it is from. */
    fun ownerOf(command: Command): String? = pluginOf(command)?.name

    /** What the rules need to know about [label]; [has] tells whether the player has a permission. */
    fun facts(label: String, has: (String) -> Boolean): CommandRules.Facts? {
        val command = find(label) ?: return null
        val name = label.substringAfterLast(':')
        val fromPlugin = isFromPlugin(command, name)
        val ownName = command.name.substringAfterLast(':').lowercase()
        val mainName = if (fromPlugin) ownName else CommandRules.gameCommandName(ownName)
        return CommandRules.Facts(
            mainName = mainName,
            fromPlugin = fromPlugin,
            own = pluginOf(command) == own,
            allowed = command !is PluginCommand || permitted(command, has),
            hasUsePermission = has("$name.use") || has("$mainName.use"),
        )
    }

    /** Whether the server itself lets somebody with these permissions use [command]. */
    fun permitted(command: Command, has: (String) -> Boolean): Boolean {
        val permission = command.permission
        if (!permission.isNullOrBlank()) return permission.split(';').any(has)
        return !Platform.isPaper || !command.javaClass.simpleName.endsWith("VanillaCommandWrapper") || PaperRequirement.allows(command, has)
    }

    private fun pluginOf(command: Command): Plugin? =
        (command as? PluginIdentifiableCommand)?.let { runCatching { it.plugin }.getOrNull() }

    private fun isFromPlugin(command: Command, name: String): Boolean {
        if (pluginOf(command) != null) return true
        val loader = command.javaClass.classLoader
        if (loader !== Command::class.java.classLoader && loader !== Bukkit.getServer().javaClass.classLoader) return true
        // Added straight to the game's own command list: the server's commands also exist with a prefix, these don't.
        return command.javaClass.simpleName == "VanillaCommandWrapper" && SERVER_PREFIXES.none { find("$it:$name") != null }
    }

    private companion object {
        val SERVER_PREFIXES = listOf("minecraft", "bukkit", "paper", "spigot")
    }
}
