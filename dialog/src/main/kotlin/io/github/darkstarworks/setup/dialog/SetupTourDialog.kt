package io.github.darkstarworks.setup.dialog

import io.github.darkstarworks.Platform
import io.github.darkstarworks.PluginGuard
import io.github.darkstarworks.setup.SetupController
import io.github.darkstarworks.setup.SetupReminderService
import io.github.darkstarworks.setup.SetupStep
import io.github.darkstarworks.setup.SetupTour
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickCallback
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.entity.Player

/** The tour as Paper Dialog screens, one per step. `SetupCommand` creates it by name. */
class SetupTourDialog(
    private val plugin: PluginGuard,
    private val controller: SetupController,
) : SetupTour {

    private val messages = plugin.messages
    private val legacy = LegacyComponentSerializer.legacySection()

    private class Action(val label: Component, val handler: () -> Unit)

    override fun render(player: Player, index: Int) {
        val step = controller.stepAt(index) ?: run { complete(player); return }
        controller.jumpTo(player.uniqueId, index)

        val body = mutableListOf<Component>()
        body += text(step.titleKey).color(NamedTextColor.YELLOW).decorate(TextDecoration.BOLD)
        body += lines(step.descKey)
        body += currentLine(step)

        show(
            player,
            Component.text("${word("title")} (${index + 1}/${controller.stepCount})", NamedTextColor.AQUA),
            body,
            actions(player, step, index).map { a ->
                Action(a.label) { if (controller.isAt(player.uniqueId, index)) a.handler() }
            },
        )
    }

    override fun complete(player: Player) {
        controller.finish(player.uniqueId)
        val base = base(text("setup.title").color(NamedTextColor.GREEN), lines("setup.complete"))
        val done = button(Component.text(word("done"), NamedTextColor.GREEN), player) {}
        player.showDialog(Dialog.create { it.empty().base(base).type(DialogType.notice(done)) })
    }

    private fun word(name: String): String = messages.colored("setup.$name") ?: name

    private fun text(key: String): Component = legacy.deserialize(messages.colored(key) ?: key)

    private fun lines(key: String): List<Component> =
        (messages.colored(key) ?: "").trimEnd('\n').split('\n').filter { it.isNotBlank() }
            .map { legacy.deserialize(it).colorIfAbsent(NamedTextColor.GRAY) }

    private fun currentLine(step: SetupStep): Component {
        val value = when (step) {
            is SetupStep.Toggle ->
                if (controller.isEnabled(step.configPath, step.default)) Component.text(messages.word(true), NamedTextColor.GREEN)
                else Component.text(messages.word(false), NamedTextColor.RED)
            is SetupStep.Choice -> Component.text(controller.currentLabel(step), NamedTextColor.WHITE)
        }
        return Component.text(word("currently") + " ", NamedTextColor.GRAY).append(value)
    }

    private fun actions(player: Player, step: SetupStep, index: Int): List<Action> {
        val list = mutableListOf<Action>()
        when (step) {
            is SetupStep.Toggle -> {
                list += Action(Component.text(word("turn-on"), NamedTextColor.GREEN)) {
                    applied(player, controller.applyToggle(step.configPath, true))
                }
                list += Action(Component.text(word("turn-off"), NamedTextColor.RED)) {
                    applied(player, controller.applyToggle(step.configPath, false))
                }
            }
            is SetupStep.Choice -> step.options.forEach { opt ->
                list += Action(text(opt.labelKey).color(NamedTextColor.AQUA)) {
                    applied(player, controller.applyChoice(step.configPath, opt.value))
                }
            }
        }
        if (index > 0) list += Action(Component.text(word("back"), NamedTextColor.GRAY)) { render(player, controller.back(player.uniqueId)) }
        list += Action(Component.text(word("skip"), NamedTextColor.GRAY)) { next(player) }
        list += Action(Component.text(word("pause"), NamedTextColor.YELLOW)) {
            controller.pause(player.uniqueId)
            messages.send(player, "setup.paused")
        }
        list += Action(Component.text(word("stop"), NamedTextColor.RED)) {
            controller.stop(player.uniqueId)
            messages.send(player, "setup.stopped")
        }
        return list
    }

    private fun applied(player: Player, saved: Boolean) =
        if (saved) next(player) else messages.send(player, "setup.not-saved")

    private fun next(player: Player) {
        val next = controller.advance(player.uniqueId)
        if (next == null) complete(player) else render(player, next)
    }

    private fun show(player: Player, title: Component, body: List<Component>, actions: List<Action>) {
        val buttons = actions.map { a -> button(a.label, player, a.handler) }
        val base = base(title, body)
        player.showDialog(Dialog.create { it.empty().base(base).type(DialogType.multiAction(buttons).build()) })
    }

    private fun base(title: Component, body: List<Component>): DialogBase =
        DialogBase.builder(title)
            .canCloseWithEscape(true)
            .body(body.map { DialogBody.plainMessage(it, 300) })
            .build()

    // A window can stay open after the player lost the permission.
    private fun ifAllowed(player: Player, handler: () -> Unit) {
        if (player.hasPermission("pluginguard.reload") && player.hasPermission(SetupReminderService.PERMISSION)) handler()
        else messages.send(player, "no-permission")
    }

    // The click may arrive off the player's thread; settings and screens change on it.
    private fun button(label: Component, player: Player, handler: () -> Unit): ActionButton =
        ActionButton.builder(label)
            .action(
                DialogAction.customClick(
                    { _, _ -> Platform.runForPlayer(plugin, player) { ifAllowed(player, handler) } },
                    ClickCallback.Options.builder().uses(1).build(),
                )
            )
            .build()
}
