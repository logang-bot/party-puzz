package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelSide

/** The results screen for a finished Color Clash: the points on each side. */
internal fun ColorClashState.resultSpec(roster: List<Player>): MiniGameResultSpec {
    val (challenger, rival) = DuelSeat.entries.map { duelSide(side(it).player, side(it).score, roster) }
    return duelResultSpec(DuelStandings(challenger, rival, showLoser), DuelResultStyle.COLOR_CLASH)
}

/** What a finished Color Clash reports back. */
internal fun ColorClashState.outcome(): MiniGameOutcome =
    MiniGameOutcome.Duel(side(DuelSeat.BOTTOM).score, side(DuelSeat.TOP).score)
