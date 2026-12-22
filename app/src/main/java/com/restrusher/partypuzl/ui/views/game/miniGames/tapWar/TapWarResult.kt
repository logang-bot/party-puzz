package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelSide

/** The results screen for a finished Tap War: taps on each side. */
internal fun TapWarState.resultSpec(roster: List<Player>): MiniGameResultSpec {
    val standings = DuelStandings(
        challenger = duelSide(player1 ?: Player.getEmptyPlayer(), player1Taps, roster),
        rival = duelSide(player2 ?: Player.getEmptyPlayer(), player2Taps, roster),
        showLoser = showLoser,
    )
    return duelResultSpec(standings, DuelResultStyle.TAP_WAR)
}

/** What a finished Tap War reports back: the taps, which decide who won. */
internal fun TapWarState.outcome(): MiniGameOutcome = MiniGameOutcome.Duel(player1Taps, player2Taps)
