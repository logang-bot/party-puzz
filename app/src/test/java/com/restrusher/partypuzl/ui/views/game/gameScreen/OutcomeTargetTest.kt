package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.testutil.TestPlayers
import com.restrusher.partypuzl.ui.views.game.gameScreen.outcome.outcomeTargetCandidates
import com.restrusher.partypuzl.ui.views.game.gameScreen.outcome.withOutcomeTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/** The outcomes that wait for a player to be picked before they can be closed. */
class OutcomeTargetTest {

    private val turn = GameScreenState(players = TestPlayers.roster, selectedPlayer = TestPlayers.alice)

    @Test
    fun `picking a servant names them and closes the picker`() {
        val picked = couples(CouplesEvent.PickServant(NAMES)).withOutcomeTarget("Bruno")
        assertEquals(CouplesEvent.ServantChosen("Bruno"), picked.couplesMode.activeEvent)
        assertNull(picked.outcomeTargetCandidates)
    }

    @Test
    fun `picking who takes the sips keeps the amount`() {
        val picked = bar(BarEvent.GiveDrinksPickTarget(amount = 2, candidates = NAMES)).withOutcomeTarget("Cleo")
        assertEquals(BarEvent.GiveDrinks(amount = 2, targetPlayerName = "Cleo"), picked.barMode.activeEvent)
        assertNull(picked.outcomeTargetCandidates)
    }

    @Test
    fun `both pickers offer their candidates`() {
        assertEquals(NAMES, couples(CouplesEvent.PickServant(NAMES)).outcomeTargetCandidates)
        assertEquals(NAMES, bar(BarEvent.GiveDrinksPickTarget(1, NAMES)).outcomeTargetCandidates)
    }

    @Test
    fun `an outcome without a target ignores the pick`() {
        val kiss = couples(CouplesEvent.GiveAKiss)
        assertNull(kiss.outcomeTargetCandidates)
        assertSame(kiss, kiss.withOutcomeTarget("Bruno"))
    }

    private fun couples(event: CouplesEvent) = turn.copy(couplesMode = CouplesModeState(activeEvent = event))

    private fun bar(event: BarEvent) = turn.copy(barMode = BarModeState(activeEvent = event))

    private companion object {
        val NAMES = listOf("Bruno", "Cleo")
    }
}
