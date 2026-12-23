package com.restrusher.partypuzl.ui.views.game.gameScreen.outcome

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.AccentPink
import com.restrusher.partypuzl.ui.theme.AccentRose
import com.restrusher.partypuzl.ui.theme.AccentViolet
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.OutcomePunishCrimson
import com.restrusher.partypuzl.ui.theme.OutcomePunishMidnight
import com.restrusher.partypuzl.ui.theme.OutcomePunishPlum
import com.restrusher.partypuzl.ui.theme.OutcomePunishRoseDeep
import com.restrusher.partypuzl.ui.views.game.gameScreen.EventCategory
import com.restrusher.partypuzl.ui.views.game.gameScreen.GameScreenState

internal enum class OutcomeMode { BAR, COUPLES }

/**
 * Which mode owns the event currently on screen. Couples wins ties because Party Puzl can leave
 * both sub-modes active, and the couples visual is the more specific one.
 */
internal val GameScreenState.activeOutcomeMode: OutcomeMode?
    get() = when {
        couplesMode.activeEvent != null -> OutcomeMode.COUPLES
        barMode.activeEvent != null -> OutcomeMode.BAR
        else -> null
    }

/**
 * Look of one reward / punishment reveal. Rewards run bright and warm, punishments run dark and
 * saturated, so the two read differently across the room before anybody reads the text.
 */
internal data class OutcomeTheme(
    val gradient: List<Color>,
    val tone: Color,
    @DrawableRes val iconRes: Int,
    @StringRes val kickerRes: Int,
    @StringRes val rollingRes: Int,
    val reveal: OutcomeRevealLook
)

/** What only the landed screen shows; the roll never reads it. */
internal data class OutcomeRevealLook(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    @DrawableRes val flourishIconRes: Int,
    val onGradient: Color
)

private val couplesReward = OutcomeTheme(
    gradient = listOf(AccentPink, AccentViolet),
    tone = AccentPink,
    iconRes = R.drawable.ic_couples,
    kickerRes = R.string.outcome_reward,
    rollingRes = R.string.outcome_rolling_reward,
    reveal = OutcomeRevealLook(
        labelRes = R.string.outcome_label_couples_reward,
        iconRes = R.drawable.ic_couples,
        flourishIconRes = R.drawable.ic_couples,
        onGradient = Color.White
    )
)

private val couplesPunishment = OutcomeTheme(
    gradient = listOf(OutcomePunishRoseDeep, OutcomePunishPlum),
    tone = AccentRose,
    iconRes = R.drawable.ic_couples,
    kickerRes = R.string.outcome_punishment,
    rollingRes = R.string.outcome_rolling_punishment,
    reveal = OutcomeRevealLook(
        labelRes = R.string.outcome_label_couples_punishment,
        iconRes = R.drawable.ic_heart_outline,
        flourishIconRes = R.drawable.ic_couples,
        onGradient = Color.White
    )
)

private val barReward = OutcomeTheme(
    gradient = listOf(AccentYellow, AccentPink),
    tone = AccentYellow,
    iconRes = R.drawable.ic_sports_bar,
    kickerRes = R.string.outcome_reward,
    rollingRes = R.string.outcome_rolling_reward,
    reveal = OutcomeRevealLook(
        labelRes = R.string.outcome_label_bar_reward,
        iconRes = R.drawable.ic_bar,
        flourishIconRes = R.drawable.ic_deal_sticky_sparkle,
        onGradient = BrandInk
    )
)

private val barPunishment = OutcomeTheme(
    gradient = listOf(OutcomePunishCrimson, OutcomePunishMidnight),
    tone = OutcomePunishCrimson,
    iconRes = R.drawable.ic_whatshot,
    kickerRes = R.string.outcome_punishment,
    rollingRes = R.string.outcome_rolling_punishment,
    reveal = OutcomeRevealLook(
        labelRes = R.string.outcome_label_bar_punishment,
        iconRes = R.drawable.ic_deal_dare_flame,
        flourishIconRes = R.drawable.ic_deal_dare_flame,
        onGradient = Color.White
    )
)

internal fun outcomeTheme(mode: OutcomeMode, category: EventCategory): OutcomeTheme = when {
    mode == OutcomeMode.COUPLES && category == EventCategory.REWARD -> couplesReward
    mode == OutcomeMode.COUPLES -> couplesPunishment
    category == EventCategory.REWARD -> barReward
    else -> barPunishment
}

/** The look of the outcome on screen, or null when there is none. */
internal val GameScreenState.activeOutcomeTheme: OutcomeTheme?
    get() {
        val mode = activeOutcomeMode ?: return null
        val category = activeEventCategory ?: return null
        return outcomeTheme(mode, category)
    }
