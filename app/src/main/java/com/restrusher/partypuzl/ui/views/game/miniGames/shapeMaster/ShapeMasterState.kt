package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape

private const val MAX_THEN = 4

enum class ShapeMasterPhase { PICK, READY, DRAW, SCORED, RESULTS }

data class PlayerScore(val player: Player, val percent: Int)

data class ShapeMasterState(
    val players: List<Player> = emptyList(),
    val starterIndex: Int = 0,
    /** The one shape everyone draws. */
    val shape: MiniGameShape = MiniGameShape.STAR,
    val phase: ShapeMasterPhase = ShapeMasterPhase.PICK,
    /** How many players have finished before the current one. */
    val turn: Int = 0,
    /** The current player's line, in dp from the dot. */
    val ink: List<Offset> = emptyList(),
    val result: ShapeScore? = null,
    /** Why the last line didn't count, until the next one starts. */
    val problem: InkProblem? = null,
    /** Everyone's percent so far, in drawing order. */
    val scores: List<Int> = emptyList()
) {
    val drawOrder: List<Player> get() = players.drop(starterIndex) + players.take(starterIndex)
    val currentPlayer: Player? get() = drawOrder.getOrNull(turn)

    /** The current player's place in the roster, which picks their colour. */
    val currentIndex: Int get() = if (players.isEmpty()) 0 else (starterIndex + turn) % players.size

    /** Who draws next, or null on the last turn. */
    val next: Player? get() = drawOrder.getOrNull(turn + 1)
    val then: List<Player> get() = drawOrder.drop(turn + 2).take(MAX_THEN)
    val standings: List<PlayerScore> get() = drawOrder.zip(scores, ::PlayerScore)

    /** The score to stay above: the lowest of the turns before this one. */
    val lowest: PlayerScore? get() = standings.take(turn).minByOrNull { it.percent }

    /** Everyone on the lowest score: they lose together. */
    val losers: List<Player> get() = standings.filter { it.percent == scores.min() }.map { it.player }
}
