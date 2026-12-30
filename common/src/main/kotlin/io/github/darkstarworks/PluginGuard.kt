package io.github.darkstarworks

import io.github.darkstarworks.setup.SetupCommand
import io.github.darkstarworks.setup.SetupController
import io.github.darkstarworks.setup.SetupReminderService
import io.github.darkstarworks.setup.SetupState
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import org.bukkit.event.player.PlayerCommandSendEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.server.ServerLoadEvent
import org.bukkit.event.server.TabCompleteEvent
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class PluginGuard : JavaPlugin(), Listener {

    // Replaced whole on reload, so handlers on different Folia threads never see a half-loaded mix.
    data class Settings(
        val hideMode: String,
        val fakePlugins: List<String>,
        val bypassPermission: String,
        val protectedCommands: Set<String>,
        val commonPluginCommands: Set<String>,
        val honeypotCommands: Set<String>,
        val fakeServerBrand: String,
        val blockBukkitCommands: Boolean,
        val redirectBukkitCommands: Boolean,
        val hideTabCompletion: Boolean,
        val blockUnknownCommands: Boolean,
        val hideServerBrand: Boolean,
        val blockCommonPluginCommands: Boolean,
        val blockNamespacedCommands: Boolean,
        val aggressiveMode: Boolean,
        val hidePluginChannels: Boolean,
        val allowedPluginChannels: Set<String>,
        val logToFile: Boolean,
        val logMaxSizeBytes: Long,
        val logIndividualProbes: Boolean,
        val detectionEnabled: Boolean,
        val detectionScoreThreshold: Int,
        val detectionWindowSeconds: Int,
        val detectionAlertCooldownSeconds: Int,
        val notifyPermission: String,
        val alertCommands: List<String>,
        val discordWebhook: String,
        val setupReminder: Boolean,
        val allowedCommandsOnly: Boolean,
        val allowedCommands: Set<String>,
        val countTabRequests: Boolean,
        /** Names the owner took out of the shipped command lists. */
        val unlistedCommands: Set<String>,
    )

    @Volatile
    private lateinit var settings: Settings

    private val detector = ProbeDetector(this)
    private val commands = ServerCommands(this)
    private val packetSpoofer = PacketSpoofer(this)
    val messages = Messages(this)
    private lateinit var setupCommand: SetupCommand

    @Volatile
    private var startedUpdaterSettings: Map<String, Any?> = emptyMap()

    fun currentSettings(): Settings = settings

    // Server.getMinecraftVersion() is Paper only.
    val minecraftVersion: String
        get() = server.bukkitVersion.substringBefore('-').substringBefore(".build")

    /** Reads config.yml again and applies it to the updater and everyone's TAB list too. */
    @Synchronized
    fun applySettings() {
        settings = loadSettings()
        if (updaterSettings() != startedUpdaterSettings) startUpdater()
        for (player in server.onlinePlayers) Platform.runForPlayer(this, player) { player.updateCommands() }
    }

    private fun updaterSettings(): Map<String, Any?> = config.getConfigurationSection("update")?.getValues(true).orEmpty()

    private fun startUpdater() {
        startedUpdaterSettings = updaterSettings()
        // With update.mode off, bootstrap returns early and would leave the old updater running.
        io.github.darkstarworks.pluginpulse.PluginPulse.shutdown(this)
        io.github.darkstarworks.pluginpulse.PluginPulse.bootstrap(this)
    }

    override fun onEnable() {
        saveDefaultConfig()
        messages.reload()
        settings = loadSettings()
        server.pluginManager.registerEvents(this, this)
        if (Platform.isPaper) {
            server.pluginManager.registerEvents(PaperListener(this), this)
        } else {
            logger.warning("This server is not Paper, so the server brand, plugin channels and query answer can't be hidden.")
        }
        packetSpoofer.enable()

        val setupState = SetupState(dataFolder)
        setupCommand = SetupCommand(this, SetupController(this, setupState))
        server.pluginManager.registerEvents(SetupReminderService(this, setupState), this)
        logger.info(
            "Running on Minecraft $minecraftVersion (${ServerKind.name}). " +
                if (setupCommand.dialogTour != null) "/pluginguard setup opens as a menu." else "/pluginguard setup runs in chat."
        )

        startUpdater()
        logger.info("Hiding ${server.pluginManager.plugins.size} plugins from players.")
    }

    // Other plugins' commands are all there by now.
    @EventHandler
    fun onServerLoad(event: ServerLoadEvent) = warnAboutRealHoneypots()

    private fun warnAboutRealHoneypots() {
        for (name in settings.honeypotCommands) {
            val command = commands.find(name) ?: continue
            val owner = commands.ownerOf(command)?.let { " from $it" }.orEmpty()
            logger.warning(
                "The honeypot \"$name\" is a real command$owner on this server, so anyone who uses it sets off a warning. " +
                    "Take it out of honeypot-commands in config.yml."
            )
        }
    }

    override fun onDisable() {
        detector.forgetAll()
        packetSpoofer.disable()
        io.github.darkstarworks.pluginpulse.PluginPulse.shutdown(this)
    }

    private fun loadSettings(): Settings {
        reloadConfig()
        val hideMode = config.getString("hide-mode", "unknown-command")!!.lowercase()
        val protectedCommands = CommandRules.cleanNames(config.getStringList("protected-commands"))
        val commonPluginCommands = CommandRules.cleanNames(config.getStringList("common-plugin-commands"))
        val shipped = listOf("protected-commands", "common-plugin-commands").flatMap { config.defaults?.getStringList(it).orEmpty() }
        val webhook = config.getString("logging.detection.discord-webhook", "")!!.trim()
        return Settings(
            hideMode = if (hideMode in HIDE_MODES) hideMode else {
                logger.warning("hide-mode \"$hideMode\" in config.yml is not an option (use ${HIDE_MODES.joinToString(", ")}). Using unknown-command for now.")
                "unknown-command"
            },
            fakePlugins = config.getStringList("fake-plugins"),
            bypassPermission = config.getString("bypass-permission", "pluginguard.bypass")!!,
            protectedCommands = protectedCommands,
            commonPluginCommands = commonPluginCommands,
            honeypotCommands = CommandRules.cleanNames(config.getStringList("honeypot-commands")),
            fakeServerBrand = config.getString("fake-server-brand", "vanilla")!!,
            blockBukkitCommands = config.getBoolean("block-bukkit-commands", true),
            redirectBukkitCommands = config.getBoolean("redirect-bukkit-commands", false),
            hideTabCompletion = config.getBoolean("hide-tab-completion", true),
            blockUnknownCommands = config.getBoolean("block-unknown-commands", true),
            hideServerBrand = config.getBoolean("hide-server-brand", true),
            blockCommonPluginCommands = config.getBoolean("block-common-plugin-commands", true),
            blockNamespacedCommands = config.getBoolean("block-namespaced-commands", true),
            aggressiveMode = config.getBoolean("aggressive-mode", false),
            hidePluginChannels = config.getBoolean("hide-plugin-channels", true),
            allowedPluginChannels = config.getStringList("allowed-plugin-channels").mapTo(HashSet()) { it.trim().lowercase() },
            logToFile = config.getBoolean("logging.log-to-file", false),
            logMaxSizeBytes = config.getLong("logging.log-max-size-mb", 5L).coerceAtLeast(0L) * 1024L * 1024L,
            logIndividualProbes = config.getBoolean("logging.log-individual-probes", false),
            detectionEnabled = config.getBoolean("logging.detection.enabled", true),
            detectionScoreThreshold = config.getInt("logging.detection.score-threshold", 5).coerceAtLeast(1),
            detectionWindowSeconds = config.getInt("logging.detection.window-seconds", 60).coerceAtLeast(1),
            detectionAlertCooldownSeconds = config.getInt("logging.detection.alert-cooldown-seconds", 300).coerceAtLeast(0),
            notifyPermission = config.getString("logging.detection.notify-permission", "pluginguard.alerts")!!,
            alertCommands = config.getStringList("logging.detection.alert-commands").filter { it.isNotBlank() },
            discordWebhook = if (webhook.isEmpty() || DiscordWebhook.isValid(webhook)) webhook else {
                logger.warning("discord-webhook in config.yml is not a complete https:// address. Copy it from Discord again. Discord alerts are off until then.")
                ""
            },
            setupReminder = config.getBoolean("setup.reminder", true),
            allowedCommandsOnly = config.getBoolean("allowed-commands-only", false),
            allowedCommands = CommandRules.cleanNames(config.getStringList("allowed-commands")),
            countTabRequests = config.getBoolean("logging.detection.count-tab-requests", true),
            unlistedCommands = CommandRules.cleanNames(shipped) - protectedCommands - commonPluginCommands,
        )
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onCommandPreprocess(event: PlayerCommandPreprocessEvent) {
        val player = event.player
        val s = settings
        if (player.hasPermission(s.bypassPermission)) return

        val msg = event.message
        val baseCommand = CommandRules.baseCommandOf(msg) ?: return

        val verdict = decide(player, baseCommand, s)
        when (verdict.answer) {
            CommandRules.Answer.ALLOW -> return
            CommandRules.Answer.HIDE_MODE -> handleProtectedCommand(player, CommandRules.stripVanillaNamespace(baseCommand), msg, s)
            CommandRules.Answer.UNKNOWN -> messages.unknownCommand(player, msg)
        }
        event.isCancelled = true
        verdict.category?.let {
            detector.record(player, it, if (it == ProbeDetector.Category.HONEYPOT) "honeypot:$baseCommand" else "/$baseCommand")
        }
    }

    private fun decide(player: Player, label: String, s: Settings) =
        CommandRules.decide(label, s) { commands.facts(label, player::hasPermission) }

    // Late, so names other plugins add are filtered too.
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onCommandSend(event: PlayerCommandSendEvent) {
        val s = settings
        if (!s.hideTabCompletion) return
        if (event.player.hasPermission(s.bypassPermission)) return
        event.commands.removeIf { isHiddenCommand(event.player, it.lowercase(), s) }
    }

    // Argument suggestions ("/version " lists every plugin). A modified client can ask even for a
    // hidden command. Paper sends these through AsyncTabCompleteEvent instead; this covers Spigot.
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onTabComplete(event: TabCompleteEvent) {
        if (hidesSuggestionsFor(event.sender, event.buffer)) {
            event.completions = mutableListOf()
            event.isCancelled = true
        }
    }

    fun hidesSuggestionsFor(sender: CommandSender, buffer: String): Boolean {
        val label = hiddenArgumentsOf(sender, buffer) ?: return false
        if (Platform.isPaper && settings.countTabRequests) {
            val category = decide(sender as Player, label, settings).category
            if (category != null) detector.record(sender, category, "TAB /$label", once = true)
        }
        return true
    }

    /** The hidden command whose arguments [buffer] asks for, or null. */
    private fun hiddenArgumentsOf(sender: CommandSender, buffer: String): String? {
        if (sender !is Player) return null
        val label = CommandRules.baseCommandOf(buffer) ?: return null
        // Completing the command name itself is filtered in PaperListener.onSendSuggestions, or in PacketSpoofer on Spigot.
        if (buffer.removePrefix("/").trimStart().none { it.isWhitespace() }) return null
        return label.takeIf { hidesFromTab(sender, it) }
    }

    /** Called when [player]'s game asked for command names and some had to be taken out of the answer. */
    fun onNamesRequested(player: Player, buffer: String) {
        if (!settings.countTabRequests) return
        val (category, label) = CommandRules.tabProbe(CommandRules.baseCommandOf(buffer).orEmpty())
        detector.record(player, category, label, once = true)
    }

    /** Whether [label] stays out of [player]'s TAB list. */
    fun hidesFromTab(player: Player, label: String): Boolean {
        val s = settings
        return s.hideTabCompletion && !player.hasPermission(s.bypassPermission) && isHiddenCommand(player, label.lowercase(), s)
    }

    private fun isHiddenCommand(player: Player, label: String, s: Settings): Boolean =
        CommandRules.worksUnseen(label, s) || decide(player, label, s).answer != CommandRules.Answer.ALLOW

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        detector.prune()
    }

    private fun handleProtectedCommand(player: Player, command: String, msg: String, s: Settings) {
        when (command) {
            "plugins", "pl" -> handlePluginsCommand(player, msg, s)
            "version", "ver", "about" -> handleVersionCommand(player, msg, s)
            "help", "?" -> handleSimpleCommand(player, msg, s, "fake-help")
            "icanhasbukkit" -> handleSimpleCommand(player, msg, s, "fake-icanhasbukkit")
            // Commands the owner added: there is no fake answer for these.
            else -> if (s.hideMode == "permission-denied") messages.permissionDenied(player) else messages.unknownCommand(player, msg)
        }
    }

    private fun handlePluginsCommand(player: Player, msg: String, s: Settings) {
        when (s.hideMode) {
            "empty" -> messages.send(player, "empty-plugin-list")
            "fake-list" -> {
                val plugins = s.fakePlugins.ifEmpty { listOf("ServerCore", "WorldManager") }
                messages.send(player, "fake-plugin-list", "count" to plugins.size, "plugins" to plugins.joinToString(", "))
            }
            "permission-denied" -> messages.permissionDenied(player)
            else -> messages.unknownCommand(player, msg)
        }
    }

    private fun handleVersionCommand(player: Player, msg: String, s: Settings) {
        when (s.hideMode) {
            "fake-list" -> messages.send(player, "fake-version", "brand" to FakeBrand.besidePlugins(s.fakeServerBrand), "version" to minecraftVersion)
            "empty" -> messages.send(player, "version-disabled")
            "permission-denied" -> messages.permissionDenied(player)
            else -> messages.unknownCommand(player, msg)
        }
    }

    private fun handleSimpleCommand(player: Player, msg: String, s: Settings, key: String) {
        when (s.hideMode) {
            "empty", "fake-list" -> messages.send(player, key)
            "permission-denied" -> messages.permissionDenied(player)
            else -> messages.unknownCommand(player, msg)
        }
    }

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<String>): Boolean {
        if (!command.name.equals("pluginguard", ignoreCase = true)) return false

        if (!sender.hasPermission("pluginguard.reload")) {
            messages.send(sender, "no-permission")
            return true
        }

        when (args.firstOrNull()?.lowercase()) {
            null -> messages.send(sender, "help")
            "reload" -> {
                val broken = brokenFile()
                if (broken != null) {
                    messages.send(sender, "reload-failed", "file" to broken)
                    return true
                }
                applySettings()
                messages.reload()
                warnAboutRealHoneypots()
                messages.send(sender, "reloaded")
            }
            "setup" -> setupCommand.execute(sender, args.drop(1))
            "update" -> io.github.darkstarworks.pluginpulse.PluginPulse.handleUpdateCommand(
                this, sender, args.copyOfRange(1, args.size)
            )
            "status" -> {
                val s = settings
                val word = { on: Boolean -> MessageText.Colored(messages.word(on)) }
                val phrase = { key: String -> MessageText.Colored(messages.colored(key) ?: key) }
                val inGame = packetSpoofer.isWorking
                messages.send(
                    sender, "status",
                    "plugins" to server.pluginManager.plugins.size,
                    "hide-mode" to s.hideMode,
                    "tab" to word(s.hideTabCompletion),
                    "brand" to when {
                        !s.hideServerBrand -> phrase("status-real-brand")
                        inGame -> s.fakeServerBrand
                        else -> phrase("status-not-working")
                    },
                    "channels" to if (s.hidePluginChannels && !inGame) phrase("status-not-working") else word(s.hidePluginChannels),
                    "block-bukkit" to word(s.blockBukkitCommands),
                    "block-namespaced" to word(s.blockNamespacedCommands),
                    "block-common" to word(s.blockCommonPluginCommands),
                    "block-unknown" to word(s.blockUnknownCommands),
                    "aggressive" to word(s.aggressiveMode),
                    "allowed-only" to word(s.allowedCommandsOnly),
                    "detection" to word(s.detectionEnabled),
                    "honeypots" to s.honeypotCommands.size,
                    "alert-commands" to s.alertCommands.size,
                    "discord" to word(s.discordWebhook.isNotEmpty()),
                    "file-log" to word(s.logToFile),
                )
            }
            "test" -> showTest(sender, args.drop(1).joinToString(" "))
            "test-discord" -> detector.testWebhook { problem ->
                if (problem == null) messages.send(sender, "discord-sent") else messages.send(sender, "discord-failed", "problem" to problem)
            }
            "history" -> showHistory(sender, args.getOrNull(1))
            else -> messages.send(sender, "unknown-subcommand")
        }
        return true
    }

    /** The first settings file that can't be read, or null. Bukkit would use the shipped settings in its place. */
    private fun brokenFile(): String? = listOf("config.yml", "messages.yml").firstOrNull { name ->
        val file = File(dataFolder, name)
        if (!file.exists()) return@firstOrNull false
        try {
            YamlConfiguration().load(file)
            false
        } catch (e: Exception) {
            logger.warning("$name can't be read, so nothing was reloaded: ${e.message}")
            true
        }
    }

    /** What a player without any extra permissions gets for [typed]. */
    private fun showTest(sender: CommandSender, typed: String) {
        val label = CommandRules.baseCommandOf(typed) ?: return messages.send(sender, "test-usage")
        val s = settings
        val has = { node: String -> server.pluginManager.getPermission(node)?.default?.getValue(false) ?: false }
        val verdict = CommandRules.decide(label, s) { commands.facts(label, has) }
        val command = commands.find(label)
        val usable = command != null && commands.permitted(command, has)
        val works = usable && verdict.answer == CommandRules.Answer.ALLOW
        val inTab = if (s.hideTabCompletion) works && !CommandRules.worksUnseen(label, s) else usable
        val clean = CommandRules.stripVanillaNamespace(label)
        val answer = when {
            works -> "test-works"
            verdict.answer == CommandRules.Answer.HIDE_MODE && (clean in ANSWERED_COMMANDS || s.hideMode == "permission-denied") ->
                "setup.steps.hide-mode.options.${s.hideMode}"
            verdict.answer != CommandRules.Answer.ALLOW -> "test-hidden"
            command == null -> "test-missing"
            else -> "test-not-allowed"
        }
        messages.send(
            sender, "test",
            "command" to label,
            "answer" to MessageText.Colored(messages.colored(answer) ?: answer),
            "tab" to MessageText.Colored(messages.word(inTab)),
            "points" to if (s.detectionEnabled) verdict.category?.weight ?: 0 else 0,
            "threshold" to s.detectionScoreThreshold,
        )
    }

    private fun showHistory(sender: CommandSender, name: String?) {
        val uuid = name?.let { detector.history.find(it) }
        val entries = when {
            name == null -> detector.history.latest(HISTORY_LINES)
            uuid == null -> emptyList()
            else -> detector.history.of(uuid, HISTORY_LINES)
        }
        if (entries.isEmpty()) {
            return if (name == null) messages.send(sender, "history-none") else messages.send(sender, "history-none-player", "player" to name)
        }
        if (uuid == null) messages.send(sender, "history-title")
        else messages.send(
            sender, "history-title-player",
            "player" to entries.last().player, "score" to detector.currentScore(uuid), "threshold" to settings.detectionScoreThreshold,
        )
        for (e in entries) {
            messages.send(
                sender, "history-line",
                "time" to HISTORY_TIME.format(Instant.ofEpochMilli(e.timestampMs)), "player" to e.player, "tried" to e.label, "points" to e.points,
            )
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<String>): List<String> {
        if (!command.name.equals("pluginguard", ignoreCase = true)) return emptyList()
        if (!sender.hasPermission("pluginguard.reload")) return emptyList()
        if (args.size == 1) {
            return listOf("reload", "status", "setup", "test", "test-discord", "history", "update").filter {
                it.startsWith(args[0].lowercase()) && (it != "setup" || sender.hasPermission(SetupReminderService.PERMISSION))
            }
        }
        if (args.size == 2 && args[0].equals("setup", ignoreCase = true)) {
            return listOf("continue").filter { it.startsWith(args[1].lowercase()) }
        }
        if (args.size == 2 && args[0].equals("history", ignoreCase = true)) {
            return detector.history.names().filter { it.startsWith(args[1], ignoreCase = true) }
        }
        if (args.size == 2 && args[0].equals("update", ignoreCase = true)) {
            return listOf("check", "download", "restore", "ignore", "unignore", "status")
                .filter { it.startsWith(args[1].lowercase()) }
        }
        return emptyList()
    }

    private companion object {
        val HIDE_MODES = listOf("unknown-command", "empty", "fake-list", "permission-denied")

        // The protected commands that have an answer of their own for each hide-mode.
        val ANSWERED_COMMANDS = setOf("plugins", "pl", "version", "ver", "about", "help", "?", "icanhasbukkit")

        const val HISTORY_LINES = 10
        val HISTORY_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneId.systemDefault())
    }
}
