package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelSide

/** The results screen for a finished Tap War: the taps on each side. */
internal fun TapWarState.resultSpec(roster: List<Player>): MiniGameResultSpec {
    val (challenger, rival) = DuelSeat.entries.map { duelSide(side(it).player, side(it).taps, roster) }
    return duelResultSpec(DuelStandings(challenger, rival, showLoser), DuelResultStyle.TAP_WAR)
}

/** What a finished Tap War reports back: the taps, which decide who won. */
internal fun TapWarState.outcome(): MiniGameOutcome =
    MiniGameOutcome.Duel(side(DuelSeat.BOTTOM).taps, side(DuelSeat.TOP).taps)
