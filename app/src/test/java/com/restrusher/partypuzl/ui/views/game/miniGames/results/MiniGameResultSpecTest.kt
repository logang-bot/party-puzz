package com.restrusher.partypuzl.ui.views.game.miniGames.results

import com.restrusher.partypuzl.testutil.TestPlayers
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MiniGameResultSpecTest {

    private val roster = TestPlayers.roster

    @Test
    fun `a duel shows the winner first, with both scores`() {
        val spec = duelResultSpec(standings(challenger = 142, rival = 117), DuelResultStyle.TAP_WAR)
        assertEquals(ResultKind.WIN, spec.kind)
        assertEquals(TestPlayers.alice, spec.heroes.single().player)
        assertEquals(listOf(142 to true, 117 to false), rows(spec))
    }

    @Test
    fun `a duel shows the loser when a punishment follows`() {
        val spec = duelResultSpec(standings(challenger = 142, rival = 117, showLoser = true), DuelResultStyle.TAP_WAR)
        assertEquals(ResultKind.LOSE, spec.kind)
        assertEquals(TestPlayers.bruno, spec.heroes.single().player)
        assertEquals(listOf(117 to false, 142 to true), rows(spec))
    }

    @Test
    fun `only a winner gets the game's picture`() {
        assertEquals(MiniGame.TAP_WAR, duelResultSpec(standings(142, 117), DuelResultStyle.TAP_WAR).prop)
        assertNull(duelResultSpec(standings(142, 117, showLoser = true), DuelResultStyle.TAP_WAR).prop)
    }

    @Test
    fun `a drawn duel shows both players and no badge`() {
        val spec = duelResultSpec(standings(challenger = 9, rival = 9), DuelResultStyle.COLOR_CLASH)
        assertEquals(ResultKind.TIE, spec.kind)
        assertEquals(listOf(TestPlayers.alice, TestPlayers.bruno), spec.heroes.map { it.player })
        assertNull(spec.badge)
    }

    @Test
    fun `a player is coloured by their place in the roster`() {
        assertEquals(playerTint(2), duelSide(TestPlayers.cleo, 0, roster).player.tint)
    }

    @Test
    fun `a group game lists everyone but the losers as safe, with their scores`() {
        val standings = GroupStandings(
            roster = roster,
            losers = listOf(TestPlayers.alice, TestPlayers.cleo),
            percentScores = mapOf("Alice" to 40, "Bruno" to 75, "Cleo" to 40),
            stat = 40,
        )
        val spec = groupResultSpec(standings, GroupResultStyle.SHAPE_MASTER)
        val safe = spec.details as ResultDetails.Safe
        assertEquals(listOf(TestPlayers.alice, TestPlayers.cleo), spec.heroes.map { it.player })
        assertEquals(listOf("Bruno" to "75%"), safe.safe.map { it.player.nickName to it.note })
        assertEquals("40%", safe.statValue)
    }

    @Test
    fun `simon's stat is the round, without a percent`() {
        val standings = GroupStandings(roster = roster, losers = listOf(TestPlayers.bruno), stat = 6)
        assertEquals("6", (groupResultSpec(standings, GroupResultStyle.SIMON_SAYS).details as ResultDetails.Safe).statValue)
    }

    @Test
    fun `a score counts up from nothing to its value`() {
        assertEquals(listOf(0, 75, 100), listOf(0f, 0.5f, 1f).map { countedUpTo(100, it) })
    }

    private fun standings(challenger: Int, rival: Int, showLoser: Boolean = false) = DuelStandings(
        challenger = duelSide(TestPlayers.alice, challenger, roster),
        rival = duelSide(TestPlayers.bruno, rival, roster),
        showLoser = showLoser,
    )

    private fun rows(spec: MiniGameResultSpec) =
        (spec.details as ResultDetails.Scores).rows.map { it.value to it.isLeader }
}
