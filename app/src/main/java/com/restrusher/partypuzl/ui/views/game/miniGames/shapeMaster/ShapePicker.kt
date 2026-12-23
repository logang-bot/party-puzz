package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import kotlin.random.Random

/** The last game's shape, kept while the app is open so the next game picks another. */
class ShapeMasterMemory {
    var lastShape: MiniGameShape? = null

    companion object {
        val shared = ShapeMasterMemory()
    }
}

/** Any shape but the [previous] one, all equally likely. */
internal fun pickShape(previous: MiniGameShape?, random: Random): MiniGameShape =
    MiniGameShape.entries.filter { it != previous }.random(random)
