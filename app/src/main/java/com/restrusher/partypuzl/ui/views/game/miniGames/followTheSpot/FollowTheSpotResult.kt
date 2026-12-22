package com.restrusher.partypuzl.ui.views.game.miniGames.followTheSpot

import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.DuelStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.duelSide

/** The results screen for a finished Follow the Spot: hits on each side. */
internal fun FollowTheSpotState.resultSpec(roster: List<Player>): MiniGameResultSpec {
    val standings = DuelStandings(
        challenger = duelSide(player1 ?: Player.getEmptyPlayer(), player1Score, roster),
        rival = duelSide(player2 ?: Player.getEmptyPlayer(), player2Score, roster),
        showLoser = showLoser,
    )
    return duelResultSpec(standings, DuelResultStyle.FOLLOW_THE_SPOT)
}

/** What a finished Follow the Spot reports back. */
internal fun FollowTheSpotState.outcome(): MiniGameOutcome = MiniGameOutcome.Duel(player1Score, player2Score)
