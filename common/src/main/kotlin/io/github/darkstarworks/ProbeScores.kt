package io.github.darkstarworks

import java.util.ArrayDeque
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Every player's recent probes and last warning. Kept when they leave, so rejoining resets nothing. */
class ProbeScores {

    private class Hit(val timestampMs: Long, val weight: Int, val label: String)

    // Only touched inside trackers.compute, which locks per player.
    private class Tracker {
        val hits: ArrayDeque<Hit> = ArrayDeque()
        var lastAlertMs: Long? = null
    }

    class Alert(val score: Int, val ageSeconds: Int, val labels: List<String>)

    private val trackers = ConcurrentHashMap<UUID, Tracker>()

    val size: Int get() = trackers.size

    /** Adds a probe; returns the warning to give, or null if none is due. */
    fun add(uuid: UUID, label: String, weight: Int, now: Long, threshold: Int, windowMs: Long, cooldownMs: Long): Alert? {
        var alert: Alert? = null
        trackers.compute(uuid) { _, existing ->
            val tracker = existing ?: Tracker()
            val hits = tracker.hits
            while (hits.isNotEmpty() && hits.peekFirst().timestampMs < now - windowMs) hits.pollFirst()
            hits.addLast(Hit(now, weight, label))

            val score = hits.sumOf { it.weight }
            val last = tracker.lastAlertMs
            if (score >= threshold && (last == null || now - last >= cooldownMs)) {
                tracker.lastAlertMs = now
                val age = ((now - hits.peekFirst().timestampMs) / 1000L).toInt()
                alert = Alert(score, age, hits.toList().takeLast(6).map { it.label })
            }
            tracker
        }
        return alert
    }

    /** The points [uuid] has right now. */
    fun score(uuid: UUID, now: Long, windowMs: Long): Int = read(uuid, now, windowMs) { hits -> hits.sumOf { it.weight } } ?: 0

    /** Whether [uuid] already has points for [label]. */
    fun counted(uuid: UUID, label: String, now: Long, windowMs: Long): Boolean =
        read(uuid, now, windowMs) { hits -> hits.any { it.label == label } } ?: false

    private fun <T> read(uuid: UUID, now: Long, windowMs: Long, get: (List<Hit>) -> T): T? {
        var result: T? = null
        trackers.computeIfPresent(uuid) { _, t ->
            result = get(t.hits.filter { it.timestampMs >= now - windowMs })
            t
        }
        return result
    }

    /** Forgets players whose probes and warning have both run out. */
    fun prune(now: Long, windowMs: Long, cooldownMs: Long) {
        for (uuid in trackers.keys) {
            trackers.computeIfPresent(uuid) { _, t ->
                val probesOver = t.hits.isEmpty() || t.hits.peekLast().timestampMs < now - windowMs
                val cooldownOver = t.lastAlertMs.let { it == null || now - it >= cooldownMs }
                if (probesOver && cooldownOver) null else t
            }
        }
    }

    fun clear() = trackers.clear()
}
