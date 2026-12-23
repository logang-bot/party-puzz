package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import kotlin.random.Random

/** Deals the rounds of a game. */
internal class ClashDealer(private val random: Random) {

    /**
     * A round whose color to tap was on neither half in the [previous] one. Each half gets its own
     * other color. [lastTaps] are the places the new dots stay away from.
     */
    fun deal(previous: ClashRound?, lastTaps: Map<DuelSeat, Offset> = emptyMap()): ClashRound {
        val seen = previous?.colors.orEmpty()
        val target = ClashColor.entries.filter { it !in seen }.random(random)
        return ClashRound(
            id = (previous?.id ?: 0) + 1,
            target = target,
            dots = DuelSeat.entries.associateWith { dealHalf(target, lastTaps[it]) }
        )
    }

    private fun dealHalf(target: ClashColor, lastTap: Offset?): List<ClashDot> {
        val decoy = ClashColor.entries.filter { it != target && !it.isMixedUpWith(target) }.random(random)
        return listOf(target, decoy).shuffled(random).zip(pickClashSpots(lastTap, random), ::ClashDot)
    }
}
