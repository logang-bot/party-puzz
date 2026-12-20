package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.data.models.TriviaPrompt
import kotlin.random.Random

/**
 * Lays a trivia prompt out for the screen with its options in a random order.
 *
 * A pack's stored key is fixed, so without this the position of the right answer is learnable —
 * if a pack leans one way, always tapping the same tile wins. Shuffling here makes position carry
 * no information whatever the authored key looks like, for official, premium and custom questions
 * alike.
 *
 * It has to happen as the deal is built, not while rendering: this result is stored in state and
 * read back, so a shuffle at render time would re-roll on every recomposition and move the tiles
 * under the player's thumb.
 */
internal fun TriviaPrompt.toQuizQuestion(random: Random = Random): QuizQuestion {
    val order = options.indices.shuffled(random)
    return QuizQuestion(
        question = question,
        options = order.map(options::get),
        correctIndex = order.indexOf(correctIndex)
    )
}
