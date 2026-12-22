package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.data.models.Player
import kotlin.random.Random

/**
 * Picks the rival for a 1 vs 1 mini-game. With three or more players the same rival is never
 * picked twice in a row, so the duels move around the group.
 */
class RivalPicker(private val random: Random = Random.Default) {
    private var lastRivalId: Int? = null

    fun pick(challenger: Player, players: List<Player>): Player? {
        val others = players.filter { it.id != challenger.id }
        val fresh = others.filter { it.id != lastRivalId }.ifEmpty { others }
        return fresh.randomOrNull(random)?.also { lastRivalId = it.id }
    }
}
