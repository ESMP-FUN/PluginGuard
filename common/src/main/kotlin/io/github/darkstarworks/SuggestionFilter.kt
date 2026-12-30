package io.github.darkstarworks

import java.lang.reflect.RecordComponent

/**
 * Takes hidden command names out of the TAB answer a server sends. Spigot has no event for that answer,
 * so it is done on the packet itself.
 */
object SuggestionFilter {

    const val PACKET = "ClientboundCommandSuggestionsPacket"

    /** A replacement for [packet], or null to leave it as it is. */
    fun filter(packet: Any, hidden: (String) -> Boolean): Any? {
        val components = packet.javaClass.recordComponents ?: return null
        val values = components.map { read(it, packet) }
        val start = values[components.indexOfFirst { it.name == "start" }] as Int
        // An argument starts after the slash, a name and a space at the earliest.
        if (start > 1) return null

        val listIndex = components.indexOfFirst { it.name == "suggestions" }
        val all = values[listIndex] as List<*>
        val shown = all.filterNot { hidden(textOf(it!!).removePrefix("/")) }
        if (shown.size == all.size) return null

        val args = values.toMutableList()
        args[listIndex] = shown
        val ctor = packet.javaClass.getDeclaredConstructor(*components.map { it.type }.toTypedArray())
        ctor.isAccessible = true
        return ctor.newInstance(*args.toTypedArray())
    }

    private fun textOf(entry: Any): String = read(entry.javaClass.recordComponents.first { it.name == "text" }, entry) as String

    private fun read(component: RecordComponent, record: Any): Any? {
        component.accessor.isAccessible = true
        return component.accessor.invoke(record)
    }
}
