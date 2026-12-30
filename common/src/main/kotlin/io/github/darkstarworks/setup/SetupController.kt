package io.github.darkstarworks.setup

import io.github.darkstarworks.PluginGuard
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The engine behind `/pluginguard setup`, shared by the Dialog and chat tours: each admin's
 * position, and applying a change to config.yml (Bukkit keeps the file's comments), after which
 * the settings are read again so the change works straight away.
 */
class SetupController(
    private val plugin: PluginGuard,
    val state: SetupState,
) {
    // In memory; saved only on Pause. Closing the window with Escape leaves the place here.
    private val progress = ConcurrentHashMap<UUID, Int>()

    val stepCount: Int get() = SetupCatalog.count
    fun stepAt(index: Int): SetupStep? = SetupCatalog.stepAt(index)
    fun currentIndex(uuid: UUID): Int = progress[uuid] ?: 0

    /** Whether this admin is still at [index], so a second click in the same window does nothing. */
    fun isAt(uuid: UUID, index: Int): Boolean = progress[uuid] == index

    fun jumpTo(uuid: UUID, index: Int) { progress[uuid] = index.coerceIn(0, SetupCatalog.count - 1) }

    /** Begin (or restart) at the first step; ends the first-time reminders. */
    fun start(uuid: UUID) {
        progress[uuid] = 0
        markTouched()
    }

    /** Resume where this admin left off; returns the step to show (0 if none). */
    fun resume(uuid: UUID): Int {
        val idx = (progress[uuid] ?: state.pausedIndex(uuid) ?: 0).coerceIn(0, SetupCatalog.count - 1)
        progress[uuid] = idx
        state.clearPaused(uuid)
        markTouched()
        return idx
    }

    fun canContinue(uuid: UUID): Boolean = progress.containsKey(uuid) || state.pausedIndex(uuid) != null

    /** The next step, or null when the tour is done. */
    fun advance(uuid: UUID): Int? {
        val next = currentIndex(uuid) + 1
        if (next >= SetupCatalog.count) {
            return null
        }
        progress[uuid] = next
        return next
    }

    fun back(uuid: UUID): Int {
        val prev = (currentIndex(uuid) - 1).coerceAtLeast(0)
        progress[uuid] = prev
        return prev
    }

    fun pause(uuid: UUID) {
        state.setPaused(uuid, currentIndex(uuid))
        progress.remove(uuid)
    }

    fun stop(uuid: UUID) {
        progress.remove(uuid)
        state.clearPaused(uuid)
        // One gentle nudge a week from now.
        if (!state.completed && state.followUpEpoch == 0L) {
            state.scheduleFollowUp(uuid, System.currentTimeMillis() + SetupReminderService.WEEK_MS)
        }
    }

    fun finish(uuid: UUID) {
        progress.remove(uuid)
        state.clearPaused(uuid)
        state.completed = true
    }

    fun applyToggle(path: String, enabled: Boolean) = apply(path, enabled)

    fun applyChoice(path: String, value: Any) = apply(path, value)

    /** False if config.yml couldn't be changed; the reason is in the console. */
    private fun apply(path: String, value: Any): Boolean = synchronized(plugin) {
        try {
            plugin.saveDefaultConfig()
            ConfigFile.set(File(plugin.dataFolder, "config.yml"), path, value)
        } catch (e: Exception) {
            plugin.logger.warning("The setup tour couldn't change config.yml: ${e.message}")
            return false
        }
        plugin.applySettings()
        return true
    }

    fun isEnabled(path: String, default: Boolean): Boolean = synchronized(plugin) { plugin.config.getBoolean(path, default) }

    /** The "Currently:" text of a choice: the matching button's words, or the raw value. */
    fun currentLabel(step: SetupStep.Choice): String {
        val value = synchronized(plugin) { plugin.config.get(step.configPath) }?.toString() ?: return "-"
        val option = step.options.firstOrNull { it.optionId.equals(value, ignoreCase = true) }
        return option?.let { plugin.messages.colored(it.labelKey) } ?: value
    }

    fun markTouched() { if (!state.touched) state.touched = true }
}
