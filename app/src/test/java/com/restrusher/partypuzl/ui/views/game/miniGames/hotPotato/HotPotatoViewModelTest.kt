package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import com.restrusher.partypuzl.testutil.MainDispatcherRule
import com.restrusher.partypuzl.testutil.TestPlayers
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameChance
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class HotPotatoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var viewModel: HotPotatoViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        TestPlayers.roster.forEach(GamePlayersList::addPlayer)
        viewModel = createViewModel(TestPlayers.bruno.nickName)
    }

    @After
    fun tearDown() = GamePlayersList.resetPlayersList()

    @Test
    fun `the named starter holds the potato first`() {
        assertEquals(TestPlayers.bruno, state.holder)
        assertEquals(TestPlayers.cleo, state.next)
        assertEquals(listOf(TestPlayers.alice), state.then)
    }

    @Test
    fun `an unknown starter falls back to the first player`() {
        viewModel = createViewModel("Nobody")
        assertEquals(TestPlayers.alice, state.holder)
    }

    @Test
    fun `double-taps during the countdown are ignored`() = runTest(mainRule.dispatcher) {
        viewModel.onDoubleTapped()
        assertEquals(HotPotatoPhase.COUNTDOWN, state.phase)
        assertNull(state.incoming)
    }

    @Test
    fun `the clock starts only once the countdown has cleared`() = runTest(mainRule.dispatcher) {
        advanceTimeBy(4_001)
        assertEquals(HotPotatoPhase.REVEAL, state.phase)
        viewModel.onDoubleTapped()
        assertNull(state.incoming)
        advanceTimeBy(400)
        pass()
        pass()
        advanceUntilIdle()
        val playedMs = testScheduler.currentTime - COUNTDOWN_AND_REVEAL_MS
        assertEquals(playedMs, state.elapsedMs)
    }

    @Test
    fun `a pass lands on the next player with a new look`() = runTest(mainRule.dispatcher) {
        finishCountdown()
        val firstLook = state.hold.look
        viewModel.onDoubleTapped()
        assertEquals(HotPotatoPhase.PASS, state.phase)
        assertEquals(TestPlayers.bruno, state.holder)
        land()
        assertEquals(HotPotatoPhase.HOLD, state.phase)
        assertEquals(TestPlayers.cleo, state.holder)
        assertEquals(1, state.hold.passes)
        assertNotEquals(firstLook, state.hold.look)
    }

    @Test
    fun `double-taps during a pass are ignored`() = runTest(mainRule.dispatcher) {
        finishCountdown()
        viewModel.onDoubleTapped()
        viewModel.onDoubleTapped()
        land()
        assertEquals(1, state.hold.passes)
    }

    @Test
    fun `the potato wraps round to the first player`() = runTest(mainRule.dispatcher) {
        finishCountdown()
        pass()
        pass()
        assertEquals(TestPlayers.alice, state.holder)
    }

    @Test
    fun `it never explodes before the second pass`() = runTest(mainRule.dispatcher) {
        finishCountdown()
        pass()
        advanceTimeBy(600_000)
        assertEquals(HotPotatoPhase.HOLD, state.phase)
    }

    @Test
    fun `an overdue fuse waits a second after the landing`() = runTest(mainRule.dispatcher) {
        finishCountdown()
        pass()
        advanceTimeBy(600_000)
        pass()
        advanceTimeBy(900)
        assertEquals(HotPotatoPhase.HOLD, state.phase)
        advanceTimeBy(200)
        assertEquals(HotPotatoPhase.BOOM, state.phase)
        assertEquals(602_200.0, state.elapsedMs.toDouble(), 10.0)
    }

    @Test
    fun `whoever holds it at the boom loses and everyone else is safe`() = runTest(mainRule.dispatcher) {
        finishCountdown()
        pass()
        pass()
        advanceUntilIdle()
        viewModel.onDoubleTapped()
        assertEquals(HotPotatoPhase.BOOM, state.phase)
        assertEquals(TestPlayers.alice, state.holder)
        assertEquals(listOf(TestPlayers.bruno, TestPlayers.cleo), state.safe)
    }

    private fun createViewModel(starter: String) =
        HotPotatoViewModel(starter, MiniGameChance(Random(7), mainRule.dispatcher.scheduler.timeSource))

    private fun TestScope.finishCountdown() = advanceTimeBy(4_401)

    private fun TestScope.land() = advanceTimeBy(601)

    private fun TestScope.pass() {
        viewModel.onDoubleTapped()
        land()
    }

    private companion object {
        const val COUNTDOWN_AND_REVEAL_MS = 4_400L
    }
}
