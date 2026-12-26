@file:Suppress("DEPRECATION")

package io.github.darkstarworks

import net.md_5.bungee.api.ChatColor
import net.md_5.bungee.api.chat.BaseComponent
import net.md_5.bungee.api.chat.ClickEvent
import net.md_5.bungee.api.chat.HoverEvent
import net.md_5.bungee.api.chat.TextComponent
import net.md_5.bungee.api.chat.TranslatableComponent
import net.md_5.bungee.api.chat.hover.content.Text
import org.bukkit.command.CommandSender

/** Clickable chat through Spigot's own chat classes, kept apart so Paper never loads them. */
internal object SpigotChat {

    /** The game's own reply to a command that doesn't exist: two messages, the second with the typed line. */
    fun unknownCommand(to: CommandSender, commandLine: String) {
        val input = commandLine.removePrefix("/")
        val reason = TranslatableComponent("command.unknown.command")
        reason.color = ChatColor.RED

        val context = TextComponent("")
        context.color = ChatColor.GRAY
        context.clickEvent = ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/$input")
        if (input.isNotEmpty()) {
            val typed = TextComponent(input)
            typed.color = ChatColor.RED
            typed.isUnderlined = true
            context.addExtra(typed)
        }
        val here = TranslatableComponent("command.context.here")
        here.color = ChatColor.RED
        here.isItalic = true
        context.addExtra(here)

        to.spigot().sendMessage(reason)
        to.spigot().sendMessage(context)
    }

    fun sendPieces(to: CommandSender, pieces: List<ChatPiece>) {
        val parts = ArrayList<BaseComponent>()
        for (p in pieces) {
            val c = TextComponent(*TextComponent.fromLegacyText(p.text))
            if (p.command != null) c.clickEvent = ClickEvent(ClickEvent.Action.RUN_COMMAND, p.command)
            if (p.hover != null) c.hoverEvent = HoverEvent(HoverEvent.Action.SHOW_TEXT, Text(TextComponent.fromLegacyText(p.hover)))
            parts += c
        }
        to.spigot().sendMessage(*parts.toTypedArray())
    }
}
