package io.github.darkstarworks

import io.github.darkstarworks.setup.SetupCatalog
import io.github.darkstarworks.setup.SetupStep
import org.bukkit.configuration.file.YamlConfiguration
import java.io.InputStreamReader
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SetupCatalogPathsTest {

    private fun bundledText(name: String): String =
        javaClass.classLoader.getResourceAsStream(name)?.use { String(it.readBytes(), Charsets.UTF_8) } ?: error("$name is not bundled")

    private fun load(name: String): YamlConfiguration =
        YamlConfiguration.loadConfiguration(InputStreamReader(bundledText(name).byteInputStream(), Charsets.UTF_8))

    @Test
    fun `every step names a setting in config yml with a matching default`() {
        val config = load("config.yml")
        for (step in SetupCatalog.steps) {
            assertTrue(config.contains(step.configPath), "config.yml has no ${step.configPath} (step ${step.id})")
            when (step) {
                is SetupStep.Toggle ->
                    assertEquals(step.default, config.getBoolean(step.configPath), "${step.configPath} ships differently from its step")
                is SetupStep.Choice -> {
                    val shipped = config.get(step.configPath).toString()
                    assertTrue(step.options.any { it.optionId == shipped }, "${step.configPath} ships as $shipped, which no button offers")
                }
            }
        }
        assertTrue(config.contains("setup.reminder"), "config.yml has no setup.reminder")
    }

    @Test
    fun `settings that ship off come first`() {
        val toggles = SetupCatalog.steps.filterIsInstance<SetupStep.Toggle>()
        val firstOn = SetupCatalog.steps.indexOfFirst { it is SetupStep.Toggle && it.default }
        val lastOff = SetupCatalog.steps.indexOfLast { it is SetupStep.Toggle && !it.default }
        assertTrue(toggles.any { !it.default }, "no setting that ships off is in the tour")
        assertTrue(lastOff < firstOn, "a setting that ships off comes after one that ships on")
    }

    @Test
    fun `every step has its text in messages yml`() {
        val messages = load("messages.yml")
        for (step in SetupCatalog.steps) {
            assertTrue(messages.isString(step.titleKey), "messages.yml has no ${step.titleKey}")
            assertTrue(messages.isString(step.descKey), "messages.yml has no ${step.descKey}")
            if (step is SetupStep.Choice) {
                step.options.forEach { assertTrue(messages.isString(it.labelKey), "messages.yml has no ${it.labelKey}") }
            }
        }
        listOf(
            "intro", "complete", "reminder", "reminder-resume", "usage", "missing-option", "invalid-step",
            "players-only", "paused", "stopped", "turn-on", "turn-off", "back", "skip", "pause", "stop", "done",
            "currently", "title",
        ).forEach { assertTrue(messages.isString("setup.$it"), "messages.yml has no setup.$it") }
    }

    @Test
    fun `changing every step keeps the comments in config yml`() {
        val file = Files.createTempFile("pluginguard-config", ".yml").toFile()
        try {
            val original = bundledText("config.yml")
            file.writeText(original)
            val config = YamlConfiguration.loadConfiguration(file)
            for (step in SetupCatalog.steps) {
                when (step) {
                    is SetupStep.Toggle -> config.set(step.configPath, !step.default)
                    is SetupStep.Choice -> config.set(step.configPath, step.options.last().value)
                }
            }
            config.save(file)
            val comments = { text: String -> text.lines().map { it.trim() }.filter { it.startsWith("#") } }
            assertEquals(comments(original), comments(file.readText()))
        } finally {
            file.delete()
        }
    }
}
