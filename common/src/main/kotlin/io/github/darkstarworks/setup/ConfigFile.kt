package io.github.darkstarworks.setup

import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

/** Changes one setting in the file on disk, so edits that were never reloaded are kept. */
object ConfigFile {

    /** Throws, leaving the file untouched, if it can't be read; saving over it would wipe it. */
    fun set(file: File, path: String, value: Any) {
        val config = YamlConfiguration()
        config.load(file)
        config.set(path, value)
        config.save(file)
    }
}
