package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShapeScorerTest {

    @Test
    fun `a perfect drawing scores near 100 on every shape, at any size and in either direction`() {
        MiniGameShape.entries.forEach { shape ->
            assertAtLeast(98, InkSamples.perfect(shape), shape)
            assertAtLeast(98, InkSamples.perfect(shape, size = 40f), shape)
            assertAtLeast(98, InkSamples.perfect(shape).reversed(), shape)
        }
    }

    @Test
    fun `where the drawing sits does not matter`() {
        assertAtLeast(98, InkSamples.perfect(MiniGameShape.HEART).map { it + Offset(40f, -25f) }, MiniGameShape.HEART)
    }

    @Test
    fun `a small tilt is forgiven and a big one is not`() {
        MiniGameShape.entries.forEach { assertAtLeast(92, InkSamples.tilted(it, 10.0), it) }
        assertTrue(percent(InkSamples.tilted(MiniGameShape.STAR, 30.0), MiniGameShape.STAR) < 50)
    }

    @Test
    fun `the more the line wobbles the lower it scores`() {
        val scores = listOf(0.05f, 0.1f, 0.2f).map { percent(InkSamples.wobbly(MiniGameShape.STAR, it), MiniGameShape.STAR) }
        listOf(86, 78, 70).zip(scores).forEach { (expected, actual) -> assertEquals(expected.toDouble(), actual.toDouble(), 2.0) }
    }

    @Test
    fun `an unfinished shape scores low`() {
        assertTrue(percent(InkSamples.perfect(MiniGameShape.STAR).take(75), MiniGameShape.STAR) < 30)
    }

    @Test
    fun `the wrong shape scores low`() {
        assertTrue(percent(InkSamples.perfect(MiniGameShape.CIRCLE), MiniGameShape.STAR) < 55)
    }

    @Test
    fun `the gaps show where the line went wrong`() {
        assertTrue(scoreShape(InkSamples.perfect(MiniGameShape.STAR), MiniGameShape.STAR).gaps.all { it < 0.05f })
        assertTrue(scoreShape(InkSamples.wobbly(MiniGameShape.STAR, 0.2f), MiniGameShape.STAR).gaps.max() > 0.1f)
    }

    @Test
    fun `a line that is too short does not count`() {
        assertEquals(InkProblem.TOO_SMALL, inkProblem(listOf(Offset.Zero)))
        assertEquals(InkProblem.TOO_SMALL, inkProblem(InkSamples.perfect(MiniGameShape.CIRCLE, size = 31f)))
    }

    @Test
    fun `a line has to go around the dot`() {
        val circle = InkSamples.perfect(MiniGameShape.CIRCLE)
        assertEquals(InkProblem.MISSED_DOT, inkProblem(circle.map { it + Offset(300f, 0f) }))
        assertNull(inkProblem(circle))
    }

    @Test
    fun `verdicts change at their thresholds`() {
        val expected = mapOf(
            95 to ShapeVerdict.FLAWLESS, 94 to ShapeVerdict.SHARP, 86 to ShapeVerdict.SHARP, 85 to ShapeVerdict.GOOD,
            74 to ShapeVerdict.GOOD, 73 to ShapeVerdict.WOBBLY, 55 to ShapeVerdict.WOBBLY, 54 to ShapeVerdict.LOST
        )
        assertEquals(expected, expected.mapValues { (percent, _) -> shapeVerdict(percent) })
    }

    private fun assertAtLeast(minimum: Int, ink: List<Offset>, shape: MiniGameShape) {
        val percent = percent(ink, shape)
        assertTrue("$shape scored $percent, expected at least $minimum", percent >= minimum)
    }

    private fun percent(ink: List<Offset>, shape: MiniGameShape): Int = scoreShape(ink, shape).percent
}
