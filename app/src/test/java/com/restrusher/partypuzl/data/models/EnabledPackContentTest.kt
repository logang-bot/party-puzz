package com.restrusher.partypuzl.data.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EnabledPackContentTest {

    private val truth = PackPrompt("pack", "t")
    private val dare = PackPrompt("pack", "d")
    private val sticky =
        PackPrompt("pack", StickyDarePrompt("Talk like a pirate", "talking like a pirate", "5 min", 300))
    private val trivia = PackPrompt("pack", TriviaPrompt("2 + 2?", listOf("4", "5"), 0))

    @Test
    fun `truth or dare needs both halves`() {
        assertTrue(EnabledPackContent(truths = listOf(truth)).isEmpty)
        assertTrue(EnabledPackContent(dares = listOf(dare)).isEmpty)
        assertEquals(
            setOf(PackCategory.TRUTH_OR_DARE),
            EnabledPackContent(truths = listOf(truth), dares = listOf(dare)).availableCategories
        )
    }

    @Test
    fun `each other category is offered only when its pool has something`() {
        assertEquals(setOf(PackCategory.QUIZ), EnabledPackContent(trivia = listOf(trivia)).availableCategories)
        assertEquals(setOf(PackCategory.STICKY_DARE), EnabledPackContent(stickyDares = listOf(sticky)).availableCategories)
        assertEquals(setOf(PackCategory.MINI_GAME), EnabledPackContent(hasMiniGames = true).availableCategories)
    }

    @Test
    fun `an empty deck offers nothing`() {
        assertTrue(EnabledPackContent().isEmpty)
    }

    @Test
    fun `only the dare sources count as dares`() {
        val dares = QuestionSource.entries.filter { it.isDare }.toSet()
        assertEquals(setOf(QuestionSource.OFFICIAL_DARES), dares)
    }

    @Test
    fun `every dare source feeds truth or dare`() {
        assertTrue(QuestionSource.entries.filter { it.isDare }.all { it.category == PackCategory.TRUTH_OR_DARE })
    }
}
