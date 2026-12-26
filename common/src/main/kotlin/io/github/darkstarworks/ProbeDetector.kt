package io.github.darkstarworks

import org.bukkit.entity.Player
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

/** Scores each player's probes over a sliding window and warns staff past the threshold. */
class ProbeDetector(private val plugin: PluginGuard) {

    enum class Category(val weight: Int) { HIGH(3), MEDIUM(2), LOW(1), HONEYPOT(5) }

    val history = ProbeHistory()
    private val scores = ProbeScores()
    private val fileLock = Any()
    private val http: HttpClient by lazy {
        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
    }

    private val timestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())

    /** Clears out players whose probes no longer count. */
    fun prune() {
        val s = plugin.currentSettings()
        scores.prune(System.currentTimeMillis(), s.detectionWindowSeconds * 1000L, s.detectionAlertCooldownSeconds * 1000L)
    }

    fun forgetAll() = scores.clear()

    fun currentScore(uuid: UUID): Int =
        scores.score(uuid, System.currentTimeMillis(), plugin.currentSettings().detectionWindowSeconds * 1000L)

    /**
     * Records a probe by [player]; [label] is what they typed, e.g. "/pl" or "honeypot:opme".
     * With [once], the same label counts a single time within the window.
     */
    fun record(player: Player, category: Category, label: String, once: Boolean = false) {
        val s = plugin.currentSettings()
        val now = System.currentTimeMillis()
        if (once && (!s.detectionEnabled || scores.counted(player.uniqueId, label, now, s.detectionWindowSeconds * 1000L))) return
        history.add(player.uniqueId, player.name, label, category.weight, now)

        if (s.logIndividualProbes) {
            plugin.logger.info("${player.name} tried $label (${category.weight} points)")
        }

        if (s.logToFile) {
            val line = "${timestampFormatter.format(Instant.now())} ${player.name} ${player.uniqueId} [${category.name.lowercase()}] $label"
            Platform.runAsync(plugin) { appendToFile(line, s.logMaxSizeBytes) }
        }

        if (!s.detectionEnabled) return

        val alert = scores.add(
            player.uniqueId, label, category.weight, now,
            threshold = s.detectionScoreThreshold,
            windowMs = s.detectionWindowSeconds * 1000L,
            cooldownMs = s.detectionAlertCooldownSeconds * 1000L,
        )
        if (alert != null) dispatchAlert(player, alert.score, alert.ageSeconds, alert.labels, s)
    }

    private fun dispatchAlert(player: Player, score: Int, ageSec: Int, labels: List<String>, s: PluginGuard.Settings) {
        val labelText = labels.joinToString(", ")
        plugin.logger.warning("${player.name} looks like they are searching for your plugins (score $score in $ageSec seconds): $labelText")

        val name = player.name
        val uuid = player.uniqueId
        Platform.runGlobal(plugin) {
            for (online in plugin.server.onlinePlayers) {
                if (online.hasPermission(s.notifyPermission)) {
                    plugin.messages.send(online, "alert", "player" to name, "score" to score, "seconds" to ageSec, "tried" to labelText)
                }
            }
            for (template in s.alertCommands) {
                val cmd = AlertCommands.fill(template, name, uuid, score)
                if (cmd == null) {
                    plugin.logger.warning(
                        "Didn't run the alert command \"$template\", because the name \"$name\" could make it hit another player. " +
                            "If the command also takes a UUID, use %uuid% instead of %player%."
                    )
                    continue
                }
                try {
                    plugin.server.dispatchCommand(plugin.server.consoleSender, cmd)
                } catch (e: Exception) {
                    plugin.logger.warning("The alert command \"$cmd\" didn't work: ${e.message}")
                }
            }
        }

        if (s.discordWebhook.isNotEmpty()) {
            val text = "**$name** (`$uuid`) looks like they are searching for your plugins: score $score in $ageSec seconds.\nTried: `${labelText.replace('`', '\'')}`"
            Platform.runAsync(plugin) { postWebhook(s.discordWebhook, text)?.let { plugin.logger.warning(it) } }
        }
    }

    /** Posts a test message; [done] gets what went wrong, or null. */
    fun testWebhook(done: (String?) -> Unit) {
        val url = plugin.currentSettings().discordWebhook
        if (url.isEmpty()) return done("There is no working discord-webhook in config.yml.")
        Platform.runAsync(plugin) {
            val problem = postWebhook(url, "This is a test. Warnings from PluginGuard will show up here.")
            Platform.runGlobal(plugin) { done(problem) }
        }
    }

    /** Returns what went wrong, or null. */
    private fun postWebhook(url: String, content: String): String? {
        // allowed_mentions stops a typed "@everyone" in a command from pinging the channel.
        val body = """{"username":"PluginGuard","content":${jsonString(content)},"allowed_mentions":{"parse":[]}}"""
        return try {
            val req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build()
            val res = http.send(req, HttpResponse.BodyHandlers.discarding())
            if (res.statusCode() in 200..299) null else DiscordWebhook.problem(res.statusCode())
        } catch (e: Exception) {
            "Could not reach Discord: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    private fun jsonString(s: String): String = buildString {
        append('"')
        for (c in s) when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '\n' -> append("\\n")
            c < ' ' -> append(String.format("\\u%04x", c.code))
            else -> append(c)
        }
        append('"')
    }

    private fun appendToFile(line: String, maxBytes: Long) {
        synchronized(fileLock) {
            try {
                val dir: Path = plugin.dataFolder.toPath()
                Files.createDirectories(dir)
                val file = dir.resolve("probes.log")
                if (maxBytes > 0 && Files.exists(file) && Files.size(file) >= maxBytes) {
                    Files.move(file, dir.resolve("probes.old.log"), StandardCopyOption.REPLACE_EXISTING)
                }
                Files.writeString(file, line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND)
            } catch (e: IOException) {
                plugin.logger.warning("Could not write to probes.log: ${e.message}")
            }
        }
    }
}
