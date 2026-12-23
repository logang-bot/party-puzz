package com.restrusher.partypuzl.ui.views.game.miniGames.common

import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint

/** The colour [player] has all game long, from their place in [roster] (their own id when not in it). */
internal fun rosterTint(player: Player, roster: List<Player>): PlayerTint {
    val index = roster.indexOfFirst { it.nickName == player.nickName }.takeIf { it >= 0 } ?: player.id
    return playerTint(index)
}
