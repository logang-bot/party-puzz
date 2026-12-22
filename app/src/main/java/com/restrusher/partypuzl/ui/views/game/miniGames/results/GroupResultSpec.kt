package com.restrusher.partypuzl.ui.views.game.miniGames.results

import androidx.annotation.StringRes
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape

/** What each game everyone plays says on the results screen. */
enum class GroupResultStyle(val prop: ResultProp, @StringRes val badgeRes: Int, @StringRes val statRes: Int) {
    SIMON_SAYS(ResultProp.Art(MiniGame.SIMON_SAYS), R.string.simon_says_lose_badge, R.string.mini_game_result_lost_in_round),
    CIRCLE_MASTER(ResultProp.Shape(MiniGameShape.CIRCLE), R.string.circle_master_lose_badge, R.string.mini_game_result_lowest_score),
}

/**
 * How a game everyone plays ended. [roster] is everyone in play order, which also picks each
 * player's colour. [percentScores] is set for games scored in percent, shown under the safe
 * players. [stat] is the number the stat line shows: the round lost in, or the lowest score.
 */
data class GroupStandings(
    val roster: List<Player>,
    val losers: List<Player>,
    val percentScores: Map<String, Int>? = null,
    val stat: Int,
)

/** The results screen for a game everyone plays: the loser(s), and everyone else as safe. */
fun groupResultSpec(standings: GroupStandings, style: GroupResultStyle): MiniGameResultSpec {
    val loserNames = standings.losers.map { it.nickName }.toSet()
    val safe = standings.roster.filterNot { it.nickName in loserNames }
    return MiniGameResultSpec(
        kind = ResultKind.LOSE,
        heroes = standings.losers.map { resultPlayer(it, standings) },
        badge = loseBadge(style.badgeRes),
        prop = style.prop,
        details = ResultDetails.Safe(style.statRes, statValue(standings), safe.map { resultPlayer(it, standings) }),
    )
}

private fun resultPlayer(player: Player, standings: GroupStandings): ResultPlayer {
    val index = standings.roster.indexOfFirst { it.nickName == player.nickName }
    val note = standings.percentScores?.get(player.nickName)?.let { "$it%" }
    return ResultPlayer(player, playerTint(index), note)
}

private fun statValue(standings: GroupStandings): String =
    if (standings.percentScores != null) "${standings.stat}%" else standings.stat.toString()
