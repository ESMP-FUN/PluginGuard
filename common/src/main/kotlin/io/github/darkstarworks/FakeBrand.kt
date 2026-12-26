package io.github.darkstarworks

/** How the fake brand looks in answers where the server software isn't alone. */
object FakeBrand {

    /** The version text in the server list. Plain Minecraft names only its version there, other software itself too. */
    fun serverListVersion(brand: String, minecraftVersion: String): String =
        if (isVanilla(brand)) minecraftVersion else "$brand $minecraftVersion"

    /** The software in the query answer, which plain Minecraft leaves empty. */
    fun querySoftware(brand: String): String = if (isVanilla(brand)) "" else brand

    /** The software /version names next to a fake plugin list, since plain Minecraft has no plugins. */
    fun besidePlugins(brand: String): String = if (isVanilla(brand)) "Paper" else brand

    private fun isVanilla(brand: String) = brand.isBlank() || brand.trim().equals("vanilla", ignoreCase = true)
}
