package com.restrusher.partypuzl.ui.views.game.miniGames.results

import androidx.annotation.StringRes
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame

/** What each two-player game says on the results screen. */
enum class DuelResultStyle(
    val miniGame: MiniGame,
    @StringRes val winBadgeRes: Int,
    @StringRes val loseBadgeRes: Int,
    @StringRes val unitRes: Int,
) {
    TAP_WAR(MiniGame.TAP_WAR, R.string.tap_war_win_badge, R.string.tap_war_lose_badge, R.string.tap_war_unit),
    FOLLOW_THE_SPOT(
        MiniGame.FOLLOW_THE_SPOT,
        R.string.follow_the_spot_win_badge,
        R.string.follow_the_spot_lose_badge,
        R.string.follow_the_spot_unit,
    ),
}

/** One side of a finished duel. */
data class DuelSide(val player: ResultPlayer, val score: Int)

/**
 * How a duel ended. [showLoser] puts the loser on screen instead of the winner, for the modes
 * where a punishment follows.
 */
data class DuelStandings(val challenger: DuelSide, val rival: DuelSide, val showLoser: Boolean)

/** The results screen for a duel: the winner (or loser), or both players on a tie. */
fun duelResultSpec(standings: DuelStandings, style: DuelResultStyle): MiniGameResultSpec {
    val (challenger, rival) = standings
    if (challenger.score == rival.score) return tieSpec(standings, style)
    val ranked = if (challenger.score > rival.score) listOf(challenger, rival) else listOf(rival, challenger)
    return if (standings.showLoser) loserSpec(ranked, style) else winnerSpec(ranked, style)
}

/** [ranked] is winner first. */
private fun winnerSpec(ranked: List<DuelSide>, style: DuelResultStyle) = MiniGameResultSpec(
    kind = ResultKind.WIN,
    heroes = listOf(ranked.first().player),
    badge = winBadge(style.winBadgeRes),
    prop = ResultProp.Art(style.miniGame),
    details = scores(ranked, style),
)

/** [ranked] is winner first; the loser leads the screen and the score card. */
private fun loserSpec(ranked: List<DuelSide>, style: DuelResultStyle) = MiniGameResultSpec(
    kind = ResultKind.LOSE,
    heroes = listOf(ranked.last().player),
    badge = loseBadge(style.loseBadgeRes),
    prop = ResultProp.Art(style.miniGame),
    details = scores(ranked.reversed(), style),
)

private fun tieSpec(standings: DuelStandings, style: DuelResultStyle) = MiniGameResultSpec(
    kind = ResultKind.TIE,
    heroes = listOf(standings.challenger.player, standings.rival.player),
    badge = null,
    prop = ResultProp.Art(style.miniGame),
    details = scores(listOf(standings.challenger, standings.rival), style),
)

private fun scores(sides: List<DuelSide>, style: DuelResultStyle): ResultDetails.Scores {
    val top = sides.maxOf { it.score }
    return ResultDetails.Scores(sides.map { ScoreRow(it.player, it.score, it.score == top) }, style.unitRes)
}

internal fun winBadge(textRes: Int) = ResultBadge(textRes, R.drawable.ic_deal_trivia_trophy)

internal fun loseBadge(textRes: Int) = ResultBadge(textRes, R.drawable.ic_spice_spicy_flame)

/** [player] with [score], coloured by their place in [roster] (their own id when not in it). */
fun duelSide(player: Player, score: Int, roster: List<Player>): DuelSide {
    val index = roster.indexOfFirst { it.nickName == player.nickName }.takeIf { it >= 0 } ?: player.id
    return DuelSide(ResultPlayer(player, playerTint(index)), score)
}
