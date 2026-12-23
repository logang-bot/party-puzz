package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import com.restrusher.partypuzl.testutil.TestPlayers
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultDetails
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class ShapeMasterViewModelTest {

    private val memory = ShapeMasterMemory()
    private lateinit var viewModel: ShapeMasterViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        TestPlayers.roster.forEach(GamePlayersList::addPlayer)
        viewModel = createViewModel(TestPlayers.bruno.nickName)
    }

    @After
    fun tearDown() = GamePlayersList.resetPlayersList()

    @Test
    fun `the named starter draws first and the order wraps round`() {
        assertEquals(TestPlayers.bruno, state.currentPlayer)
        assertEquals(TestPlayers.cleo, state.next)
        assertEquals(listOf(TestPlayers.alice), state.then)
        assertEquals(1, state.currentIndex)
    }

    @Test
    fun `an unknown starter falls back to the first player`() {
        viewModel = createViewModel("Nobody")
        assertEquals(TestPlayers.alice, state.currentPlayer)
    }

    @Test
    fun `a new game never repeats the last shape`() {
        repeat(30) {
            val last = memory.lastShape
            viewModel = createViewModel(null)
            assertNotEquals(last, state.shape)
            assertEquals(state.shape, memory.lastShape)
        }
    }

    @Test
    fun `nobody can draw until the shape has been shown`() {
        viewModel.onInkStart(Offset(1f, 1f))
        assertEquals(ShapeMasterPhase.PICK, state.phase)
        assertTrue(state.ink.isEmpty())
        viewModel.onPickShown()
        assertEquals(ShapeMasterPhase.READY, state.phase)
    }

    @Test
    fun `points too close together are dropped`() {
        viewModel.onPickShown()
        viewModel.onInkStart(Offset.Zero)
        viewModel.onInkMove(Offset(1f, 1f))
        viewModel.onInkMove(Offset(3f, 0f))
        assertEquals(listOf(Offset.Zero, Offset(3f, 0f)), state.ink)
    }

    @Test
    fun `a line that does not count is drawn again`() {
        viewModel.onPickShown()
        draw(listOf(Offset.Zero, Offset(20f, 0f)))
        assertRetry(InkProblem.TOO_SMALL)
        draw(steady().map { it + Offset(400f, 0f) })
        assertRetry(InkProblem.MISSED_DOT)
        viewModel.onInkStart(Offset(50f, 0f))
        assertNull(state.problem)
    }

    @Test
    fun `a cancelled touch clears the line without a warning`() {
        viewModel.onPickShown()
        steady().take(60).forEachIndexed { i, p -> if (i == 0) viewModel.onInkStart(p) else viewModel.onInkMove(p) }
        viewModel.onInkCancel()
        assertRetry(null)
    }

    @Test
    fun `a new touch replaces a line whose touch never ended`() {
        viewModel.onPickShown()
        viewModel.onInkStart(Offset(9f, 9f))
        viewModel.onInkStart(Offset(50f, 0f))
        assertEquals(listOf(Offset(50f, 0f)), state.ink)
    }

    @Test
    fun `a drawing that counts is scored once`() {
        viewModel.onPickShown()
        draw(steady())
        val scored = state
        assertEquals(ShapeMasterPhase.SCORED, scored.phase)
        assertTrue(scored.scores.single() >= 95)
        draw(shaky())
        assertEquals(scored, state)
    }

    @Test
    fun `two quick taps pass the phone once`() {
        viewModel.onPickShown()
        draw(steady())
        viewModel.onPass()
        viewModel.onPass()
        assertEquals(TestPlayers.cleo, state.currentPlayer)
        assertEquals(ShapeMasterPhase.READY, state.phase)
        assertTrue(state.ink.isEmpty())
        assertNull(state.result)
    }

    @Test
    fun `later players see the lowest score before theirs`() {
        viewModel.onPickShown()
        assertNull(state.lowest)
        play(steady())
        play(shaky())
        assertEquals(PlayerScore(TestPlayers.cleo, state.scores[1]), state.lowest)
        draw(steady())
        assertEquals(TestPlayers.cleo, state.lowest?.player)
    }

    @Test
    fun `the lowest score loses`() {
        viewModel.onPickShown()
        play(steady())
        play(shaky())
        assertNull(state.next)
        play(steady())
        assertEquals(ShapeMasterPhase.RESULTS, state.phase)
        assertEquals(listOf(TestPlayers.cleo), state.losers)
    }

    @Test
    fun `players tied on the lowest score lose together`() {
        viewModel.onPickShown()
        play(shaky())
        play(steady())
        play(shaky())
        assertEquals(setOf(TestPlayers.alice, TestPlayers.bruno), state.losers.toSet())
        val details = state.resultSpec().details as ResultDetails.Safe
        assertEquals(listOf("Cleo" to "${state.scores[1]}%"), details.safe.map { it.player.nickName to it.note })
        assertEquals("${state.scores[0]}%", details.statValue)
    }

    @Test
    fun `when everyone ties nobody is safe`() {
        viewModel.onPickShown()
        repeat(3) { play(steady()) }
        assertEquals(TestPlayers.roster.toSet(), state.losers.toSet())
        assertTrue((state.resultSpec().details as ResultDetails.Safe).safe.isEmpty())
    }

    private fun createViewModel(starterName: String?) = ShapeMasterViewModel(starterName, Random(3), memory)

    private fun assertRetry(problem: InkProblem?) {
        assertEquals(ShapeMasterPhase.READY, state.phase)
        assertEquals(problem, state.problem)
        assertTrue(state.ink.isEmpty())
        assertTrue(state.scores.isEmpty())
    }

    private fun play(ink: List<Offset>) {
        draw(ink)
        viewModel.onPass()
    }

    private fun draw(ink: List<Offset>) {
        viewModel.onInkStart(ink.first())
        ink.drop(1).forEach(viewModel::onInkMove)
        viewModel.onInkEnd()
    }

    private fun steady(): List<Offset> = InkSamples.perfect(state.shape)

    private fun shaky(): List<Offset> = InkSamples.wobbly(state.shape, 0.2f)
}
