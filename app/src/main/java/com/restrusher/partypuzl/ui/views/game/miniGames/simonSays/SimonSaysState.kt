package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import com.restrusher.partypuzl.data.models.Player

/** The tiles, numbered left to right and top to bottom: green, red, blue, yellow. */
internal const val SIMON_TILE_COUNT = 4

private const val MAX_THEN = 3

enum class SimonSaysPhase { READY, WATCH, TURN, CLEAR, OUT }

/** The mistake that ended the game: the tile [tapped], and the [answer] it should have been. */
data class SimonMiss(val tapped: Int, val answer: Int)

data class SimonSaysState(
    val players: List<Player> = emptyList(),
    val starterIndex: Int = 0,
    /** Turns finished so far, over the whole game. */
    val turnCount: Int = 0,
    val sequence: List<Int> = emptyList(),
    val phase: SimonSaysPhase = SimonSaysPhase.READY,
    /** How many of the colours have been shown, or repeated once it is the player's turn. */
    val done: Int = 0,
    val litTile: Int? = null,
    val miss: SimonMiss? = null
) {
    val currentIndex: Int get() = if (players.isEmpty()) 0 else (starterIndex + turnCount) % players.size
    val currentPlayer: Player? get() = players.getOrNull(currentIndex)
    val next: Player? get() = others.firstOrNull()

    /** Who comes after [next], for the "Then" stack. */
    val then: List<Player> get() = others.drop(1).take(MAX_THEN)
    val round: Int get() = sequence.size
    val loser: Player? get() = currentPlayer.takeIf { miss != null }

    private val others: List<Player> get() = players.drop(currentIndex + 1) + players.take(currentIndex)
}
