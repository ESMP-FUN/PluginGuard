package io.github.darkstarworks.setup

import io.github.darkstarworks.Platform
import io.github.darkstarworks.PluginGuard
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

/**
 * A gentle hint toward `/pluginguard setup` when an admin joins: at most weekly and
 * [MAX_REMINDERS] times, never again once the tour is opened, plus one follow-up a week after
 * a Stop. Switched off with `setup.reminder`.
 */
class SetupReminderService(
    private val plugin: PluginGuard,
    private val state: SetupState,
) : Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerJoin(event: PlayerJoinEvent) {
        if (!plugin.config.getBoolean("setup.reminder", true)) return
        if (state.completed) return
        val player = event.player
        // /pluginguard itself needs pluginguard.reload, so a hint without it would point at a closed door.
        if (!player.hasPermission(PERMISSION) || !player.hasPermission("pluginguard.reload")) return
        val now = System.currentTimeMillis()

        if (state.touched) {
            if (state.followUpEpoch != 0L && !state.followUpShown && now >= state.followUpEpoch) {
                later(player) {
                    plugin.messages.send(player, "setup.reminder-resume")
                    state.followUpShown = true
                }
            }
            return
        }

        if (state.reminderCount >= MAX_REMINDERS) return
        if (now - state.lastReminderEpoch < WEEK_MS) return
        later(player) {
            plugin.messages.send(player, "setup.reminder")
            state.reminderCount = state.reminderCount + 1
            state.lastReminderEpoch = now
        }
    }

    /** A second later, once the join has settled. */
    private fun later(player: Player, action: () -> Unit) {
        Platform.runForPlayerLater(plugin, player, 20L) { if (player.isOnline) action() }
    }

    companion object {
        const val PERMISSION = "pluginguard.setup"
        const val MAX_REMINDERS = 3
        const val WEEK_MS = 7L * 24 * 60 * 60 * 1000
    }
}
