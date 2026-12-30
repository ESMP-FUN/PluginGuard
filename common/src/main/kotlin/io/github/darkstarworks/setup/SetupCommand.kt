package io.github.darkstarworks.setup

import io.github.darkstarworks.PluginGuard
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

/**
 * `/pluginguard setup`, the opt-in settings tour: `setup` starts it, `setup continue` resumes
 * a paused one. The chat buttons call back with enable|disable|skip|prev|pause <step>,
 * set <step> <option> and stop.
 */
class SetupCommand(
    private val plugin: PluginGuard,
    private val controller: SetupController,
) {
    private val messages = plugin.messages
    private val chatTour = SetupTourChat(messages, controller)

    // The Dialog screens are compiled against a newer API and created by name, so the JVM
    // never links them on a server without the Dialog API (Spigot, Paper before 1.21.7).
    val dialogTour: SetupTour? =
        if (runCatching { Class.forName("io.papermc.paper.dialog.Dialog") }.isSuccess) {
            runCatching {
                Class.forName(DIALOG_TOUR)
                    .getConstructor(PluginGuard::class.java, SetupController::class.java)
                    .newInstance(plugin, controller) as SetupTour
            }.onFailure { plugin.logger.warning("The setup menu couldn't start ($it), so /pluginguard setup uses chat.") }
                .getOrNull()
        } else null

    fun execute(sender: CommandSender, args: List<String>) {
        if (!sender.hasPermission(SetupReminderService.PERMISSION)) return messages.send(sender, "no-permission")
        val player = sender as? Player ?: return messages.send(sender, "setup.players-only")

        when (args.getOrNull(0)?.lowercase()) {
            null, "start" -> startTour(player)
            "continue", "resume" -> continueTour(player)
            "enable" -> applyToggle(player, args, enabled = true)
            "disable" -> applyToggle(player, args, enabled = false)
            "skip" -> indexArg(player, args)?.let { renderNext(player, it) }
            "set" -> applyChoice(player, args)
            "prev" -> indexArg(player, args)?.let { chatTour.render(player, (it - 1).coerceAtLeast(0)) }
            "pause" -> indexArg(player, args)?.let {
                controller.jumpTo(player.uniqueId, it)
                controller.pause(player.uniqueId)
                messages.send(player, "setup.paused")
            }
            "stop" -> {
                controller.stop(player.uniqueId)
                messages.send(player, "setup.stopped")
            }
            else -> messages.send(player, "setup.usage")
        }
    }

    private fun startTour(player: Player) {
        controller.start(player.uniqueId)
        render(player, 0, intro = true)
    }

    private fun continueTour(player: Player) {
        if (!controller.canContinue(player.uniqueId)) { startTour(player); return }
        render(player, controller.resume(player.uniqueId), intro = false)
    }

    private fun applyToggle(player: Player, args: List<String>, enabled: Boolean) {
        val index = indexArg(player, args) ?: return
        val toggle = controller.stepAt(index) as? SetupStep.Toggle ?: return messages.send(player, "setup.missing-option")
        if (!controller.applyToggle(toggle.configPath, enabled)) return messages.send(player, "setup.not-saved")
        renderNext(player, index)
    }

    private fun applyChoice(player: Player, args: List<String>) {
        val index = indexArg(player, args) ?: return
        val optionId = args.getOrNull(2) ?: return messages.send(player, "setup.missing-option")
        val step = controller.stepAt(index) as? SetupStep.Choice
        val option = step?.options?.firstOrNull { it.optionId == optionId } ?: return messages.send(player, "setup.missing-option")
        if (!controller.applyChoice(step.configPath, option.value)) return messages.send(player, "setup.not-saved")
        renderNext(player, index)
    }

    private fun indexArg(player: Player, args: List<String>): Int? {
        val i = args.getOrNull(1)?.toIntOrNull()
        if (i == null || i < 0 || i >= controller.stepCount) {
            messages.send(player, "setup.invalid-step")
            return null
        }
        return i
    }

    /** The chat buttons carry on in chat. */
    private fun renderNext(player: Player, index: Int) {
        val next = index + 1
        if (next >= controller.stepCount) chatTour.complete(player) else chatTour.render(player, next)
    }

    private fun render(player: Player, index: Int, intro: Boolean) {
        val tour = dialogTour
        if (tour != null) {
            tour.render(player, index)
        } else {
            if (intro) chatTour.intro(player)
            chatTour.render(player, index)
        }
    }

    companion object {
        const val DIALOG_TOUR = "io.github.darkstarworks.setup.dialog.SetupTourDialog"
    }
}
