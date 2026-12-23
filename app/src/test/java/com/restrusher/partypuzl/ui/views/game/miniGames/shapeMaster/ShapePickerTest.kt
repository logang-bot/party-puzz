package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ShapePickerTest {

    @Test
    fun `every shape comes up and none comes up twice in a row`() {
        val random = Random(7)
        val picks = generateSequence(pickShape(null, random)) { pickShape(it, random) }.take(200).toList()
        assertTrue(picks.zipWithNext().none { (previous, next) -> previous == next })
        assertEquals(MiniGameShape.entries.toSet(), picks.toSet())
    }
}
