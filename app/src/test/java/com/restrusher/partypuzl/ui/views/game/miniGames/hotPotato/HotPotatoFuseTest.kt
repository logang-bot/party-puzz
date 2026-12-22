package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class HotPotatoFuseTest {

    private val fuse = HotPotatoFuse(burnMs = 8_000)

    @Test
    fun `a fuse burns for at least five seconds and about ten on average`() {
        val random = Random(7)
        val burns = List(20_000) { drawFuse(random).burnMs }
        assertTrue(burns.min() >= 5_000)
        assertEquals(10_000.0, burns.average(), 200.0)
    }

    @Test
    fun `nothing explodes before the second pass`() {
        assertNull(fuse.boomAtMs(passes = 0, landedAtMs = 0))
        assertNull(fuse.boomAtMs(passes = 1, landedAtMs = 20_000))
    }

    @Test
    fun `the boom comes when the fuse ends`() {
        assertEquals(8_000L, fuse.boomAtMs(passes = 2, landedAtMs = 3_000))
    }

    @Test
    fun `a boom due within a second of a landing waits`() {
        assertEquals(8_500L, fuse.boomAtMs(passes = 2, landedAtMs = 7_500))
        assertEquals(21_000L, fuse.boomAtMs(passes = 5, landedAtMs = 20_000))
    }
}
