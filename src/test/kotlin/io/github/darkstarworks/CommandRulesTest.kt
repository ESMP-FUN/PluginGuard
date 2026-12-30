package io.github.darkstarworks

import io.github.darkstarworks.CommandRules.Answer.ALLOW
import io.github.darkstarworks.CommandRules.Answer.HIDE_MODE
import io.github.darkstarworks.CommandRules.Answer.UNKNOWN
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CommandRulesTest {

    private val settings = PluginGuard.Settings(
        hideMode = "unknown-command", fakePlugins = emptyList(), bypassPermission = "pluginguard.bypass",
        protectedCommands = setOf("plugins"), commonPluginCommands = setOf("lp"), honeypotCommands = setOf("opme"),
        fakeServerBrand = "vanilla", blockBukkitCommands = true, redirectBukkitCommands = false,
        hideTabCompletion = true, blockUnknownCommands = true, hideServerBrand = true,
        blockCommonPluginCommands = true, blockNamespacedCommands = true, aggressiveMode = false,
        hidePluginChannels = true, allowedPluginChannels = emptySet(), logToFile = false, logMaxSizeBytes = 0,
        logIndividualProbes = false, detectionEnabled = true, detectionScoreThreshold = 5,
        detectionWindowSeconds = 60, detectionAlertCooldownSeconds = 300,
        notifyPermission = "pluginguard.alerts", alertCommands = emptyList(), discordWebhook = "", setupReminder = true,
        allowedCommandsOnly = false, allowedCommands = emptySet(), countTabRequests = true,
        unlistedCommands = emptySet(),
    )

    private fun facts(
        mainName: String = "home", fromPlugin: Boolean = true, own: Boolean = false, allowed: Boolean = true, use: Boolean = false,
    ) = CommandRules.Facts(mainName, fromPlugin, own, allowed, use)

    private fun answer(label: String, s: PluginGuard.Settings, facts: CommandRules.Facts? = null) =
        CommandRules.decide(label, s) { facts }.answer

    @Test
    fun `hidden names include honeypots`() {
        for (name in listOf("plugins", "lp", "opme", "minecraft:opme", "bukkit:help", "essentials:home")) {
            assertNotEquals(ALLOW, answer(name, settings), "$name is shown")
        }
        assertEquals(ALLOW, answer("home", settings, facts()))
    }

    @Test
    fun `points follow what was typed`() {
        fun points(label: String) = CommandRules.decide(label, settings) { null }.category?.weight
        assertEquals(5, points("opme"))
        assertEquals(3, points("essentials:home"))
        assertEquals(2, points("plugins"))
        assertEquals(1, points("lp"))
        assertNull(points("typo"))
    }

    @Test
    fun `PluginGuard's own command is hidden from players who can't use it`() {
        for (s in listOf(settings, settings.copy(aggressiveMode = true), settings.copy(allowedCommandsOnly = true))) {
            assertEquals(UNKNOWN, answer("pg", s, facts(own = true, allowed = false)))
            assertEquals(ALLOW, answer("pg", s, facts(own = true)))
        }
    }

    @Test
    fun `aggressive mode hides PluginGuard's own command while the no permission reply is shown`() {
        val s = settings.copy(aggressiveMode = true, blockUnknownCommands = false)
        assertEquals(UNKNOWN, answer("pg", s, facts(own = true, allowed = false)))
        assertEquals(ALLOW, answer("pg", s, facts(own = true)))
    }

    @Test
    fun `other names of a listed command are hidden with it`() {
        val s = settings.copy(commonPluginCommands = setOf("luckperms"), protectedCommands = setOf("claimadmin", "help"))
        val perms = CommandRules.decide("perms", s) { facts(mainName = "luckperms") }
        assertEquals(UNKNOWN, perms.answer)
        assertEquals(ProbeDetector.Category.LOW, perms.category)
        assertEquals(HIDE_MODE, answer("ca", s, facts(mainName = "claimadmin")))
        assertNull(CommandRules.decide("ehelp", s) { facts(mainName = "help") }.category)
        assertEquals(ALLOW, answer("perms", s.copy(blockCommonPluginCommands = false), facts(mainName = "luckperms")))
    }

    @Test
    fun `a name the owner took out of the list keeps working`() {
        val s = settings.copy(commonPluginCommands = setOf("luckperms"), unlistedCommands = setOf("lp"))
        assertEquals(ALLOW, answer("lp", s, facts(mainName = "luckperms")))
        assertEquals(UNKNOWN, answer("perms", s, facts(mainName = "luckperms")))
    }

    @Test
    fun `long and invisible text is cut from what staff see`() {
        assertEquals("/lp", CommandRules.shownLabel("/lp"))
        assertEquals("a".repeat(64) + "...", CommandRules.shownLabel("a".repeat(30_000) + ":1"))
        assertEquals("/a?b?c", CommandRules.shownLabel("/a\u001bb\u202ec"))
    }

    @Test
    fun `aggressive mode needs the use permission for plugin commands only`() {
        val s = settings.copy(aggressiveMode = true)
        assertEquals(UNKNOWN, answer("home", s, facts()))
        assertEquals(ALLOW, answer("home", s, facts(use = true)))
        assertEquals(ALLOW, answer("msg", s, facts(fromPlugin = false)))
        assertEquals(ALLOW, answer("typo", s))
    }

    @Test
    fun `trigger works with its prefix, stays out of TAB and is no probe`() {
        assertEquals(ALLOW, answer("minecraft:trigger", settings))
        assertNull(CommandRules.decide("minecraft:trigger", settings) { null }.category)
        assertTrue(CommandRules.worksUnseen("minecraft:trigger", settings))
        assertEquals(UNKNOWN, answer("minecraft:me", settings))
        assertEquals(UNKNOWN, answer("minecraft:trigger", settings.copy(allowedCommandsOnly = true)))
        for (name in listOf("trigger", "minecraft:trigger")) {
            assertEquals(ALLOW, answer("minecraft:trigger", settings.copy(allowedCommandsOnly = true, allowedCommands = setOf(name))))
        }
    }

    @Test
    fun `the allowed list lets through only what is on it`() {
        val s = settings.copy(allowedCommandsOnly = true, allowedCommands = setOf("msg", "lp", "opme", "plugins"))
        assertEquals(ALLOW, answer("msg", s, facts(mainName = "msg", fromPlugin = false)))
        assertEquals(ALLOW, answer("tell", s, facts(mainName = "msg", fromPlugin = false)))
        assertEquals(ALLOW, answer("lp", s, facts(mainName = "luckperms")))
        assertEquals(UNKNOWN, answer("home", s, facts()))
        assertEquals(UNKNOWN, answer("me", s, facts(mainName = "me", fromPlugin = false)))
        assertEquals(UNKNOWN, answer("typo", s))
        assertEquals(UNKNOWN, answer("lp", s, facts(mainName = "luckperms", allowed = false)))
        assertEquals(UNKNOWN, answer("opme", s, facts()))
        assertEquals(HIDE_MODE, answer("plugins", s))
    }

    @Test
    fun `the game's other names lead to the main command`() {
        assertEquals("msg", CommandRules.gameCommandName("tell"))
        assertEquals("msg", CommandRules.gameCommandName("w"))
        assertEquals("me", CommandRules.gameCommandName("me"))
    }

    @Test
    fun `asking for names through TAB counts most for the whole list`() {
        assertEquals(ProbeDetector.Category.HIGH to "TAB /", CommandRules.tabProbe(""))
        assertEquals(ProbeDetector.Category.HIGH to "TAB /essentials:", CommandRules.tabProbe("essentials:ho"))
        assertEquals(CommandRules.tabProbe("e"), CommandRules.tabProbe("ess"))
    }

    @Test
    fun `only suggestions for the command name count as one`() {
        assertTrue(CommandRules.completesCommandName("/", 1))
        assertTrue(CommandRules.completesCommandName("/ess", 1))
        assertTrue(CommandRules.completesCommandName("ess", 0))
        assertFalse(CommandRules.completesCommandName("/msg St", 5))
    }

    @Test
    fun `a slash, spaces and capitals in a command list don't matter`() {
        assertEquals(setOf("lp", "home", "/wand"), CommandRules.cleanNames(listOf("/LP", " home ", "//wand", " ", "/")))
    }

    @Test
    fun `redirect decides what the namespaced form of a protected command answers`() {
        assertTrue(CommandRules.givesHideModeAnswer("plugins", settings))
        assertFalse(CommandRules.givesHideModeAnswer("bukkit:version", settings))
        assertFalse(CommandRules.givesHideModeAnswer("minecraft:help", settings))
        assertTrue(CommandRules.givesHideModeAnswer("bukkit:version", settings.copy(redirectBukkitCommands = true)))
        assertTrue(CommandRules.givesHideModeAnswer("bukkit:version", settings.copy(blockBukkitCommands = false)))
    }

    @Test
    fun `only plain help is free`() {
        assertNull(CommandRules.protectedCategory("help"))
        assertNull(CommandRules.protectedCategory("?"))
        assertEquals(ProbeDetector.Category.HIGH, CommandRules.protectedCategory("bukkit:help"))
        assertEquals(ProbeDetector.Category.HIGH, CommandRules.protectedCategory("minecraft:help"))
        assertEquals(ProbeDetector.Category.HIGH, CommandRules.protectedCategory("icanhasbukkit"))
        assertEquals(ProbeDetector.Category.MEDIUM, CommandRules.protectedCategory("pl"))
    }
}
