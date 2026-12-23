package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.restrusher.partypuzl.data.models.Gender
import com.restrusher.partypuzl.data.models.InterestedIn
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.navigation.TapWarRoute
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSetup
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class TapWarViewModel internal constructor(setup: DuelSetup) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(setup))
    val uiState: StateFlow<TapWarState> = _uiState.asStateFlow()

    private val clockJob = viewModelScope.launch {
        countDown()
        _uiState.update { it.copy(phase = TapWarPhase.PLAY) }
        runClock()
        endGame()
    }

    @Inject
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle.toRoute<TapWarRoute>().toSetup())

    /** A finger landed on [seat]'s half. */
    fun onTap(seat: DuelSeat) {
        if (_uiState.value.phase != TapWarPhase.PLAY) return
        _uiState.update { it.withTap(seat) }
        if (abs(_uiState.value.lead) < 1f) return
        clockJob.cancel()
        endGame()
    }

    private fun initialState(setup: DuelSetup) = TapWarState(
        sides = mapOf(DuelSeat.BOTTOM to TapSide(setup.challenger), DuelSeat.TOP to TapSide(setup.rival)),
        showLoser = setup.showLoser
    )

    private suspend fun countDown() {
        for (value in COUNTDOWN_START downTo 0) {
            _uiState.update { it.copy(countdownValue = value) }
            delay(SECOND_MS)
        }
    }

    private suspend fun runClock() = repeat(TAP_WAR_SECONDS) {
        delay(SECOND_MS)
        _uiState.update { it.copy(secondsLeft = it.secondsLeft - 1) }
    }

    private fun endGame() = _uiState.update { it.copy(phase = TapWarPhase.OVER) }

    companion object {
        private const val COUNTDOWN_START = 3
        private const val SECOND_MS = 1_000L
    }
}

private fun TapWarRoute.toSetup() = DuelSetup(
    challenger = Player(0, player1Name, Gender.Unknown, InterestedIn.Man, photoPath = player1PhotoPath, avatarName = player1AvatarName),
    rival = Player(1, player2Name, Gender.Unknown, InterestedIn.Man, photoPath = player2PhotoPath, avatarName = player2AvatarName),
    showLoser = showLoser
)
