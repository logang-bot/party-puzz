package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.random.Random

class PotatoLookPickerTest {

    @Test
    fun `the same look never comes twice in a row`() {
        val random = Random(7)
        PotatoLook.entries.forEach { previous ->
            repeat(200) { assertNotEquals(previous, pickPotatoLook(previous, random)) }
        }
    }

    @Test
    fun `the first look follows the weights`() {
        val random = Random(7)
        val counts = List(ROLLS) { pickPotatoLook(null, random) }.groupingBy { it }.eachCount()
        PotatoLook.entries.forEach { look ->
            assertEquals(look.weight / 100.0, counts.getValue(look) / ROLLS.toDouble(), 0.02)
        }
    }

    private companion object {
        const val ROLLS = 20_000
    }
}
