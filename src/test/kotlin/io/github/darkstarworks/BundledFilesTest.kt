package io.github.darkstarworks

import org.bukkit.configuration.file.YamlConfiguration
import java.io.InputStreamReader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BundledFilesTest {

    private fun load(name: String): YamlConfiguration {
        val stream = javaClass.classLoader.getResourceAsStream(name) ?: error("$name is not bundled")
        return YamlConfiguration.loadConfiguration(InputStreamReader(stream, Charsets.UTF_8))
    }

    @Test
    fun `one jar loads on the oldest supported line`() {
        assertEquals("1.21", load("plugin.yml").getString("api-version"))
    }

    // A track would make 26.x servers look for "-mc26" style versions, which are no longer published.
    @Test
    fun `the updater follows no track`() {
        assertFalse(load("pluginpulse.yml").contains("track"))
    }

    @Test
    fun `the setup permission comes with the command permission`() {
        // Permission names have dots in them, so paths here are split on "/".
        val yml = YamlConfiguration().apply { options().pathSeparator('/') }
        yml.loadFromString(javaClass.classLoader.getResource("plugin.yml")!!.readText())
        assertTrue(yml.getBoolean("permissions/pluginguard.reload/children/pluginguard.setup"))
        assertEquals("op", yml.getString("permissions/pluginguard.setup/default"))
    }
}
