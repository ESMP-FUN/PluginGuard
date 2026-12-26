package io.github.darkstarworks

import java.util.UUID

/** Fills in the commands that run on a warning. */
object AlertCommands {

    /**
     * The command to run, or null if [name] can't be used in it: a name like "*Steve" could add
     * arguments, and leaving characters out could name another player.
     */
    fun fill(template: String, name: String, uuid: UUID, score: Int): String? {
        if ("%player%" in template && !isPlainName(name)) return null
        return template.removePrefix("/")
            .replace("%player%", name)
            .replace("%uuid%", uuid.toString())
            .replace("%score%", score.toString())
    }

    private fun isPlainName(name: String) = name.isNotEmpty() && name.all { it.isLetterOrDigit() || it == '_' || it == '.' }
}
