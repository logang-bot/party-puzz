package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class SimonSaysViewModel internal constructor(
    starterName: String?,
    private val random: Random,
    private val tones: SimonTones
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(starterName))
    val uiState: StateFlow<SimonSaysState> = _uiState.asStateFlow()

    private var tapJob: Job? = null

    @Inject
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle[STARTER_NAME_ARG], Random, SimonTonePlayer())

    /** Plays the colours to the current player. Ignored unless the game is waiting for it. */
    fun onStart() {
        if (_uiState.value.phase != SimonSaysPhase.READY) return
        _uiState.update { it.copy(phase = SimonSaysPhase.WATCH) }
        viewModelScope.launch {
            delay(QUIET_MS)
            _uiState.value.sequence.forEachIndexed { index, tile -> show(tile, index + 1) }
            delay(HAND_OVER_MS)
            _uiState.update { it.copy(phase = SimonSaysPhase.TURN, done = 0) }
        }
    }

    /** Checks a tap against the sequence. Ignored outside a turn, and once every colour is repeated. */
    fun onTileTapped(tile: Int) {
        val state = _uiState.value
        if (state.phase != SimonSaysPhase.TURN || state.done >= state.round) return
        tapJob?.cancel()
        val answer = state.sequence[state.done]
        if (tile == answer) repeatTile(tile, isLast = state.done + 1 == state.round) else endGame(SimonMiss(tile, answer))
    }

    /** Hands the phone to the next player, with one more colour to remember. */
    fun onPass() {
        if (_uiState.value.phase != SimonSaysPhase.CLEAR) return
        val added = randomTile()
        _uiState.update {
            it.copy(turnCount = it.turnCount + 1, sequence = it.sequence + added, phase = SimonSaysPhase.READY, done = 0)
        }
    }

    override fun onCleared() = tones.release()

    private fun initialState(starterName: String?): SimonSaysState {
        val players = GamePlayersList.PlayersList.toList()
        val starter = players.indexOfFirst { it.nickName == starterName }.coerceAtLeast(0)
        return SimonSaysState(players = players, starterIndex = starter, sequence = listOf(randomTile()))
    }

    private fun randomTile(): Int = random.nextInt(SIMON_TILE_COUNT)

    private suspend fun show(tile: Int, done: Int) {
        light(tile, done, LIT_MS)
        delay(LIT_MS)
        unlight()
        delay(BEAT_MS - LIT_MS)
    }

    private fun light(tile: Int, done: Int, durationMs: Long) {
        _uiState.update { it.copy(litTile = tile, done = done) }
        tones.play(tile, durationMs.toInt())
    }

    private fun unlight() = _uiState.update { it.copy(litTile = null) }

    private fun repeatTile(tile: Int, isLast: Boolean) {
        val litMs = if (isLast) LAST_TAP_LIT_MS else TAP_LIT_MS
        light(tile, _uiState.value.done + 1, litMs)
        tapJob = viewModelScope.launch {
            delay(litMs)
            unlight()
            if (isLast) clearTurn()
        }
    }

    private suspend fun clearTurn() {
        delay(LAST_TAP_HOLD_MS - LAST_TAP_LIT_MS)
        _uiState.update { it.copy(phase = SimonSaysPhase.CLEAR) }
    }

    private fun endGame(miss: SimonMiss) =
        _uiState.update { it.copy(phase = SimonSaysPhase.OUT, miss = miss, litTile = null) }

    private companion object {
        const val STARTER_NAME_ARG = "starterName"
        const val QUIET_MS = 500L
        const val LIT_MS = 420L
        const val BEAT_MS = 620L
        const val HAND_OVER_MS = 200L
        const val TAP_LIT_MS = 240L
        const val LAST_TAP_LIT_MS = 300L
        const val LAST_TAP_HOLD_MS = 400L
    }
}
