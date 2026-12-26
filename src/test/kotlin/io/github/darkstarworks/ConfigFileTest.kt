package io.github.darkstarworks

import io.github.darkstarworks.setup.ConfigFile
import org.bukkit.configuration.InvalidConfigurationException
import org.bukkit.configuration.file.YamlConfiguration
import java.nio.file.Path
import org.junit.jupiter.api.io.TempDir
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ConfigFileTest {

    @TempDir
    lateinit var dir: Path

    @Test
    fun `edits made on disk are kept, comments too`() {
        val file = dir.resolve("config.yml").toFile()
        file.writeText("# Mine\nhide-mode: \"empty\"\naggressive-mode: false\n")
        ConfigFile.set(file, "aggressive-mode", true)
        val saved = YamlConfiguration.loadConfiguration(file)
        assertEquals("empty", saved.getString("hide-mode"))
        assertTrue(saved.getBoolean("aggressive-mode"))
        assertTrue("# Mine" in file.readText())
    }

    @Test
    fun `a file with a mistake in it is never overwritten`() {
        val file = dir.resolve("config.yml").toFile()
        val broken = "hide-mode: \"empty\n  oops: [\n"
        file.writeText(broken)
        assertFailsWith<InvalidConfigurationException> { ConfigFile.set(file, "aggressive-mode", true) }
        assertEquals(broken, file.readText())
    }
}
