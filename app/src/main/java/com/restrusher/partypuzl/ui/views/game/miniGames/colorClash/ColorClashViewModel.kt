package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.restrusher.partypuzl.data.models.Gender
import com.restrusher.partypuzl.data.models.InterestedIn
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.navigation.ColorClashRoute
import com.restrusher.partypuzl.ui.views.game.miniGames.common.COUNTDOWN_REVEAL_MS
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameChance
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Who plays, and whether the results show the loser. */
internal data class ClashSetup(val challenger: Player, val rival: Player, val showLoser: Boolean)

@HiltViewModel
class ColorClashViewModel internal constructor(setup: ClashSetup, chance: MiniGameChance) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(setup))
    val uiState: StateFlow<ColorClashState> = _uiState.asStateFlow()

    private val dealer = ClashDealer(chance.random)
    private val createdAt = chance.timeSource.markNow()

    /** When each half last got dots it could see, in ms since [createdAt]. */
    private val opensAt = DuelSeat.entries.associateWith { 0L }.toMutableMap()

    @Inject
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle.toRoute<ColorClashRoute>().toSetup(), MiniGameChance())

    init {
        viewModelScope.launch {
            countDown()
            startPlaying()
            runClock()
            endOnTime()
        }
    }

    /** A finger landed on [seat]'s half at [point], in that player's own view. */
    fun onTap(seat: DuelSeat, point: Offset) {
        val round = _uiState.value.round ?: return
        if (!_uiState.value.isLive || nowMs() < opensAt.getValue(seat) + LATE_TAP_GRACE_MS) return
        val dots = round.dots.getValue(seat)
        val tapped = dots.indexOfFirst { (it.centre - point).getDistance() <= CLASH_DOT_RADIUS }
        if (tapped == -1) return
        val kind = if (dots[tapped].color == round.target) ClashEffectKind.HIT else ClashEffectKind.WRONG
        settle(seat, ClashEffect(round.id, kind, dots, tapped))
    }

    private fun initialState(setup: ClashSetup) = ColorClashState(
        sides = mapOf(DuelSeat.BOTTOM to ClashSide(setup.challenger), DuelSeat.TOP to ClashSide(setup.rival)),
        showLoser = setup.showLoser
    )

    private suspend fun countDown() {
        for (value in COUNTDOWN_START downTo 0) {
            _uiState.update { it.copy(countdownValue = value) }
            delay(SECOND_MS)
        }
        _uiState.update { it.copy(phase = ColorClashPhase.REVEAL) }
        delay(COUNTDOWN_REVEAL_MS)
    }

    private fun startPlaying() {
        DuelSeat.entries.forEach { opensAt[it] = nowMs() }
        _uiState.update { it.copy(phase = ColorClashPhase.PLAY, round = dealer.deal(null)) }
    }

    private suspend fun runClock() = repeat(CLASH_SECONDS) {
        delay(SECOND_MS)
        _uiState.update { it.copy(secondsLeft = it.secondsLeft - 1) }
    }

    private fun endOnTime() = _uiState.update {
        val level = it.side(DuelSeat.BOTTOM).score == it.side(DuelSeat.TOP).score
        it.copy(phase = if (level) ColorClashPhase.LAST_POINT else ColorClashPhase.OVER)
    }

    private fun settle(seat: DuelSeat, effect: ClashEffect) {
        val hit = effect.kind == ClashEffectKind.HIT
        val wins = hit && _uiState.value.phase == ColorClashPhase.LAST_POINT
        _uiState.update { state ->
            state.withSide(seat) { it.copy(score = it.score + if (hit) 1 else 0, sittingOut = !hit, effect = effect) }
        }
        if (wins) _uiState.update { it.copy(phase = ColorClashPhase.OVER) } else dealNext(seat, effect)
        if (!hit) endSitOutLater(seat)
    }

    private fun dealNext(seat: DuelSeat, effect: ClashEffect) {
        val sitOut = if (effect.kind == ClashEffectKind.WRONG) SIT_OUT_MS else 0L
        opensAt[seat] = nowMs() + sitOut
        opensAt[seat.other] = maxOf(nowMs(), opensAt.getValue(seat.other))
        val next = dealer.deal(_uiState.value.round, mapOf(seat to effect.dots[effect.tapped].centre))
        _uiState.update { it.copy(round = next) }
    }

    private fun endSitOutLater(seat: DuelSeat) {
        viewModelScope.launch {
            delay(SIT_OUT_MS)
            _uiState.update { state -> state.withSide(seat) { it.copy(sittingOut = false) } }
        }
    }

    private fun nowMs(): Long = createdAt.elapsedNow().inWholeMilliseconds

    companion object {
        internal const val SIT_OUT_MS = 650L
        internal const val LATE_TAP_GRACE_MS = 250L
        private const val COUNTDOWN_START = 3
        private const val SECOND_MS = 1_000L
    }
}

private fun ColorClashRoute.toSetup() = ClashSetup(
    challenger = Player(0, player1Name, Gender.Unknown, InterestedIn.Man, photoPath = player1PhotoPath, avatarName = player1AvatarName),
    rival = Player(1, player2Name, Gender.Unknown, InterestedIn.Man, photoPath = player2PhotoPath, avatarName = player2AvatarName),
    showLoser = showLoser
)
