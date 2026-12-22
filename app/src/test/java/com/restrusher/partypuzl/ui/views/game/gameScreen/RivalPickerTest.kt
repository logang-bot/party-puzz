package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.testutil.TestPlayers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class RivalPickerTest {

    private val roster = TestPlayers.roster + TestPlayers.unknown
    private val challenger = roster.first()

    @Test
    fun `the challenger is never their own rival`() {
        repeat(50) { seed ->
            val picker = RivalPicker(Random(seed))
            repeat(20) { assertNotEquals(challenger, picker.pick(challenger, roster)) }
        }
    }

    @Test
    fun `with three or more players the same rival never comes up twice in a row`() {
        repeat(50) { seed ->
            val picker = RivalPicker(Random(seed))
            List(40) { picker.pick(challenger, roster) }.zipWithNext().forEach { (a, b) -> assertNotEquals(a, b) }
        }
    }

    @Test
    fun `with two players the only other player is always the rival`() {
        val pair = roster.take(2)
        val picker = RivalPicker(Random(3))
        repeat(5) { assertEquals(pair[1], picker.pick(pair[0], pair)) }
    }

    @Test
    fun `a challenger alone has no rival`() {
        assertNull(RivalPicker(Random(1)).pick(challenger, listOf(challenger)))
    }
}
