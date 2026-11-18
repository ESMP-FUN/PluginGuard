package io.github.darkstarworks

import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin

/** Scheduling that works on Paper, Folia and plain Spigot. */
object Platform {

    /** True on Paper and its forks: region schedulers and Adventure are available. */
    val isPaper: Boolean = try {
        Class.forName("io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler")
        Class.forName("net.kyori.adventure.audience.Audience")
        true
    } catch (_: ClassNotFoundException) {
        false
    }

    fun runGlobal(plugin: Plugin, task: Runnable) {
        if (isPaper) plugin.server.globalRegionScheduler.execute(plugin, task)
        else plugin.server.scheduler.runTask(plugin, task)
    }

    fun runGlobalLater(plugin: Plugin, delayTicks: Long, task: Runnable) {
        if (isPaper) plugin.server.globalRegionScheduler.runDelayed(plugin, { task.run() }, delayTicks)
        else plugin.server.scheduler.runTaskLater(plugin, task, delayTicks)
    }

    /** On the player's own thread on Folia; dropped if they leave first. */
    fun runForPlayer(plugin: Plugin, player: Player, task: Runnable) {
        if (isPaper) player.scheduler.run(plugin, { task.run() }, null)
        else plugin.server.scheduler.runTask(plugin, task)
    }

    fun runForPlayerLater(plugin: Plugin, player: Player, delayTicks: Long, task: Runnable) {
        if (isPaper) player.scheduler.runDelayed(plugin, { task.run() }, null, delayTicks)
        else plugin.server.scheduler.runTaskLater(plugin, task, delayTicks)
    }

    fun runAsync(plugin: Plugin, task: Runnable) {
        if (isPaper) plugin.server.asyncScheduler.runNow(plugin) { task.run() }
        else plugin.server.scheduler.runTaskAsynchronously(plugin, task)
    }
}

/** Which kind of server this is, for the startup log. */
object ServerKind {
    val name: String = when {
        hasClass("io.papermc.paper.threadedregions.RegionizedServer") -> "Folia"
        Platform.isPaper -> "Paper"
        else -> "Spigot"
    }

    private fun hasClass(name: String): Boolean =
        runCatching { Class.forName(name, false, ServerKind::class.java.classLoader) }.isSuccess
}
