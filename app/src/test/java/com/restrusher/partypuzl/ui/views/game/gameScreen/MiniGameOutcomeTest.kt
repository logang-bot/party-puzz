package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MiniGameOutcomeTest {

    @Test
    fun `a duel outcome round-trips and is taken only once`() {
        val handle = SavedStateHandle()
        handle.putMiniGameOutcome(MiniGameOutcome.Duel(challengerScore = 3, rivalScore = 5))
        assertEquals(MiniGameOutcome.Duel(3, 5), handle.takeMiniGameOutcome())
        assertNull(handle.takeMiniGameOutcome())
    }

    @Test
    fun `losers round-trip in order`() {
        val handle = SavedStateHandle()
        handle.putMiniGameOutcome(MiniGameOutcome.Losers(listOf("Cleo", "Alice")))
        assertEquals(MiniGameOutcome.Losers(listOf("Cleo", "Alice")), handle.takeMiniGameOutcome())
    }
}
