package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import com.restrusher.partypuzl.ui.views.game.miniGames.results.GroupResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.GroupStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.groupResultSpec

/** The results screen for a finished Simon Says: who missed, and in which round. */
internal fun SimonSaysState.resultSpec(): MiniGameResultSpec {
    val standings = GroupStandings(roster = players, losers = listOfNotNull(loser), stat = roundNumber)
    return groupResultSpec(standings, GroupResultStyle.SIMON_SAYS)
}
