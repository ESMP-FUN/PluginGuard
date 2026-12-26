package io.github.darkstarworks

import org.bukkit.ChatColor

@Suppress("DEPRECATION")
object MessageText {

    /** A value whose own colours are kept. Colours in any other value are taken out. */
    class Colored(val text: String)

    /** The lines to show for one text; an empty text shows nothing. */
    fun linesOf(text: String?): List<String> = if (text.isNullOrEmpty()) emptyList() else listOf(text)

    fun color(text: String): String = ChatColor.translateAlternateColorCodes('&', text)

    /** Colours go in before the values, so an "&" somebody typed stays a plain "&". */
    fun fill(line: String, vars: List<Pair<String, Any>>): String =
        vars.fold(color(line)) { text, (name, value) ->
            text.replace("{$name}", if (value is Colored) value.text else value.toString().replace("§", ""))
        }
}
