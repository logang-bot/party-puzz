package com.restrusher.partypuzl.ui.views.game.miniGames.results

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape

/** Everything the shared results screen shows for one finished mini-game. */
@Immutable
data class MiniGameResultSpec(
    val kind: ResultKind,
    /** Who the screen is about: one winner or loser, players who lost together, or both sides of a tie. */
    val heroes: List<ResultPlayer>,
    val badge: ResultBadge?,
    val prop: ResultProp,
    val details: ResultDetails,
)

enum class ResultKind { WIN, LOSE, TIE }

/** A player as the results screen draws them. [note] is the small line under a safe player, like "82%". */
@Immutable
data class ResultPlayer(val player: Player, val tint: PlayerTint, val note: String? = null)

@Immutable
data class ResultBadge(@StringRes val textRes: Int, @DrawableRes val iconRes: Int)

/** The game's own picture, popped up beside the hero. */
sealed interface ResultProp {
    data class Art(val miniGame: MiniGame) : ResultProp
    data class Shape(val shape: MiniGameShape) : ResultProp
}

sealed interface ResultDetails {
    /** Both sides of a duel as bars, so the other result is never a mystery. */
    data class Scores(val rows: List<ScoreRow>, @StringRes val unitRes: Int) : ResultDetails

    /** A game everyone plays: one stat about the loss, and who got away. */
    data class Safe(@StringRes val statRes: Int, val statValue: String, val safe: List<ResultPlayer>) : ResultDetails
}

@Immutable
data class ScoreRow(val player: ResultPlayer, val value: Int, val isLeader: Boolean)
