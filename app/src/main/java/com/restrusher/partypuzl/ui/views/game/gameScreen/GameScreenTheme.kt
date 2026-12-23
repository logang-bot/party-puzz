package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.local.appData.appDataSource.GameOptionsSource
import com.restrusher.partypuzl.ui.common.gameModeTheme
import com.restrusher.partypuzl.ui.theme.AccentCoral
import com.restrusher.partypuzl.ui.theme.AccentLime
import com.restrusher.partypuzl.ui.theme.AccentPink
import com.restrusher.partypuzl.ui.theme.AccentViolet
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.BrandTeal
import com.restrusher.partypuzl.ui.theme.BrandTealDeep
import com.restrusher.partypuzl.ui.theme.BrandTealShade
import com.restrusher.partypuzl.ui.theme.PageBackground
import com.restrusher.partypuzl.ui.theme.TintStrength
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.views.game.gameScreen.outcome.activeOutcomeTheme

/** The turn phases reach the page base higher up than a normal screen does. */
private const val TURN_BASE_STOP = 0.55f

private const val BACKGROUND_FADE_MS = 500

/** The photo moment blooms from just below the top rather than from the very edge. */
private const val PHOTO_GLOW_CENTER_Y = 0.2f
private const val PHOTO_BASE_STOP = 0.7f

private const val OUTCOME_GLOW_CENTER_Y = 0.1f
private const val OUTCOME_BASE_STOP = 0.65f

/**
 * Background for the game screen, which changes with the turn rather than staying put.
 *
 * Picking a deal washes the screen in the game mode's colour, so Bar, Couples and Party Puzl each
 * feel like their own room; revealing a challenge switches the wash to that deal's own accent, so
 * a truth and a dare do not look alike. Reward/punishment spins over the flat base, then blooms in
 * the outcome's own colour once it lands.
 *
 * The mode palette is the same one the mode cards and party cards use, from [gameModeTheme].
 */
@Composable
internal fun rememberGameBackground(
    uiState: GameScreenState,
    gameModeNameRes: Int? = GameOptionsSource.currentGameModeNameRes,
): PageBackground {
    val modeTint = gameModeTheme(gameModeNameRes).gradientColors.first()
    // Once a truth-or-dare pick is made, the reveal follows the pick's own accent rather than the
    // shared truth-or-dare pink — a truth reads teal, a dare reads pink.
    val dealTint = uiState.truthOrDareChoice?.accent?.tone ?: uiState.dealType?.accent?.tone
    val introAccent = uiState.miniGame?.accent?.primary?.takeIf { uiState.isMiniGameIntroShown }
    val outcomeTint = uiState.activeOutcomeTheme?.gradient?.first()?.takeIf { uiState.isOutcomeRevealed }
    return remember(uiState.dealPhase, uiState.hasActiveModeEvent, uiState.showCameraRequest, modeTint, dealTint, introAccent, outcomeTint) {
        when {
            outcomeTint != null -> PageBackground.TintedGlow(
                tint = outcomeTint,
                strength = TintStrength.Strong,
                centerYRatio = OUTCOME_GLOW_CENTER_Y,
                baseStop = OUTCOME_BASE_STOP,
            )
            uiState.hasActiveModeEvent -> PageBackground.Flat
            uiState.showCameraRequest -> PageBackground.TintedGlow(
                tint = modeTint,
                strength = TintStrength.Prominent,
                centerYRatio = PHOTO_GLOW_CENTER_Y,
                baseStop = PHOTO_BASE_STOP,
            )
            introAccent != null -> PageBackground.MiniGameIntro(introAccent)
            uiState.dealPhase == GameDealPhase.CHALLENGE_SHOWN ->
                PageBackground.TintedGlow(tint = dealTint)
            else -> PageBackground.Tinted(tint = modeTint, baseStop = TURN_BASE_STOP)
        }
    }
}

/** Paints [background] behind the game, cross-fading whenever the turn changes it. */
@Composable
internal fun AnimatedGameBackground(background: PageBackground, modifier: Modifier = Modifier) {
    Crossfade(targetState = background, animationSpec = tween(BACKGROUND_FADE_MS), label = "gameBackground") {
        Box(modifier = modifier.fillMaxSize().appBackground(it))
    }
}

/** Visual identity of one pickable deal, shared by the deal picker and the surprise reel. */
internal data class DealAccent(
    val tone: Color,
    val gradient: List<Color>,
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int,
    @StringRes val kickerRes: Int,
    @StringRes val blurbRes: Int
)

internal val truthAccent = DealAccent(
    tone = BrandTeal,
    gradient = listOf(BrandTeal, BrandTealShade),
    iconRes = R.drawable.ic_deal_truth_brain,
    labelRes = R.string.truth,
    kickerRes = R.string.deal_kicker_truth,
    blurbRes = R.string.deal_blurb_truth
)

internal val dareAccent = DealAccent(
    tone = AccentPink,
    gradient = listOf(AccentPink, AccentViolet),
    iconRes = R.drawable.ic_deal_dare_flame,
    labelRes = R.string.dare,
    kickerRes = R.string.deal_kicker_dare,
    blurbRes = R.string.deal_blurb_dare
)

private val truthOrDareAccent = DealAccent(
    tone = AccentPink,
    gradient = listOf(AccentPink, AccentViolet),
    iconRes = R.drawable.ic_deal_dare_flame,
    labelRes = R.string.truth_or_dare,
    kickerRes = R.string.deal_kicker_dare,
    blurbRes = R.string.deal_blurb_dare
)

private val quizAccent = DealAccent(
    tone = AccentLime,
    gradient = listOf(AccentLime, BrandTealDeep),
    iconRes = R.drawable.ic_deal_trivia_trophy,
    labelRes = R.string.quiz_title,
    kickerRes = R.string.deal_kicker_quiz,
    blurbRes = R.string.deal_blurb_quiz
)

private val stickyDareAccent = DealAccent(
    tone = AccentViolet,
    gradient = listOf(AccentViolet, BrandTealShade),
    iconRes = R.drawable.ic_deal_sticky_sparkle,
    labelRes = R.string.sticky_dares,
    kickerRes = R.string.deal_kicker_sticky_dare,
    blurbRes = R.string.deal_blurb_sticky_dare
)

private val miniGameAccent = DealAccent(
    tone = AccentYellow,
    gradient = listOf(AccentYellow, AccentCoral),
    iconRes = R.drawable.ic_deal_minigame_dice,
    labelRes = R.string.mini_games,
    kickerRes = R.string.deal_kicker_mini_game,
    blurbRes = R.string.deal_blurb_mini_game
)

internal val GameDealType.accent: DealAccent
    get() = when (this) {
        GameDealType.TRUTH_OR_DARE -> truthOrDareAccent
        GameDealType.QUIZ -> quizAccent
        GameDealType.STICKY_DARE -> stickyDareAccent
        GameDealType.MINI_GAME -> miniGameAccent
    }

internal val TruthOrDareChoice.accent: DealAccent
    get() = when (this) {
        TruthOrDareChoice.TRUTH -> truthAccent
        TruthOrDareChoice.DARE -> dareAccent
    }

internal val dealTones: List<Color> = GameDealType.entries.map { it.accent.tone }

internal val dealCardShape = RoundedCornerShape(22.dp)
internal val dealCompactShape = RoundedCornerShape(16.dp)
internal val playerCardShape = RoundedCornerShape(11.dp)
