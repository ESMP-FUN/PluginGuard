package io.github.darkstarworks

import org.bukkit.ChatColor

@Suppress("DEPRECATION")
object MessageText {

    /** A value whose own colours are kept. Colours in any other value are taken out. */
    class Colored(val text: String)

    /** The lines to show for one text; an empty text shows nothing. */
    fun linesOf(text: String?): List<String> = if (text.isNullOrEmpty()) emptyList() else listOf(text)

    fun color(text: String): String = ChatColor.translateAlternateColorCodes('&', text)

    /** Colours go in before the values, so an "&" somebody typed stays a plain "&", and a {word} they typed is not filled in. */
    fun fill(line: String, vars: List<Pair<String, Any>>): String =
        PLACEHOLDER.replace(color(line)) { match ->
            when (val value = vars.firstOrNull { it.first == match.groupValues[1] }?.second) {
                null -> match.value
                is Colored -> value.text
                else -> value.toString().replace("§", "")
            }
        }

    private val PLACEHOLDER = Regex("\\{([a-z-]+)}")
}
