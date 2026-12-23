package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class ShapeMasterViewModel internal constructor(
    starterName: String?,
    private val random: Random,
    private val memory: ShapeMasterMemory
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(starterName))
    val uiState: StateFlow<ShapeMasterState> = _uiState.asStateFlow()

    @Inject
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle[STARTER_NAME_ARG], Random, ShapeMasterMemory.shared)

    /** Everyone has seen the shape, so the first player can draw. */
    fun onPickShown() = updateIn(ShapeMasterPhase.PICK) { it.copy(phase = ShapeMasterPhase.READY) }

    /** Starts a line. One left unfinished, because its touch never ended, is replaced. */
    fun onInkStart(point: Offset) = updateIn(ShapeMasterPhase.READY, ShapeMasterPhase.DRAW) {
        it.copy(phase = ShapeMasterPhase.DRAW, ink = listOf(point), problem = null)
    }

    fun onInkMove(point: Offset) = updateIn(ShapeMasterPhase.DRAW) {
        if ((point - it.ink.last()).getDistance() < MIN_STEP) it else it.copy(ink = it.ink + point)
    }

    /** Scores the line, or asks for another when it doesn't count. */
    fun onInkEnd() = updateIn(ShapeMasterPhase.DRAW) { state ->
        val problem = inkProblem(state.ink)
        if (problem == null) scored(state) else state.copy(phase = ShapeMasterPhase.READY, ink = emptyList(), problem = problem)
    }

    /** The system took the touch away, so the line is dropped without blaming the player. */
    fun onInkCancel() = updateIn(ShapeMasterPhase.DRAW) { it.copy(phase = ShapeMasterPhase.READY, ink = emptyList()) }

    /** Hands the phone to the next player, or ends the game after the last one. */
    fun onPass() = updateIn(ShapeMasterPhase.SCORED) {
        if (it.next == null) it.copy(phase = ShapeMasterPhase.RESULTS)
        else it.copy(phase = ShapeMasterPhase.READY, turn = it.turn + 1, ink = emptyList(), result = null)
    }

    private fun initialState(starterName: String?): ShapeMasterState {
        val players = GamePlayersList.PlayersList.toList()
        val starter = players.indexOfFirst { it.nickName == starterName }.coerceAtLeast(0)
        val shape = pickShape(memory.lastShape, random).also { memory.lastShape = it }
        return ShapeMasterState(players = players, starterIndex = starter, shape = shape)
    }

    private fun updateIn(vararg phases: ShapeMasterPhase, change: (ShapeMasterState) -> ShapeMasterState) =
        _uiState.update { if (it.phase in phases) change(it) else it }

    private fun scored(state: ShapeMasterState): ShapeMasterState {
        val result = scoreShape(state.ink, state.shape)
        return state.copy(phase = ShapeMasterPhase.SCORED, result = result, scores = state.scores + result.percent)
    }

    private companion object {
        const val STARTER_NAME_ARG = "starterName"
        const val MIN_STEP = 2.5f
    }
}
