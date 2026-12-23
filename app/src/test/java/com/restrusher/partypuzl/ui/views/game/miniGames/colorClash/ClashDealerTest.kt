package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ClashDealerTest {

    private val dealer = ClashDealer(Random(11))

    @Test
    fun `each half gets the color to tap and one other`() = manyHalves { round, dots ->
        assertEquals(2, dots.size)
        assertEquals(1, dots.count { it.color == round.target })
    }

    @Test
    fun `colors that are easy to mix up never share a half`() = manyHalves { _, dots ->
        assertFalse(dots[0].color.isMixedUpWith(dots[1].color))
    }

    @Test
    fun `the other color is picked for each half on its own`() {
        val decoys = manyRounds().map { round -> DuelSeat.entries.map { decoy(round, it) } }
        assertTrue(decoys.any { it[0] != it[1] })
        assertTrue(decoys.any { it[0] == it[1] })
    }

    @Test
    fun `the color to tap was on neither half the round before`() {
        manyRounds().zipWithNext { before, after ->
            assertFalse(after.target in before.dots.values.flatten().map { it.color })
            assertEquals(before.id + 1, after.id)
        }
    }

    @Test
    fun `dots keep clear of the edges and of each other`() = manyHalves { _, dots ->
        dots.forEach { assertTrue(it.centre.x in 66f..330f && it.centre.y in 106f..268f) }
        assertTrue((dots[0].centre - dots[1].centre).getDistance() >= 114f)
    }

    @Test
    fun `new dots stay away from where that player just tapped`() {
        val tap = Offset(150f, 180f)
        repeat(ROUNDS) {
            val dots = dealer.deal(null, mapOf(DuelSeat.TOP to tap)).dots.getValue(DuelSeat.TOP)
            dots.forEach { assertTrue((it.centre - tap).getDistance() >= 96f) }
        }
    }

    @Test
    fun `with no luck the dots go to the far column`() {
        val unlucky = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
        }
        assertEquals(listOf(Offset(330f, 106f), Offset(330f, 268f)), pickClashSpots(Offset(70f, 110f), unlucky))
        assertEquals(listOf(Offset(66f, 106f), Offset(66f, 268f)), pickClashSpots(Offset(320f, 110f), unlucky))
    }

    private fun manyHalves(check: (ClashRound, List<ClashDot>) -> Unit) =
        manyRounds().forEach { round -> round.dots.values.forEach { check(round, it) } }

    private fun manyRounds(): List<ClashRound> =
        generateSequence(dealer.deal(null)) { dealer.deal(it) }.take(ROUNDS).toList()

    private fun decoy(round: ClashRound, seat: DuelSeat): ClashColor =
        round.dots.getValue(seat).first { it.color != round.target }.color

    private companion object {
        const val ROUNDS = 400
    }
}
