package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.data.models.PackCategory
import com.restrusher.partypuzl.data.models.Player

internal const val OUTCOME_SPIN_DURATION_MS = 2200L

enum class GameDealPhase { PLAYER_PICK, DEAL_CHOICE, SURPRISE_SPOTLIGHT, CHALLENGE_SHOWN }

enum class GameDealType { TRUTH_OR_DARE, STICKY_DARE, QUIZ, MINI_GAME }

/** Which pack category feeds this deal. */
val GameDealType.packCategory: PackCategory
    get() = when (this) {
        GameDealType.TRUTH_OR_DARE -> PackCategory.TRUTH_OR_DARE
        GameDealType.STICKY_DARE -> PackCategory.STICKY_DARE
        GameDealType.QUIZ -> PackCategory.QUIZ
        GameDealType.MINI_GAME -> PackCategory.MINI_GAME
    }

enum class OutcomeStage { SPINNING, REVEALED }

enum class TruthOrDareChoice { TRUTH, DARE }

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

sealed interface MiniGameResult

data class ScoredMiniGameResult(
    val player1Name: String,
    val player1Score: Int,
    val player2Name: String,
    val player2Score: Int
) : MiniGameResult {
    val winner: String?
        get() = when {
            player1Score > player2Score -> player1Name
            player2Score > player1Score -> player2Name
            else -> null
        }
}

/** A game everyone plays: who lost, more than one when they tied for last. */
data class LoserMiniGameResult(
    val loserNames: List<String>
) : MiniGameResult

data class GameScreenState(
    val players: List<Player> = emptyList(),
    // Deals the enabled question packs can actually supply. Defaults to everything so the first
    // frame renders normally; narrowed once QuestionPackContentLoader reports back.
    val enabledCategories: Set<PackCategory> = PackCategory.entries.toSet(),
    val dealPhase: GameDealPhase = GameDealPhase.DEAL_CHOICE,
    val roundNumber: Int = 0,
    val selectedPlayer: Player? = null,
    // Current deal
    val dealType: GameDealType? = null,
    val challengeText: String? = null,
    /** The pack the current prompt came from. Null for mini-games, which are not prompts. */
    val dealPack: DealPack? = null,
    // Deal picker — the last category played party-wide is promoted to the hero card
    val heroDealType: GameDealType = GameDealType.TRUTH_OR_DARE,
    // The category this player moved into the hero slot, for this turn only
    val promotedDealType: GameDealType? = null,
    val surpriseDealType: GameDealType? = null,
    // Bumped per "Surprise me" tap, so a re-tap restarts the spotlight rather than reusing
    // the composition the phase transition is still animating out
    val surpriseRequestId: Int = 0,
    // Set once the spotlight lands: the surprise deal is the only one left to play this turn
    val isSurpriseDealLocked: Boolean = false,
    // Truth or dare
    val truthOrDareChoice: TruthOrDareChoice? = null,
    // Quiz
    val quizQuestion: QuizQuestion? = null,
    val selectedAnswerIndex: Int? = null,
    // Sticky dare metadata (set alongside challengeText when dealType = STICKY_DARE)
    val stickyDarePresentContinuous: String? = null,
    val stickyDareDurationLabel: String? = null,
    val stickyDareDurationSeconds: Int? = null,
    // Active sticky dare timers
    val activeStickyDares: List<ActiveStickyDare> = emptyList(),
    // Mini-game
    val miniGame: MiniGame? = null,
    val miniGameOpponent: Player? = null,
    val miniGameResult: MiniGameResult? = null,
    /** Start was tapped on the intro; the game's own route is (or was) on screen. */
    val isMiniGamePlaying: Boolean = false,
    // Bar mode
    val barMode: BarModeState = BarModeState(),
    // Couples mode
    val couplesMode: CouplesModeState = CouplesModeState(),
    // Reward / punishment reveal — spins before it lands
    val outcomeStage: OutcomeStage? = null,
    // Camera request — decided at CHALLENGE_SHOWN, consumed after an accepted dare or a reward / punishment
    val pendingCameraRequest: Boolean = false,
    val showCameraRequest: Boolean = false,
    /** The outcome on screen punishes a sticky dare cancelled from the sheet, not this turn's deal. */
    val isCancelledDareOutcome: Boolean = false
) {
    /** The selected player, from the moment the turn intro has revealed who they are. */
    val revealedPlayer: Player?
        get() = selectedPlayer.takeIf { dealPhase != GameDealPhase.PLAYER_PICK }

    val isModeActive: Boolean
        get() = barMode.isActive || couplesMode.isActive

    /** The mini-game intro is on screen: a mini-game was dealt and hasn't been played yet. */
    val isMiniGameIntroShown: Boolean
        get() = dealPhase == GameDealPhase.CHALLENGE_SHOWN && dealType == GameDealType.MINI_GAME &&
                miniGame != null && miniGameResult == null

    val hasActiveModeEvent: Boolean
        get() = barMode.activeEvent != null || couplesMode.activeEvent != null

    /** The roll has landed and its result is on screen. */
    val isOutcomeRevealed: Boolean
        get() = hasActiveModeEvent && outcomeStage == OutcomeStage.REVEALED

    /** A real reward or punishment — the bar deck's "no action" tie isn't one. */
    val hasRewardOrPunishment: Boolean
        get() = couplesMode.activeEvent != null ||
                (barMode.activeEvent != null && barMode.activeEvent != BarEvent.NoAction)

    val activeEventCategory: EventCategory?
        get() = couplesMode.activeEvent?.category ?: barMode.activeEvent?.category

    val availableDealTypes: List<GameDealType>
        get() = GameDealType.entries.filter { dealType ->
            dealType.packCategory in enabledCategories &&
                    (dealType != GameDealType.MINI_GAME || players.size >= MINI_GAME_MIN_PLAYERS)
        }

    val resolvedHeroDealType: GameDealType
        get() = heroDealType.takeIf { it in availableDealTypes }
            ?: availableDealTypes.firstOrNull()
            ?: GameDealType.TRUTH_OR_DARE

    val pickerHeroDealType: GameDealType
        get() = promotedDealType?.takeIf { it in availableDealTypes } ?: resolvedHeroDealType

    val compactDealTypes: List<GameDealType>
        get() = availableDealTypes - pickerHeroDealType

    val isChallengeDismissible: Boolean
        get() = when (dealType) {
            GameDealType.TRUTH_OR_DARE -> truthOrDareChoice != null
            GameDealType.STICKY_DARE -> true
            GameDealType.QUIZ -> selectedAnswerIndex != null
            GameDealType.MINI_GAME -> miniGameResult != null
            null -> false
        }

    private companion object {
        const val MINI_GAME_MIN_PLAYERS = 2
    }
}
