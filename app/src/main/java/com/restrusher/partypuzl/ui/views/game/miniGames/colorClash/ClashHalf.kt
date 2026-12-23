package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelHalfGlow
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelHalfHeader
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelHint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelStageWidth
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.onTouchDown
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val EFFECT_SECONDS = 0.8f

/** What moves a half: the script of its last tap, and whether to [animate] or only fade. */
@Immutable
internal data class ClashMotion(val clock: SceneClock, val animate: Boolean)

/** The script of [effect], started again for every tap. */
@Composable
internal fun rememberClashClock(effect: ClashEffect?): SceneClock =
    key(effect?.roundId) { rememberSceneClock(EFFECT_SECONDS, fullSpeed = true) }

/** Behind a half: its player's glow, or red after a wrong tap. */
@Composable
internal fun ClashHalfBackdrop(effect: ClashEffect?, color: Color, clock: SceneClock, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        DuelHalfGlow(color)
        if (effect?.kind == ClashEffectKind.WRONG) ClashWrongBackdrop(clock)
    }
}

/** One player's half, as they see it: the seconds, their name, their dots and what their last tap did. */
@Composable
internal fun ClashHalf(
    state: ColorClashState,
    seat: DuelSeat,
    motion: ClashMotion,
    hint: String?,
    onTap: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val side = state.side(seat)
    val (clock, animate) = motion
    val hit = side.effect?.takeIf { it.kind == ClashEffectKind.HIT }?.let { it.dots[it.tapped] }
    val wrong = side.effect?.takeIf { it.kind == ClashEffectKind.WRONG }
    Box(modifier.width(DuelStageWidth).fillMaxHeight().onTouchDown(onTap)) {
        if (hit != null) ClashHitGlow(hit, clock)
        Box(Modifier.fillMaxSize().then(if (wrong != null && animate) Modifier.wrongShake(clock) else Modifier)) {
            DuelHalfHeader(side.player.nickName, state.clock)
            if (wrong != null) ClashWrongDots(wrong, clock)
            val dots = state.dotsFor(seat)
            if (dots.isNotEmpty()) key(state.round?.id) { ClashDots(dots, animate, onTap) }
        }
        if (hit != null) ClashHitEffect(hit, clock, animate)
        if (hint != null) DuelHint(hint, Modifier.align(Alignment.BottomCenter))
    }
}

@Preview(name = "ClashHalf", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun ClashHalfPreview() {
    val state = previewClashState.withSide(DuelSeat.BOTTOM) { it.copy(effect = previewHit) }
    ClashHalf(state, DuelSeat.BOTTOM, ClashMotion(rememberSceneClock(0.1f, frozen = true), animate = true), "TAP THE COLOR IN THE MIDDLE", {})
}

@Preview(name = "ClashHalf – Dark, wrong", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClashHalfDarkPreview() {
    val clock = rememberSceneClock(0.2f, frozen = true)
    val state = previewClashState.withSide(DuelSeat.TOP) { it.copy(effect = previewWrong, sittingOut = true) }
    ClashHalfBackdrop(previewWrong, previewClashTints.getValue(DuelSeat.TOP).primary, clock)
    ClashHalf(state, DuelSeat.TOP, ClashMotion(clock, animate = true), null, {})
}
