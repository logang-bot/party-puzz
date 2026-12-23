package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

/** Which end of the phone a duel's player sits at. The challenger is at the [BOTTOM]. */
enum class DuelSeat {
    BOTTOM, TOP;

    val other: DuelSeat get() = if (this == BOTTOM) TOP else BOTTOM
}
