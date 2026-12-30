package io.github.darkstarworks

/** Which commands are hidden, decided from their names and the settings alone. */
object CommandRules {

    /** The command name of a chat line, lowercased, without the slash; null if there is none. */
    fun baseCommandOf(line: String): String? {
        var start = if (line.startsWith('/')) 1 else 0
        // "/  plugins" is still routed by some dispatchers, so skip padding after the slash.
        while (start < line.length && line[start].isWhitespace()) start++
        var end = start
        while (end < line.length && !line[end].isWhitespace()) end++
        return if (start >= end) null else line.substring(start, end).lowercase()
    }

    fun stripVanillaNamespace(label: String): String = when {
        label.startsWith("bukkit:") -> label.substring(7)
        label.startsWith("minecraft:") -> label.substring(10)
        else -> label
    }

    /** Command names as people write them in config.yml: a slash, spaces and capitals don't matter. */
    fun cleanNames(names: List<String>): Set<String> =
        names.map { it.trim().removePrefix("/").lowercase() }.filterTo(HashSet()) { it.isNotEmpty() }

    /** Whether a protected command gets the hide-mode answer; if not, it gets "Unknown command". */
    fun givesHideModeAnswer(label: String, s: PluginGuard.Settings): Boolean =
        label == stripVanillaNamespace(label) || !s.blockBukkitCommands || s.redirectBukkitCommands

    /** [label] as it goes into chat, logs and Discord: a modified game can send thousands of characters, or invisible ones. */
    fun shownLabel(label: String): String {
        val clean = label.take(MAX_SHOWN).map { if (it.category in UNPRINTABLE) '?' else it }.joinToString("")
        return if (label.length > MAX_SHOWN) "$clean..." else clean
    }

    /** The points for typing a protected command, or null if it is no probe. */
    fun protectedCategory(label: String): ProbeDetector.Category? = when {
        label != stripVanillaNamespace(label) || label == "icanhasbukkit" -> ProbeDetector.Category.HIGH
        // Typed legitimately far too often to count.
        label == "help" || label == "?" -> null
        else -> ProbeDetector.Category.MEDIUM
    }

    /** What is known about a command that exists on the server, for one player. */
    class Facts(
        /** The command's own name, when an alias was typed. */
        val mainName: String,
        val fromPlugin: Boolean,
        /** PluginGuard's own command. */
        val own: Boolean,
        /** False if the player lacks the permission the plugin lists for it. */
        val allowed: Boolean,
        /** Has the "<command>.use" permission of aggressive mode. */
        val hasUsePermission: Boolean,
    )

    enum class Answer { ALLOW, HIDE_MODE, UNKNOWN }

    /** What typing a command does. [category] is null if it is no probe. */
    class Verdict(val answer: Answer, val category: ProbeDetector.Category? = null)

    /** Decides about [label], for typing it as well as for TAB. [facts] gives null if there is no such command. */
    fun decide(label: String, s: PluginGuard.Settings, facts: () -> Facts?): Verdict {
        val clean = stripVanillaNamespace(label)
        if (label in s.honeypotCommands || clean in s.honeypotCommands) {
            return Verdict(Answer.UNKNOWN, ProbeDetector.Category.HONEYPOT)
        }
        if (label in s.protectedCommands || clean in s.protectedCommands) {
            return Verdict(if (givesHideModeAnswer(label, s)) Answer.HIDE_MODE else Answer.UNKNOWN, protectedCategory(label))
        }
        if (label == CHAT_BUTTONS) return Verdict(Answer.ALLOW)
        if (label == TRIGGER) {
            return Verdict(if (s.allowedCommandsOnly && clean !in s.allowedCommands && label !in s.allowedCommands) Answer.UNKNOWN else Answer.ALLOW)
        }
        // The namespace of /essentials:home is the plugin's name, so it confirms the plugin
        // even when the bare alias is hidden.
        if (label != clean && s.blockBukkitCommands || ':' in label && s.blockNamespacedCommands) {
            return Verdict(Answer.UNKNOWN, ProbeDetector.Category.HIGH)
        }

        val command = facts()
        // Another name of a listed command gives away just as much. A name the owner took out of the shipped list stays usable.
        val listedAs = command?.mainName?.takeIf { label.substringAfterLast(':') !in s.unlistedCommands }
        if (listedAs in s.protectedCommands) return Verdict(Answer.HIDE_MODE, protectedCategory(listedAs!!))
        val listed = s.allowedCommandsOnly && (label in s.allowedCommands || command?.mainName in s.allowedCommands)
        if (!listed && s.blockCommonPluginCommands && (label in s.commonPluginCommands || listedAs in s.commonPluginCommands)) {
            return Verdict(Answer.UNKNOWN, ProbeDetector.Category.LOW)
        }
        // From here on it's no probe: ordinary players run into these all the time.
        val open = when {
            command == null -> !s.allowedCommandsOnly
            // A plugin's own "no permission" reply confirms it exists.
            s.blockUnknownCommands && !command.allowed -> false
            command.own && command.allowed -> true
            s.allowedCommandsOnly -> listed
            s.aggressiveMode && command.fromPlugin -> command.hasUsePermission
            else -> true
        }
        return Verdict(if (open) Answer.ALLOW else Answer.UNKNOWN)
    }

    /** The main name of one of the game's own commands: the game lists /tell and /w apart from /msg. */
    fun gameCommandName(name: String): String = GAME_ALIASES[name] ?: name

    /** True if [label] works when typed but still stays out of TAB. */
    fun worksUnseen(label: String, s: PluginGuard.Settings): Boolean =
        (label == TRIGGER || label == CHAT_BUTTONS) && (s.blockBukkitCommands || s.blockNamespacedCommands)

    /**
     * The points and label for asking the server to complete the command name [typed]. The game never does
     * that by itself since 1.13. An older one asks for what its player typed, so a single letter counts little.
     */
    fun tabProbe(typed: String): Pair<ProbeDetector.Category, String> = when {
        typed.isEmpty() -> ProbeDetector.Category.HIGH to "TAB /"
        ':' in typed -> ProbeDetector.Category.HIGH to "TAB /${typed.substringBefore(':')}:"
        else -> ProbeDetector.Category.LOW to "TAB /${typed.first()}"
    }

    private const val MAX_SHOWN = 64
    private val UNPRINTABLE = setOf(
        CharCategory.CONTROL, CharCategory.FORMAT, CharCategory.LINE_SEPARATOR, CharCategory.PARAGRAPH_SEPARATOR,
    )

    private val GAME_ALIASES = mapOf("tell" to "msg", "w" to "msg", "tm" to "teammsg", "xp" to "experience", "tp" to "teleport")

    // Datapack menus use it, and it says nothing about plugins.
    private const val TRIGGER = "minecraft:trigger"

    // Up to Minecraft 1.21.5, Paper runs this when a player clicks a button another plugin put in chat.
    private const val CHAT_BUTTONS = "paper:callback"

    /** True if suggestions that start at [start] in [buffer] complete the command name, not an argument. */
    fun completesCommandName(buffer: String, start: Int): Boolean =
        buffer.take(start).removePrefix("/").isBlank()
}
