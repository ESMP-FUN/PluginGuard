package io.github.darkstarworks.setup

import org.bukkit.entity.Player

/** A way of showing the tour: Paper Dialog screens or clickable chat. */
interface SetupTour {
    fun render(player: Player, index: Int)
    fun complete(player: Player)
}
