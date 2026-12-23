package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import com.restrusher.partypuzl.testutil.MainDispatcherRule
import com.restrusher.partypuzl.testutil.TestPlayers
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TapWarViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var viewModel: TapWarViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        viewModel = TapWarViewModel(DuelSetup(challenger = TestPlayers.alice, rival = TestPlayers.bruno, showLoser = false))
    }

    @Test
    fun `taps don't count during the countdown`() = play {
        advanceTimeBy(3_999)
        tap(BOTTOM, times = 5)
        assertEquals(TapWarPhase.COUNTDOWN, state.phase)
        assertTaps(bottom = 0, top = 0)
        advanceTimeBy(2)
        tap(BOTTOM)
        assertTaps(bottom = 1, top = 0)
    }

    @Test
    fun `the lead is seen from each seat`() = play {
        startPlaying()
        tap(TOP, times = 5)
        assertEquals(-0.4f, state.leadOf(BOTTOM), 0.001f)
        assertEquals(0.4f, state.leadOf(TOP), 0.001f)
    }

    @Test
    fun `twelve taps of lead play on, thirteen win at once`() = play {
        startPlaying()
        tap(TOP, times = 2)
        tap(BOTTOM, times = 14)
        assertEquals(TapWarPhase.PLAY, state.phase)
        assertNull(state.winner)
        tap(BOTTOM)
        assertEquals(TapWarPhase.OVER, state.phase)
        assertEquals(BOTTOM, state.winner)
        assertEquals(1f, state.lead, 0f)
    }

    @Test
    fun `the rival can win outright too`() = play {
        startPlaying()
        tap(TOP, times = 13)
        assertEquals(TOP, state.winner)
        assertEquals(MiniGameOutcome.Duel(0, 13), state.outcome())
    }

    @Test
    fun `an outright win stops the clock and the taps`() = play {
        startPlaying()
        advanceTimeBy(3_000)
        tap(BOTTOM, times = 13)
        val ended = state
        advanceTimeBy(20_000)
        tap(TOP, times = 20)
        assertEquals(ended, state)
        assertEquals(7, state.secondsLeft)
        assertNull(state.clock)
    }

    @Test
    fun `whoever is ahead wins when time runs out`() = play {
        startPlaying()
        tap(BOTTOM, times = 3)
        tap(TOP, times = 4)
        advanceTimeBy(9_000)
        assertEquals(1, state.clock)
        advanceTimeBy(1_000)
        assertEquals(TOP, state.winner)
        assertEquals(TestPlayers.bruno, state.resultSpec(TestPlayers.roster).heroes.single().player)
    }

    @Test
    fun `level when time runs out is a tie, however the taps came`() = play {
        startPlaying()
        tap(BOTTOM, times = 7)
        tap(TOP, times = 11)
        tap(BOTTOM, times = 4)
        advanceTimeBy(10_000)
        assertEquals(TapWarPhase.OVER, state.phase)
        assertNull(state.winner)
        assertEquals(MiniGameOutcome.Duel(11, 11), state.outcome())
        assertEquals(ResultKind.TIE, state.resultSpec(TestPlayers.roster).kind)
    }

    private fun play(block: suspend TestScope.() -> Unit) = runTest(mainRule.dispatcher, testBody = block)

    private fun TestScope.startPlaying() = advanceTimeBy(4_001)

    private fun tap(seat: DuelSeat, times: Int = 1) = repeat(times) { viewModel.onTap(seat) }

    private fun assertTaps(bottom: Int, top: Int) =
        assertEquals(bottom to top, state.side(BOTTOM).taps to state.side(TOP).taps)
}
