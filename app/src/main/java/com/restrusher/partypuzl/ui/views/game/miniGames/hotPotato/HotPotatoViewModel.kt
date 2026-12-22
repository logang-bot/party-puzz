package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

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
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Where the game gets its luck and its time, so tests can fix both. */
internal class HotPotatoChance(
    val random: Random = Random,
    val timeSource: TimeSource = TimeSource.Monotonic
)

@HiltViewModel
class HotPotatoViewModel internal constructor(
    starterName: String?,
    private val chance: HotPotatoChance
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(starterName))
    val uiState: StateFlow<HotPotatoState> = _uiState.asStateFlow()

    private val fuse = drawFuse(chance.random)
    private var startedAt: TimeMark = chance.timeSource.markNow()
    private var fuseJob: Job? = null

    @Inject
    constructor(savedStateHandle: SavedStateHandle) : this(savedStateHandle[STARTER_NAME_ARG], HotPotatoChance())

    init {
        viewModelScope.launch {
            countDown()
            reveal()
            startGame()
        }
    }

    /** Tosses the potato to the next player. Ignored unless someone is holding it. */
    fun onDoubleTapped() {
        val state = _uiState.value
        if (state.phase != HotPotatoPhase.HOLD || state.players.size < 2) return
        fuseJob?.cancel()
        _uiState.update { it.copy(phase = HotPotatoPhase.PASS, incoming = nextHold(it)) }
        viewModelScope.launch {
            delay(TOSS_DURATION_MS)
            land()
        }
    }

    private fun initialState(starterName: String?): HotPotatoState {
        val players = GamePlayersList.PlayersList.toList()
        val starter = players.indexOfFirst { it.nickName == starterName }.coerceAtLeast(0)
        return HotPotatoState(
            players = players,
            countdownValue = COUNTDOWN_START,
            hold = PotatoHold(starter, pickPotatoLook(null, chance.random))
        )
    }

    private suspend fun countDown() {
        for (value in COUNTDOWN_START downTo 0) {
            _uiState.update { it.copy(countdownValue = value) }
            delay(COUNTDOWN_STEP_MS)
        }
    }

    private suspend fun reveal() {
        _uiState.update { it.copy(phase = HotPotatoPhase.REVEAL) }
        delay(REVEAL_DURATION_MS)
    }

    private fun startGame() {
        startedAt = chance.timeSource.markNow()
        _uiState.update { it.copy(phase = HotPotatoPhase.HOLD) }
    }

    private fun nextHold(state: HotPotatoState): PotatoHold = PotatoHold(
        holderIndex = (state.hold.holderIndex + 1) % state.players.size,
        look = pickPotatoLook(state.hold.look, chance.random),
        passes = state.hold.passes + 1
    )

    private fun land() {
        _uiState.update { it.copy(phase = HotPotatoPhase.HOLD, hold = it.incoming ?: it.hold, incoming = null) }
        lightFuse()
    }

    private fun lightFuse() {
        val now = elapsedMs()
        val boomAt = fuse.boomAtMs(_uiState.value.hold.passes, landedAtMs = now) ?: return
        fuseJob = viewModelScope.launch {
            delay(boomAt - now)
            explode()
        }
    }

    private fun explode() = _uiState.update { it.copy(phase = HotPotatoPhase.BOOM, elapsedMs = elapsedMs()) }

    private fun elapsedMs(): Long = startedAt.elapsedNow().inWholeMilliseconds

    companion object {
        internal const val TOSS_DURATION_MS = 600L
        internal const val REVEAL_DURATION_MS = 400L
        private const val STARTER_NAME_ARG = "starterName"
        private const val COUNTDOWN_START = 3
        private const val COUNTDOWN_STEP_MS = 1_000L
    }
}
