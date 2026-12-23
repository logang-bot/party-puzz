package com.restrusher.partypuzl.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class PlayerTintsTest {

    private val fullGame = List(MOST_PLAYERS) { playerTint(it).primary }

    @Test
    fun `every player of a full game has a colour of their own`() {
        val closest = fullGame.flatMapIndexed { index, a -> fullGame.drop(index + 1).map { b -> distance(a, b) } }.min()
        assertTrue("closest pair is $closest apart", closest > 0.24f)
    }

    @Test
    fun `the colours start again after a full game`() {
        assertEquals(playerTint(0), playerTint(MOST_PLAYERS))
    }

    private fun distance(a: Color, b: Color): Float {
        val (red, green, blue) = listOf(a.red - b.red, a.green - b.green, a.blue - b.blue)
        return sqrt(red * red + green * green + blue * blue)
    }

    private companion object {
        const val MOST_PLAYERS = 8
    }
}
