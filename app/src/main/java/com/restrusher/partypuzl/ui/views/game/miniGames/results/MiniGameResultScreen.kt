package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.BrandTeal
import com.restrusher.partypuzl.ui.theme.ResultConfettiPink
import com.restrusher.partypuzl.ui.theme.ResultLoseTone
import com.restrusher.partypuzl.ui.theme.ResultTieTone
import com.restrusher.partypuzl.ui.theme.ResultTone
import com.restrusher.partypuzl.ui.theme.ResultWinTone
import com.restrusher.partypuzl.ui.views.game.miniGames.common.AccentPillButton
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.cameraShake
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn

/** The entrance is over by now: bars filled, Continue in place. */
private const val SCENE_SECONDS = 2.2f

/** The height the layout is drawn for, between the system bars; shorter screens scale it down. */
private val ResultDesignHeight = 760.dp

/**
 * The results screen every mini-game ends on: the word, the player(s) it is about, the badge,
 * the numbers, and Continue. Always dark. With reduce motion on, the finished frame fades in.
 */
@Composable
fun MiniGameResultScreen(spec: MiniGameResultSpec, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val animate = !reduceMotion
    val clock = rememberSceneClock(SCENE_SECONDS, frozen = reduceMotion)
    val tone = spec.kind.tone()
    val (heroTint, heroTint2) = spec.heroes.first().tint
    val glow = tone.glow ?: heroTint
    val confetti = if (spec.kind == ResultKind.WIN) listOf(AccentYellow, Color.White, heroTint, heroTint2, ResultConfettiPink) else emptyList()
    Box(modifier = modifier.fillMaxSize().background(tone.background).fadeInWhen(reduceMotion)) {
        Box(modifier = Modifier.fillMaxSize().then(if (spec.kind == ResultKind.LOSE) Modifier.cameraShake(clock, SceneBeat(0.05f, 0.6f)) else Modifier)) {
            ResultBackdrop(BackdropColors(tone.background, glow, tone.floor ?: heroTint2, confetti), animate = animate)
            FitToHeight(ResultDesignHeight, Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                ResultHeadline(stringResource(spec.kind.wordRes()), HeadlineColors(tone.word, glow, confetti), clock, animate = animate)
                ResultHeroes(spec, clock, animate = animate)
                Spacer(Modifier.weight(0.4f))
                ResultNameBadge(spec, NameBadgeColors(glow, tone.badge), clock)
                Spacer(Modifier.height(18.dp).weight(0.3f, fill = false))
                when (val details = spec.details) {
                    is ResultDetails.Scores -> ResultScoreCard(details, clock)
                    is ResultDetails.Safe -> ResultSafeRow(details, tone.background, clock)
                }
                Spacer(Modifier.weight(1f))
                AccentPillButton(
                    text = stringResource(R.string.mini_game_result_continue),
                    color = BrandTeal,
                    onClick = onContinue,
                    trailingIconRes = R.drawable.ic_keyboard_arrow_right,
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 22.dp).riseIn(clock, 1.4f)
                )
            }
        }
        if (animate) EntranceFlash(tone.flash, clock)
    }
}

/**
 * Lays [content] out as a column at least [designHeight] tall, shrinking the whole thing
 * evenly when the screen is shorter, so nothing is pushed off the bottom.
 */
@Composable
private fun FitToHeight(designHeight: Dp, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(contentAlignment = Alignment.Center, modifier = modifier) {
        val scale = (maxHeight / designHeight).coerceAtMost(1f)
        Column(
            content = content,
            modifier = Modifier
                .requiredSize(maxWidth / scale, maxHeight / scale)
                .graphicsLayer { scaleX = scale; scaleY = scale }
        )
    }
}

@Composable
private fun EntranceFlash(color: Color, clock: SceneClock) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = keyframes(clock.progress(0f, 0.55f), 0f to 0f, 0.07f to 1f, 1f to 0f) }
            .background(color)
    )
}

@Composable
private fun Modifier.fadeInWhen(enabled: Boolean): Modifier {
    val alpha = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(enabled) { if (enabled) alpha.animateTo(1f, tween(400)) }
    return graphicsLayer { this.alpha = alpha.value }
}

private fun ResultKind.tone(): ResultTone = when (this) {
    ResultKind.WIN -> ResultWinTone
    ResultKind.LOSE -> ResultLoseTone
    ResultKind.TIE -> ResultTieTone
}

private fun ResultKind.wordRes(): Int = when (this) {
    ResultKind.WIN -> R.string.mini_game_result_winner
    ResultKind.LOSE -> R.string.mini_game_result_oops
    ResultKind.TIE -> R.string.mini_game_result_tie
}

@Preview(name = "MiniGameResultScreen", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun MiniGameResultScreenPreview() {
    MiniGameResultScreen(previewWinSpec, {})
}

@Preview(name = "MiniGameResultScreen – Dark", showBackground = true, widthDp = 400, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameResultScreenDarkPreview() {
    MiniGameResultScreen(previewSharedLoseSpec, {})
}

@Preview(name = "MiniGameResultScreen – Lose", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun MiniGameResultScreenLosePreview() {
    MiniGameResultScreen(previewGroupLoseSpec, {})
}

@Preview(name = "MiniGameResultScreen – Tie, short phone", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun MiniGameResultScreenTiePreview() {
    MiniGameResultScreen(previewTieSpec, {})
}
