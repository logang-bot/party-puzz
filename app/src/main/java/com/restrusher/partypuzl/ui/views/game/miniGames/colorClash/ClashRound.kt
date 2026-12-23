package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat

/** How far a dot reaches from its centre, in stage dp. */
internal const val CLASH_DOT_RADIUS = 43f

/** A dot on one half. [centre] is in that player's own view, in stage dp from the band's left end. */
@Immutable
data class ClashDot(val color: ClashColor, val centre: Offset)

/** One color to tap, and the two dots each player has to choose from. */
@Immutable
data class ClashRound(val id: Int, val target: ClashColor, val dots: Map<DuelSeat, List<ClashDot>>) {
    val colors: Set<ClashColor> get() = dots.values.flatten().map { it.color }.toSet()
}
