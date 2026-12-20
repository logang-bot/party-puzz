package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.data.models.TriviaPrompt
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class TriviaShuffleTest {

    private val prompt = TriviaPrompt("Capital of Canada?", listOf("Toronto", "Ottawa", "Quebec", "Calgary"), 1)

    @Test
    fun `the key follows the right answer wherever it lands`() {
        repeat(50) { seed ->
            val question = prompt.toQuizQuestion(Random(seed))
            assertEquals("Ottawa", question.options[question.correctIndex])
        }
    }

    @Test
    fun `every option is kept exactly once`() {
        repeat(50) { seed ->
            val question = prompt.toQuizQuestion(Random(seed))
            assertEquals(prompt.options.sorted(), question.options.sorted())
        }
    }

    @Test
    fun `the right answer does not always land in the same place`() {
        val positions = (0 until 50).map { prompt.toQuizQuestion(Random(it)).correctIndex }.toSet()
        assertEquals(4, positions.size)
    }
}
