package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import com.restrusher.partypuzl.ui.views.game.miniGames.results.GroupResultStyle
import com.restrusher.partypuzl.ui.views.game.miniGames.results.GroupStandings
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultSpec
import com.restrusher.partypuzl.ui.views.game.miniGames.results.groupResultSpec

/** The results screen for a finished Shape Master: the lowest score, and everyone above it as safe. */
internal fun ShapeMasterState.resultSpec(): MiniGameResultSpec {
    val standings = GroupStandings(
        roster = players,
        losers = losers,
        percentScores = standings.associate { it.player.nickName to it.percent },
        stat = scores.minOrNull() ?: 0,
    )
    return groupResultSpec(standings, GroupResultStyle.SHAPE_MASTER)
}
