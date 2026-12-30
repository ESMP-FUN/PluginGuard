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

    /** A probe that counted, with the warning to give if one is due. */
    class Added(val alert: Alert?)

    class Alert(val score: Int, val ageSeconds: Int, val labels: List<String>)

    private val trackers = ConcurrentHashMap<UUID, Tracker>()

    val size: Int get() = trackers.size

    /** Adds a probe; null if [once] is on and the same label already counts. */
    fun add(
        uuid: UUID, label: String, weight: Int, now: Long, threshold: Int, windowMs: Long, cooldownMs: Long, once: Boolean = false,
    ): Added? {
        var added: Added? = null
        trackers.compute(uuid) { _, existing ->
            val tracker = existing ?: Tracker()
            val hits = tracker.hits
            while (hits.isNotEmpty() && hits.peekFirst().timestampMs < now - windowMs) hits.pollFirst()
            if (once && hits.any { it.label == label }) return@compute tracker
            hits.addLast(Hit(now, weight, label))

            val score = hits.sumOf { it.weight }
            val last = tracker.lastAlertMs
            var alert: Alert? = null
            if (score >= threshold && (last == null || now - last >= cooldownMs)) {
                tracker.lastAlertMs = now
                val age = ((now - hits.peekFirst().timestampMs) / 1000L).toInt()
                alert = Alert(score, age, hits.toList().takeLast(6).map { it.label })
            }
            added = Added(alert)
            tracker
        }
        return added
    }

    /** The points [uuid] has right now. */
    fun score(uuid: UUID, now: Long, windowMs: Long): Int {
        var score = 0
        trackers.computeIfPresent(uuid) { _, t ->
            score = t.hits.filter { it.timestampMs >= now - windowMs }.sumOf { it.weight }
            t
        }
        return score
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
