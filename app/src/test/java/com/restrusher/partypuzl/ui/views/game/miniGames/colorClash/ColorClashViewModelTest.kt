package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.testutil.MainDispatcherRule
import com.restrusher.partypuzl.testutil.TestPlayers
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameChance
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat.BOTTOM
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat.TOP
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSetup
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultKind
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class ColorClashViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var viewModel: ColorClashViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        val setup = DuelSetup(challenger = TestPlayers.alice, rival = TestPlayers.bruno, showLoser = false)
        viewModel = ColorClashViewModel(setup, MiniGameChance(Random(5), mainRule.dispatcher.scheduler.timeSource))
    }

    @Test
    fun `no colors show until the countdown has cleared`() = play {
        advanceTimeBy(4_001)
        assertEquals(ColorClashPhase.REVEAL, state.phase)
        assertNull(state.round)
        advanceTimeBy(400)
        assertEquals(ColorClashPhase.PLAY, state.phase)
        assertEquals(2, state.dotsFor(BOTTOM).size)
    }

    @Test
    fun `the right dot scores and deals a new round`() = play {
        startPlaying()
        val before = state.round
        tapRight(BOTTOM)
        assertScores(bottom = 1, top = 0)
        assertNotEquals(before?.id, state.round?.id)
        assertEquals(ClashEffectKind.HIT, state.side(BOTTOM).effect?.kind)
        assertNull(state.side(TOP).effect)
    }

    @Test
    fun `new dots cannot be tapped for a quarter of a second`() = play {
        advanceTimeBy(4_401)
        tapRight(BOTTOM)
        assertScores(0, 0)
        advanceTimeBy(250)
        tapRight(BOTTOM)
        tapWrong(TOP)
        assertScores(1, 0)
        assertNull(state.side(TOP).effect)
    }

    @Test
    fun `a tap that misses both dots does nothing`() = play {
        startPlaying()
        val before = state
        viewModel.onTap(BOTTOM, Offset(0f, 0f))
        assertEquals(before, state)
    }

    @Test
    fun `a wrong dot costs no points and sits only that half out`() = play {
        startPlaying()
        tapRight(TOP)
        advanceTimeBy(251)
        val before = state.round
        tapWrong(TOP)
        assertScores(bottom = 0, top = 1)
        assertNotEquals(before?.id, state.round?.id)
        assertTrue(state.dotsFor(TOP).isEmpty())
        assertEquals(2, state.dotsFor(BOTTOM).size)
    }

    @Test
    fun `a half that sat out waits for its new dots too`() = play {
        startPlaying()
        tapWrong(TOP)
        advanceTimeBy(651)
        assertEquals(2, state.dotsFor(TOP).size)
        tapRight(TOP)
        assertScores(0, 0)
        advanceTimeBy(250)
        tapRight(TOP)
        assertScores(bottom = 0, top = 1)
    }

    @Test
    fun `the rival's points don't shorten a sit-out`() = play {
        startPlaying()
        tapWrong(TOP)
        advanceTimeBy(260)
        tapRight(BOTTOM)
        assertScores(bottom = 1, top = 0)
        advanceTimeBy(300)
        tapRight(TOP)
        assertTrue(state.dotsFor(TOP).isEmpty())
        assertScores(bottom = 1, top = 0)
    }

    @Test
    fun `the leader wins when time runs out`() = play {
        startPlaying()
        tapRight(BOTTOM)
        advanceTimeBy(9_000)
        assertEquals(1, state.secondsLeft)
        advanceTimeBy(1_000)
        assertEquals(ColorClashPhase.OVER, state.phase)
        tapRight(TOP)
        assertEquals(MiniGameOutcome.Duel(1, 0), state.outcome())
    }

    @Test
    fun `level when time runs out is a tie`() = play {
        startPlaying()
        tapRight(BOTTOM)
        advanceTimeBy(251)
        tapRight(TOP)
        advanceTimeBy(10_000)
        assertEquals(ColorClashPhase.OVER, state.phase)
        assertNull(state.clock)
        tapRight(TOP)
        assertEquals(MiniGameOutcome.Duel(1, 1), state.outcome())
        assertEquals(ResultKind.TIE, state.resultSpec(TestPlayers.roster).kind)
    }

    private fun play(block: suspend TestScope.() -> Unit) = runTest(mainRule.dispatcher, testBody = block)

    private fun TestScope.startPlaying() = advanceTimeBy(4_401 + 250)

    private fun tapRight(seat: DuelSeat) = tapDot(seat) { it.color == state.round?.target }

    private fun tapWrong(seat: DuelSeat) = tapDot(seat) { it.color != state.round?.target }

    private fun tapDot(seat: DuelSeat, isWanted: (ClashDot) -> Boolean) {
        val dot = state.round?.dots?.getValue(seat)?.first(isWanted) ?: return
        viewModel.onTap(seat, dot.centre + Offset(20f, 20f))
    }

    private fun assertScores(bottom: Int, top: Int) =
        assertEquals(bottom to top, state.side(BOTTOM).score to state.side(TOP).score)
}
