package io.github.darkstarworks.setup

import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.util.UUID

/**
 * Saved tour progress in `setup-state.yml` (not config.yml, so no comments to keep):
 * whether the tour was touched or finished, the reminder counters, and each admin's
 * paused step so `/pluginguard setup continue` works across restarts. On Folia several
 * players' threads use it at once.
 */
class SetupState(private val dataFolder: File) {

    private val file = File(dataFolder, FILE_NAME)
    private val cfg = YamlConfiguration().apply { if (file.exists()) runCatching { load(file) } }

    /** Once true (the tour was opened), the first-time reminders stop for good. */
    var touched: Boolean
        @Synchronized get() = cfg.getBoolean("touched", false)
        @Synchronized set(v) { cfg.set("touched", v); save() }

    val reminderCount: Int
        @Synchronized get() = cfg.getInt("reminder.count", 0)

    private val lastReminderEpoch: Long
        get() = cfg.getLong("reminder.last-epoch", 0L)

    var completed: Boolean
        @Synchronized get() = cfg.getBoolean("completed", false)
        @Synchronized set(v) { cfg.set("completed", v); save() }

    /** When the one "you started but didn't finish" nudge is due (epoch ms). 0 = none. */
    val followUpEpoch: Long
        @Synchronized get() = cfg.getLong("follow-up-epoch", 0L)

    @Synchronized
    fun scheduleFollowUp(uuid: UUID, at: Long) {
        cfg.set("follow-up-epoch", at)
        cfg.set("follow-up-for", uuid.toString())
        save()
    }

    private var followUpShown: Boolean
        get() = cfg.getBoolean("follow-up-shown", false)
        set(v) { cfg.set("follow-up-shown", v); save() }

    /** Uses up one first-time reminder; false if none is due, for example because another admin just got it. */
    @Synchronized
    fun takeReminder(now: Long, max: Int, intervalMs: Long): Boolean {
        val count = cfg.getInt("reminder.count", 0)
        if (touched || count >= max || now - lastReminderEpoch < intervalMs) return false
        cfg.set("reminder.count", count + 1)
        cfg.set("reminder.last-epoch", now)
        save()
        return true
    }

    /** Uses up the follow-up reminder; false if it isn't due or somebody else stopped the tour. */
    @Synchronized
    fun takeFollowUp(uuid: UUID, now: Long): Boolean {
        if (followUpEpoch == 0L || followUpShown || now < followUpEpoch) return false
        // Older files don't say who stopped it.
        if (cfg.getString("follow-up-for", uuid.toString()) != uuid.toString()) return false
        followUpShown = true
        return true
    }

    @Synchronized
    fun pausedIndex(uuid: UUID): Int? =
        if (cfg.contains("paused.$uuid")) cfg.getInt("paused.$uuid") else null

    @Synchronized
    fun setPaused(uuid: UUID, index: Int) { cfg.set("paused.$uuid", index); save() }

    @Synchronized
    fun clearPaused(uuid: UUID) { cfg.set("paused.$uuid", null); save() }

    private fun save() {
        runCatching {
            if (!dataFolder.exists()) dataFolder.mkdirs()
            cfg.save(file)
        }
    }

    companion object {
        const val FILE_NAME = "setup-state.yml"
    }
}
