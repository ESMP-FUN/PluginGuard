package io.github.darkstarworks

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.event.command.UnknownCommandEvent
import java.lang.reflect.Constructor

/** Adventure output, kept in its own object so Spigot never loads it. */
internal object PaperChat {

    fun sendLegacy(to: CommandSender, text: String) {
        to.sendMessage(LegacyComponentSerializer.legacySection().deserialize(text))
    }

    // The constructor's first parameter changed from CommandSender to CommandSourceStack during 1.21.x.
    private val unknownCommandEvent: Constructor<*>? by lazy {
        UnknownCommandEvent::class.java.constructors.firstOrNull { it.parameterCount == 3 }
    }

    /** Replies as the server does, so a plugin that changes the server's own reply changes this one too. */
    fun unknownCommand(to: CommandSender, commandLine: String, silenced: Boolean) {
        val input = commandLine.removePrefix("/")
        val standard = if (silenced) null else parserError(input)
        val reply = try {
            askPlugins(to, input, standard)
        } catch (_: Exception) {
            standard
        } catch (_: LinkageError) {
            standard
        }
        if (reply != null) to.sendMessage(reply)
    }

    private fun askPlugins(to: CommandSender, input: String, standard: Component?): Component? {
        val constructor = unknownCommandEvent ?: return standard
        val source: Any = if (constructor.parameterTypes[0].isInstance(to)) to else {
            val handle = to.javaClass.getMethod("getHandle").invoke(to)
            handle.javaClass.getMethod("createCommandSourceStack").invoke(handle)
        }
        val event = constructor.newInstance(source, input, standard) as UnknownCommandEvent
        Bukkit.getPluginManager().callEvent(event)
        return event.message()
    }

    // Built piece for piece like Paper's own parser error. The parser stops at the first
    // character, so the whole line is the underlined part.
    private fun parserError(input: String): Component {
        var context = Component.empty()
            .color(NamedTextColor.GRAY)
            .clickEvent(ClickEvent.suggestCommand("/$input"))
        if (input.isNotEmpty()) {
            context = context.append(Component.text(input, NamedTextColor.RED, TextDecoration.UNDERLINED))
        }
        context = context.append(Component.translatable("command.context.here", NamedTextColor.RED, TextDecoration.ITALIC))
        return Component.text().color(NamedTextColor.RED)
            .append(Component.translatable("command.unknown.command"))
            .append(Component.newline())
            .append(context)
            .build()
    }

    fun sendPieces(to: CommandSender, pieces: List<ChatPiece>) {
        val legacy = LegacyComponentSerializer.legacySection()
        val line = Component.text()
        for (p in pieces) {
            var c = legacy.deserialize(p.text)
            if (p.command != null) c = c.clickEvent(ClickEvent.runCommand(p.command))
            if (p.hover != null) c = c.hoverEvent(HoverEvent.showText(legacy.deserialize(p.hover)))
            line.append(c)
        }
        to.sendMessage(line.build())
    }

    fun permissionDenied(to: CommandSender) {
        to.sendMessage(Bukkit.permissionMessage())
    }
}
