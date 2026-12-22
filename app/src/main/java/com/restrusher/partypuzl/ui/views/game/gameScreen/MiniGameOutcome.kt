package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.merge

/** What a finished mini-game reports back to the game screen. */
sealed interface MiniGameOutcome {
    /** A two-player game: the challenger's score and the rival's. */
    data class Duel(val challengerScore: Int, val rivalScore: Int) : MiniGameOutcome

    /** A game everyone plays: the players who lost, more than one when they tied. */
    data class Losers(val names: List<String>) : MiniGameOutcome
}

private const val KEY_CHALLENGER_SCORE = "mini_game_p1_score"
private const val KEY_RIVAL_SCORE = "mini_game_p2_score"
private const val KEY_LOSERS = "mini_game_losers"

/** Hands [outcome] to the screen this handle belongs to. */
fun SavedStateHandle.putMiniGameOutcome(outcome: MiniGameOutcome) {
    when (outcome) {
        is MiniGameOutcome.Duel -> {
            set(KEY_RIVAL_SCORE, outcome.rivalScore)
            set(KEY_CHALLENGER_SCORE, outcome.challengerScore)
        }
        is MiniGameOutcome.Losers -> set(KEY_LOSERS, ArrayList(outcome.names))
    }
}

/** Every outcome a mini-game leaves here, each taken off the handle as it arrives so it is handled once. */
fun SavedStateHandle.miniGameOutcomes(): Flow<MiniGameOutcome> =
    merge(
        getStateFlow<ArrayList<String>?>(KEY_LOSERS, null).filterNotNull(),
        getStateFlow<Int?>(KEY_CHALLENGER_SCORE, null).filterNotNull(),
    ).mapNotNull { takeMiniGameOutcome() }

/** Takes the outcome a mini-game left here, if there is one, so it is handled only once. */
fun SavedStateHandle.takeMiniGameOutcome(): MiniGameOutcome? =
    takeLosers() ?: takeDuel()

private fun SavedStateHandle.takeLosers(): MiniGameOutcome? =
    remove<ArrayList<String>>(KEY_LOSERS)?.let { MiniGameOutcome.Losers(it) }

private fun SavedStateHandle.takeDuel(): MiniGameOutcome? {
    val challenger = remove<Int>(KEY_CHALLENGER_SCORE) ?: return null
    val rival = remove<Int>(KEY_RIVAL_SCORE) ?: return null
    return MiniGameOutcome.Duel(challenger, rival)
}
