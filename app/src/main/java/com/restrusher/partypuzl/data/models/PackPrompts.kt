package com.restrusher.partypuzl.data.models

/** A [prompt] together with the pack it came from, so the game screen can name that pack. */
data class PackPrompt<T>(val packId: String, val prompt: T)

/** One sticky dare with its parallel metadata already zipped together. */
data class StickyDarePrompt(
    val text: String,
    val presentContinuous: String,
    val durationLabel: String,
    val durationSeconds: Int
)

/** One quiz question with two to four options, [correctIndex] pointing at the right one. */
data class TriviaPrompt(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

/** Answer letters as authored in resources, JSON and Room: `A` is option 0, `D` option 3. */
val ANSWER_LETTERS: List<Char> = listOf('A', 'B', 'C', 'D')

/** Index of an authored answer letter, or null for anything outside A–D. */
fun answerIndexOf(letter: Char?): Int? = ANSWER_LETTERS.indexOf(letter).takeIf { it >= 0 }

/**
 * Builds a prompt from authored options, dropping blank or missing ones. Null when fewer than two
 * remain or the key points at an option that was dropped.
 */
fun triviaPromptOf(question: String, options: List<String?>, correctLetter: Char?): TriviaPrompt? {
    val correctText = answerIndexOf(correctLetter)?.let(options::getOrNull)
    if (correctText.isNullOrBlank()) return null
    val kept = options.filterNotNull().filter(String::isNotBlank)
    return TriviaPrompt(question, kept, kept.indexOf(correctText)).takeIf { kept.size >= 2 }
}

/**
 * The playable deck for one game: every prompt from every enabled question in every enabled
 * pack, pooled by category. Built once when the game screen opens — packs can't be toggled
 * mid-game.
 */
data class EnabledPackContent(
    val truths: List<PackPrompt<String>> = emptyList(),
    val dares: List<PackPrompt<String>> = emptyList(),
    val stickyDares: List<PackPrompt<StickyDarePrompt>> = emptyList(),
    val trivia: List<PackPrompt<TriviaPrompt>> = emptyList(),
    val hasMiniGames: Boolean = false
) {
    /**
     * Categories that actually have something to play. A category with nothing behind it is
     * dropped from the deal picker and the surprise reel.
     *
     * Truth or Dare needs **both** halves: the reveal screen offers a Truth card and a Dare card
     * with no way to hide one, so a deck with truths but no dares would hand back an empty
     * prompt when someone picked Dare.
     */
    val availableCategories: Set<PackCategory>
        get() = buildSet {
            if (truths.isNotEmpty() && dares.isNotEmpty()) add(PackCategory.TRUTH_OR_DARE)
            if (trivia.isNotEmpty()) add(PackCategory.QUIZ)
            if (stickyDares.isNotEmpty()) add(PackCategory.STICKY_DARE)
            if (hasMiniGames) add(PackCategory.MINI_GAME)
        }

    val isEmpty: Boolean get() = availableCategories.isEmpty()

    operator fun plus(other: EnabledPackContent) = EnabledPackContent(
        truths = truths + other.truths,
        dares = dares + other.dares,
        stickyDares = stickyDares + other.stickyDares,
        trivia = trivia + other.trivia,
        hasMiniGames = hasMiniGames || other.hasMiniGames
    )
}
