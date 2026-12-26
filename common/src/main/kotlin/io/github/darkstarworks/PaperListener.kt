package io.github.darkstarworks

import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent
import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent
import com.destroystokyo.paper.event.server.GS4QueryEvent
import com.destroystokyo.paper.event.server.PaperServerListPingEvent
import com.mojang.brigadier.suggestion.Suggestions
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Paper-only events, kept apart so Spigot never resolves these classes. */
class PaperListener(private val plugin: PluginGuard) : Listener {

    @EventHandler(priority = EventPriority.LOW)
    fun onServerListPing(event: PaperServerListPingEvent) {
        val s = plugin.currentSettings()
        if (!s.hideServerBrand) return
        event.version = FakeBrand.serverListVersion(s.fakeServerBrand, plugin.minecraftVersion)
    }

    // The query port (enable-query in server.properties) answers with the full plugin list and
    // server software to anyone who asks, no login needed.
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onQuery(event: GS4QueryEvent) {
        val s = plugin.currentSettings()
        val builder = event.response.toBuilder().clearPlugins()
        if (s.hideServerBrand) builder.serverVersion(FakeBrand.querySoftware(s.fakeServerBrand))
        event.response = builder.build()
    }

    // See PluginGuard.onTabComplete.
    @EventHandler(priority = EventPriority.LOWEST)
    fun onAsyncTabComplete(event: AsyncTabCompleteEvent) {
        if (event.isCommand && plugin.hidesSuggestionsFor(event.sender, event.buffer)) {
            event.completions = mutableListOf()
            event.isHandled = true
            event.isCancelled = true
        }
    }

    // The game completes command names from the list it was sent, but a modified client can ask the
    // server for them, and the server then answers with every command.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onSendSuggestions(event: AsyncPlayerSendSuggestionsEvent) {
        val suggestions = event.suggestions
        if (!CommandRules.completesCommandName(event.buffer, suggestions.range.start)) return
        val shown = suggestions.list.filterNot { plugin.hidesFromTab(event.player, it.text.removePrefix("/")) }
        if (shown.size == suggestions.list.size) return
        event.suggestions = Suggestions(suggestions.range, shown)
        plugin.onNamesRequested(event.player, event.buffer)
    }
}
