package com.restrusher.partypuzl.ui.views.game.miniGames.results

import androidx.annotation.StringRes
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rosterTint

/** What each two-player game says on the results screen. */
enum class DuelResultStyle(
    val miniGame: MiniGame,
    @StringRes val winBadgeRes: Int,
    @StringRes val loseBadgeRes: Int,
    @StringRes val unitRes: Int,
) {
    TAP_WAR(MiniGame.TAP_WAR, R.string.tap_war_win_badge, R.string.tap_war_lose_badge, R.string.tap_war_unit),
    COLOR_CLASH(
        MiniGame.COLOR_CLASH,
        R.string.color_clash_win_badge,
        R.string.color_clash_lose_badge,
        R.string.color_clash_unit,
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
    details = scores(ranked, style),
    prop = style.miniGame,
)

/** [ranked] is winner first; the loser leads the screen and the numbers. */
private fun loserSpec(ranked: List<DuelSide>, style: DuelResultStyle) = MiniGameResultSpec(
    kind = ResultKind.LOSE,
    heroes = listOf(ranked.last().player),
    badge = loseBadge(style.loseBadgeRes),
    details = scores(ranked.reversed(), style),
)

private fun tieSpec(standings: DuelStandings, style: DuelResultStyle) = MiniGameResultSpec(
    kind = ResultKind.TIE,
    heroes = listOf(standings.challenger.player, standings.rival.player),
    badge = null,
    details = scores(listOf(standings.challenger, standings.rival), style),
)

private fun scores(sides: List<DuelSide>, style: DuelResultStyle): ResultDetails.Scores {
    val top = sides.maxOf { it.score }
    return ResultDetails.Scores(sides.map { ScoreRow(it.player, it.score, it.score == top) }, style.unitRes)
}

internal fun winBadge(textRes: Int) = ResultBadge(textRes, R.drawable.ic_deal_trivia_trophy)

internal fun loseBadge(textRes: Int) = ResultBadge(textRes, R.drawable.ic_spice_spicy_flame)

/** [player] with [score], in the colour they have all game long. */
fun duelSide(player: Player, score: Int, roster: List<Player>): DuelSide =
    DuelSide(ResultPlayer(player, rosterTint(player, roster)), score)
