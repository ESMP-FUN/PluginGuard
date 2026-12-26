package io.github.darkstarworks.setup

import io.github.darkstarworks.ChatPiece
import io.github.darkstarworks.Messages
import org.bukkit.ChatColor
import org.bukkit.entity.Player

/**
 * The clickable-chat tour, used where Paper's Dialog API is missing (Spigot, Paper before
 * 1.21.7). Each button is a `/pluginguard setup <action> <step>` command, so a step renders
 * from its number alone.
 */
@Suppress("DEPRECATION")
class SetupTourChat(
    private val messages: Messages,
    private val controller: SetupController,
) : SetupTour {

    override fun render(player: Player, index: Int) {
        val step = controller.stepAt(index) ?: run { complete(player); return }
        controller.jumpTo(player.uniqueId, index)
        val bar = "${ChatColor.DARK_AQUA}${ChatColor.STRIKETHROUGH}                "
        text(player, "$bar${ChatColor.RESET} ${ChatColor.GOLD}${word("title")} ${ChatColor.GRAY}(${index + 1}/${controller.stepCount}) $bar")
        text(player, "${ChatColor.YELLOW}${ChatColor.BOLD}${messages.colored(step.titleKey) ?: step.configPath}")
        lines(step.descKey).forEach { text(player, "${ChatColor.GRAY}$it") }
        text(player, "")
        text(player, "${ChatColor.GRAY}${word("currently")} " + currentValue(step))
        buttons(step, index).forEach { messages.sendPieces(player, it) }
    }

    override fun complete(player: Player) {
        controller.finish(player.uniqueId)
        lines("setup.complete").forEach { text(player, it) }
    }

    fun intro(player: Player) {
        lines("setup.intro").forEach { text(player, it) }
    }

    private fun text(player: Player, line: String) = messages.sendPieces(player, listOf(ChatPiece(line)))

    private fun lines(key: String): List<String> = messages.colored(key)?.trimEnd('\n')?.split('\n') ?: emptyList()

    private fun word(name: String): String = messages.colored("setup.$name") ?: name

    private fun currentValue(step: SetupStep): String = when (step) {
        is SetupStep.Toggle ->
            if (controller.isEnabled(step.configPath, step.default)) "${ChatColor.GREEN}${messages.word(true)}"
            else "${ChatColor.RED}${messages.word(false)}"
        is SetupStep.Choice -> "${ChatColor.WHITE}${controller.currentLabel(step)}"
    }

    private fun buttons(step: SetupStep, index: Int): List<List<ChatPiece>> {
        val first = mutableListOf<ChatPiece>()
        when (step) {
            is SetupStep.Toggle -> {
                first += button("enable $index", "${ChatColor.GREEN}[${word("turn-on")}]")
                first += ChatPiece(" ")
                first += button("disable $index", "${ChatColor.RED}[${word("turn-off")}]")
            }
            is SetupStep.Choice -> step.options.forEach { opt ->
                first += button("set $index ${opt.optionId}", "${ChatColor.AQUA}[${messages.colored(opt.labelKey) ?: opt.optionId}]")
                first += ChatPiece(" ")
            }
        }
        val second = mutableListOf<ChatPiece>()
        if (index > 0) {
            second += button("prev $index", "${ChatColor.GRAY}[${word("back")}]")
            second += ChatPiece("  ")
        }
        second += button("skip $index", "${ChatColor.GRAY}[${word("skip")}]")
        second += ChatPiece("  ")
        second += button("pause $index", "${ChatColor.YELLOW}[${word("pause")}]")
        second += ChatPiece("  ")
        second += button("stop", "${ChatColor.RED}[${word("stop")}]")
        return listOf(first, second)
    }

    private fun button(args: String, label: String): ChatPiece {
        val command = "/pluginguard setup $args"
        return ChatPiece(label, command, "${ChatColor.GRAY}$command")
    }
}
