package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SimonTileShardsTest {

    @Test
    fun `the shards cover the whole tile`() {
        repeat(SIMON_TILE_COUNT) { tile ->
            val shards = simonShards(tile)
            assertEquals(24, shards.size)
            assertEquals(SIMON_TILE_WIDTH * SIMON_TILE_HEIGHT, shards.sumOf { area(it).toDouble() }.toFloat(), 1f)
        }
    }

    @Test
    fun `a tile always breaks the same way, and each tile in its own`() {
        assertEquals(simonShards(2), simonShards(2))
        assertNotEquals(simonShards(0).map { it.corners }, simonShards(1).map { it.corners })
    }

    @Test
    fun `shards fly outwards from the hub`() {
        assertTrue(simonShards(0).all { it.throwBy.x <= 0f })
        assertTrue(simonShards(1).all { it.throwBy.x >= 0f })
        assertTrue(simonShards(2).all { it.throwBy.x <= 0f })
        assertTrue(simonShards(3).all { it.throwBy.x >= 0f })
    }

    private fun area(shard: SimonShard): Float {
        val (a, b, c) = shard.corners
        return abs((b.x - a.x) * (c.y - a.y) - (c.x - a.x) * (b.y - a.y)) / 2f
    }
}
