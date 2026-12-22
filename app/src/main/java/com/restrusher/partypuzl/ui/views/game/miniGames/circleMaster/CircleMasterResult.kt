package com.restrusher.partypuzl.ui.views.game.miniGames.circleMaster

import com.restrusher.partypuzl.ui.views.game.miniGames.results.GroupResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.GroupStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.groupResultSpec

/** The results screen for a finished Circle Master: the lowest score, and everyone above it as safe. */
internal fun CircleMasterState.resultSpec(): MiniGameResultSpec {
    val standings = GroupStandings(
        roster = players,
        losers = losers,
        percentScores = scores,
        stat = losers.firstOrNull()?.let { scores[it.nickName] } ?: 0,
    )
    return groupResultSpec(standings, GroupResultStyle.CIRCLE_MASTER)
}
