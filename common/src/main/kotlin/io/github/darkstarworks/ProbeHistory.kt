package io.github.darkstarworks

import java.util.ArrayDeque
import java.util.UUID

/** The latest attempts since the server started, for /pluginguard history. */
class ProbeHistory(private val maxPlayers: Int = 100, private val maxPerPlayer: Int = 20) {

    class Entry(val player: String, val timestampMs: Long, val label: String, val points: Int)

    private class Person(var name: String) {
        val entries = ArrayDeque<Entry>()
    }

    // Longest inactive first, so that player is the one to go when it is full.
    private val people = LinkedHashMap<UUID, Person>(16, 0.75f, true)

    @Synchronized
    fun add(uuid: UUID, player: String, label: String, points: Int, now: Long) {
        val person = people.getOrPut(uuid) { Person(player) }
        person.name = player
        person.entries.addLast(Entry(player, now, label, points))
        if (person.entries.size > maxPerPlayer) person.entries.removeFirst()
        if (people.size > maxPlayers) people.remove(people.keys.first())
    }

    /** The last [count] attempts of everybody, oldest first. */
    @Synchronized
    fun latest(count: Int): List<Entry> = people.values.flatMap { it.entries }.sortedBy { it.timestampMs }.takeLast(count)

    /** The last [count] attempts of one player, oldest first; empty if there are none. */
    @Synchronized
    fun of(uuid: UUID, count: Int): List<Entry> =
        people.entries.firstOrNull { it.key == uuid }?.value?.entries?.toList()?.takeLast(count).orEmpty()

    /** The player seen last under this name. */
    @Synchronized
    fun find(player: String): UUID? = people.entries.lastOrNull { it.value.name.equals(player, ignoreCase = true) }?.key

    @Synchronized
    fun names(): List<String> = people.values.map { it.name }
}
