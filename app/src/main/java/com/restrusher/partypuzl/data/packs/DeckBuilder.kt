package com.restrusher.partypuzl.data.packs

import com.restrusher.partypuzl.data.local.entities.CustomEntryEntity
import com.restrusher.partypuzl.data.local.entities.QuestionEntity
import com.restrusher.partypuzl.data.models.CustomEntryType
import com.restrusher.partypuzl.data.models.DEFAULT_STICKY_DURATION_SECONDS
import com.restrusher.partypuzl.data.models.EnabledPackContent
import com.restrusher.partypuzl.data.models.PackCategory
import com.restrusher.partypuzl.data.models.PackPrompt
import com.restrusher.partypuzl.data.models.StickyDarePrompt
import com.restrusher.partypuzl.data.models.TriviaPrompt
import com.restrusher.partypuzl.data.models.triviaPromptOf

/**
 * Pools official questions and authored entries by category, each tagged with its pack.
 *
 * A row that yields no prompt — an official index that no longer resolves, or custom trivia
 * missing an option — is skipped rather than crashing the party.
 */
internal class DeckBuilder(private val promptResolver: QuestionPromptResolver) {

    private val truths = mutableListOf<PackPrompt<String>>()
    private val dares = mutableListOf<PackPrompt<String>>()
    private val stickyDares = mutableListOf<PackPrompt<StickyDarePrompt>>()
    private val trivia = mutableListOf<PackPrompt<TriviaPrompt>>()

    fun add(question: QuestionEntity) {
        val (_, packId, source, index) = question
        when (source.category) {
            PackCategory.TRUTH_OR_DARE ->
                (if (source.isDare) dares else truths).pool(packId, promptResolver.textAt(source, index))
            PackCategory.STICKY_DARE -> stickyDares.pool(packId, promptResolver.stickyDareAt(source, index))
            PackCategory.QUIZ -> trivia.pool(packId, promptResolver.triviaAt(source, index))
            PackCategory.MINI_GAME -> Unit
        }
    }

    /** Custom text bypasses the resolver: the user wrote it, so there is no translation to look up. */
    fun add(entry: CustomEntryEntity) = when (entry.type) {
        CustomEntryType.TRUTH -> truths.pool(entry.packId, entry.text)
        CustomEntryType.DARE -> dares.pool(entry.packId, entry.text)
        CustomEntryType.STICKY_DARE -> stickyDares.pool(entry.packId, entry.toStickyDare())
        CustomEntryType.TRIVIA -> trivia.pool(entry.packId, entry.toTrivia())
    }

    fun build(hasMiniGames: Boolean) = EnabledPackContent(
        truths = truths.toList(),
        dares = dares.toList(),
        stickyDares = stickyDares.toList(),
        trivia = trivia.toList(),
        hasMiniGames = hasMiniGames
    )

    private fun <T : Any> MutableList<PackPrompt<T>>.pool(packId: String, prompt: T?) {
        if (prompt != null) add(PackPrompt(packId, prompt))
    }

    /**
     * The ticker reads "<player> is <presentContinuous> for <durationLabel>". Authoring only asks
     * for the dare itself, so the same text stands in for the present-continuous phrasing — it is
     * also the dedup key that stops one player collecting the same sticky dare twice, so it must
     * never be blank.
     */
    private fun CustomEntryEntity.toStickyDare(): StickyDarePrompt {
        val seconds = durationSeconds ?: DEFAULT_STICKY_DURATION_SECONDS
        return StickyDarePrompt(
            text = text,
            presentContinuous = text,
            durationLabel = promptResolver.durationLabel(seconds),
            durationSeconds = seconds
        )
    }

    private fun CustomEntryEntity.toTrivia(): TriviaPrompt? = triviaPromptOf(
        question = text,
        options = listOf(optionA, optionB, optionC, optionD),
        correctLetter = correctOption?.firstOrNull()
    )
}
