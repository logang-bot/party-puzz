package com.restrusher.partypuzl.ui.views.customPacks.entry

import com.restrusher.partypuzl.data.models.CustomEntryType
import com.restrusher.partypuzl.data.models.DEFAULT_STICKY_DURATION_SECONDS
import com.restrusher.partypuzl.data.models.answerIndexOf
import com.restrusher.partypuzl.ui.views.customPacks.model.EntryDeal
import com.restrusher.partypuzl.ui.views.customPacks.model.deal

data class CreateCustomEntryState(
    val packId: String = "",
    val packName: String = "",
    val entryId: String? = null,
    val type: CustomEntryType = CustomEntryType.TRUTH,
    val text: String = "",
    val durationSeconds: Int = DEFAULT_STICKY_DURATION_SECONDS,
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    /** `'A'` to `'D'` — which option is right. */
    val correctOption: Char = 'A'
) {
    /** Options in answer-letter order, blanks included so each keeps its letter. */
    val options: List<String> get() = listOf(optionA, optionB, optionC, optionD)

    val isEditing: Boolean get() = entryId != null

    /** Which card step 01 shows as picked. A truth and a dare share one. */
    val deal: EntryDeal get() = type.deal

    /**
     * Trivia needs a question, the first two answers, and a key that points at a filled answer.
     * Everything else needs its text — and for a sticky dare that text also becomes the ticker
     * phrasing and the dedup key, so blank is never valid.
     */
    val canSave: Boolean
        get() = text.isNotBlank() && when (type) {
            CustomEntryType.TRIVIA -> optionA.isNotBlank() && optionB.isNotBlank() &&
                    hasFilledCorrectOption
            else -> true
        }

    private val hasFilledCorrectOption: Boolean
        get() = answerIndexOf(correctOption)?.let(options::getOrNull).orEmpty().isNotBlank()

    fun withOption(index: Int, value: String): CreateCustomEntryState = when (index) {
        0 -> copy(optionA = value)
        1 -> copy(optionB = value)
        2 -> copy(optionC = value)
        else -> copy(optionD = value)
    }
}
