package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import com.restrusher.partypuzl.testutil.MainDispatcherRule
import com.restrusher.partypuzl.testutil.TestPlayers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class SimonSaysViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val tones = RecordedTones()
    private lateinit var viewModel: SimonSaysViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        TestPlayers.roster.forEach(GamePlayersList::addPlayer)
        viewModel = createViewModel(TestPlayers.bruno.nickName)
    }

    @After
    fun tearDown() = GamePlayersList.resetPlayersList()

    @Test
    fun `the named starter plays first`() {
        assertEquals(TestPlayers.bruno, state.currentPlayer)
        assertEquals(TestPlayers.cleo, state.next)
        assertEquals(listOf(TestPlayers.alice), state.then)
    }

    @Test
    fun `an unknown starter falls back to the first player`() {
        viewModel = createViewModel("Nobody")
        assertEquals(TestPlayers.alice, state.currentPlayer)
    }

    @Test
    fun `nothing plays until Start is tapped`() = runTest(mainRule.dispatcher) {
        advanceUntilIdle()
        assertEquals(SimonSaysPhase.READY, state.phase)
        assertEquals(1, state.round)
        assertEquals(emptyList<Int>(), tones.played)
    }

    @Test
    fun `a tile lights after half a second and stays lit for 420 ms`() = runTest(mainRule.dispatcher) {
        viewModel.onStart()
        elapse(499)
        assertNull(state.litTile)
        elapse(1)
        assertEquals(state.sequence.first(), state.litTile)
        assertEquals(1, state.done)
        elapse(420)
        assertNull(state.litTile)
        assertEquals(SimonSaysPhase.WATCH, state.phase)
    }

    @Test
    fun `tiles follow each other every 620 ms`() = runTest(mainRule.dispatcher) {
        repeat(TestPlayers.roster.size) { playTurn() }
        viewModel.onStart()
        elapse(500 + 619)
        assertEquals(1, state.done)
        elapse(1)
        assertEquals(2, state.done)
        assertEquals(state.sequence[1], state.litTile)
    }

    @Test
    fun `the player's turn starts with nothing repeated yet`() = runTest(mainRule.dispatcher) {
        watch()
        assertEquals(SimonSaysPhase.TURN, state.phase)
        assertEquals(0, state.done)
    }

    @Test
    fun `taps while the colours play are ignored`() = runTest(mainRule.dispatcher) {
        viewModel.onStart()
        viewModel.onTileTapped(wrongTile())
        assertEquals(SimonSaysPhase.WATCH, state.phase)
        assertNull(state.miss)
    }

    @Test
    fun `a wrong tap ends the game and remembers the right tile`() = runTest(mainRule.dispatcher) {
        watch()
        val tapped = wrongTile()
        viewModel.onTileTapped(tapped)
        assertEquals(SimonSaysPhase.OUT, state.phase)
        assertEquals(SimonMiss(tapped, state.sequence.first()), state.miss)
        assertEquals(TestPlayers.bruno, state.loser)
    }

    @Test
    fun `the last correct tap is held for 400 ms before the turn clears`() = runTest(mainRule.dispatcher) {
        watch()
        viewModel.onTileTapped(state.sequence.first())
        assertEquals(state.sequence.first(), state.litTile)
        elapse(399)
        assertEquals(SimonSaysPhase.TURN, state.phase)
        elapse(1)
        assertEquals(SimonSaysPhase.CLEAR, state.phase)
        assertNull(state.litTile)
    }

    @Test
    fun `extra taps after the last correct one are ignored`() = runTest(mainRule.dispatcher) {
        watch()
        viewModel.onTileTapped(state.sequence.first())
        viewModel.onTileTapped(wrongTile())
        advanceUntilIdle()
        assertEquals(SimonSaysPhase.CLEAR, state.phase)
        assertNull(state.miss)
    }

    @Test
    fun `a quick second tap keeps its own light`() = runTest(mainRule.dispatcher) {
        repeat(TestPlayers.roster.size * 2) { playTurn() }
        watch()
        viewModel.onTileTapped(state.sequence[0])
        elapse(200)
        viewModel.onTileTapped(state.sequence[1])
        elapse(100)
        assertEquals(state.sequence[1], state.litTile)
        assertEquals(2, state.done)
    }

    @Test
    fun `passing hands the phone to the next player with one more colour`() = runTest(mainRule.dispatcher) {
        val first = state.sequence
        playTurn()
        assertEquals(TestPlayers.cleo, state.currentPlayer)
        assertEquals(SimonSaysPhase.READY, state.phase)
        assertEquals(2, state.round)
        assertEquals(first, state.sequence.take(1))
        assertEquals(0, state.done)
    }

    @Test
    fun `every turn adds a colour, also when the turn comes back to the starter`() = runTest(mainRule.dispatcher) {
        repeat(3) { playTurn() }
        assertEquals(TestPlayers.bruno, state.currentPlayer)
        assertEquals(4, state.round)
    }

    @Test
    fun `passing is ignored until the turn is cleared`() = runTest(mainRule.dispatcher) {
        viewModel.onPass()
        assertEquals(TestPlayers.bruno, state.currentPlayer)
        watch()
        viewModel.onPass()
        assertEquals(SimonSaysPhase.TURN, state.phase)
    }

    @Test
    fun `each tile plays its own tone when shown and when repeated`() = runTest(mainRule.dispatcher) {
        watch()
        val tile = state.sequence.first()
        viewModel.onTileTapped(tile)
        assertEquals(listOf(tile, tile), tones.played)
    }

    private fun createViewModel(starterName: String?) = SimonSaysViewModel(starterName, Random(SEED), tones)

    private fun wrongTile() = (state.sequence[0] + 1) % SIMON_TILE_COUNT

    private fun TestScope.elapse(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    private fun TestScope.watch() {
        viewModel.onStart()
        advanceUntilIdle()
    }

    private fun TestScope.playTurn() {
        watch()
        state.sequence.forEach(viewModel::onTileTapped)
        advanceUntilIdle()
        viewModel.onPass()
    }

    private class RecordedTones : SimonTones {
        val played = mutableListOf<Int>()

        override fun play(tile: Int, durationMs: Int) {
            played += tile
        }

        override fun release() = Unit
    }

    private companion object {
        const val SEED = 7
    }
}
