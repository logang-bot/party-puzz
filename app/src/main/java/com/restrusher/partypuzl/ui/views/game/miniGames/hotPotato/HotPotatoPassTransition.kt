package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val PASS_SECONDS = HotPotatoViewModel.TOSS_DURATION_MS / 1000f
private const val CROSS_FADE_SECONDS = 0.3f

private val ExitEasing = CubicBezierEasing(0.5f, 0f, 1f, 0.6f)
private val EnterEasing = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1.12f)
private val TossUpEasing = CubicBezierEasing(0.2f, 0.75f, 0.4f, 1f)
private val TossDownEasing = CubicBezierEasing(0.55f, 0f, 0.85f, 0.45f)
private val SquashOrigin = TransformOrigin(0.5f, 1f)

/** The two turns a pass goes between. */
@Immutable
internal data class PotatoPass(val from: PotatoTurn, val to: PotatoTurn)

/** The potato is tossed up, the old holder leaves to the left, and the new one slides in and catches it. */
@Composable
internal fun HotPotatoPassTransition(
    pass: PotatoPass,
    seconds: () -> Float,
    modifier: Modifier = Modifier,
    clock: SceneClock = rememberSceneClock(PASS_SECONDS)
) {
    Box(modifier = modifier.fillMaxSize().background(MiniGameSceneBase)) {
        HotPotatoHoldScreen(pass.from, seconds, Modifier.leaving(clock), HoldMotion(showPotato = false))
        HotPotatoHoldScreen(pass.to, seconds, Modifier.arriving(clock), HoldMotion(showPotato = false, landing = clock))
        PotatoStage {
            PotatoSpot(Modifier.tossed(clock)) {
                HotPotatoArt(PotatoCondition(pass.from.heat), seconds, Modifier.squashed(clock))
            }
        }
    }
}

/** The reduce-motion pass: the new holder simply fades in over the old one. */
@Composable
internal fun HotPotatoPassCrossFade(pass: PotatoPass, modifier: Modifier = Modifier) {
    val elapsed by rememberAmbientSeconds()
    Box(modifier = modifier.fillMaxSize()) {
        HotPotatoHoldScreen(pass.from, { 0f })
        HotPotatoHoldScreen(pass.to, { 0f }, Modifier.graphicsLayer { alpha = (elapsed / CROSS_FADE_SECONDS).coerceIn(0f, 1f) })
    }
}

private fun Modifier.leaving(clock: SceneClock): Modifier = graphicsLayer {
    val p = ExitEasing.transform(clock.progress(0f, 0.33f))
    alpha = 1f - p
    translationX = -130f * p * density
    rotationZ = -8f * p
    scaleX = 1f - 0.14f * p
    scaleY = 1f - 0.14f * p
}

private fun Modifier.arriving(clock: SceneClock): Modifier = graphicsLayer {
    val p = EnterEasing.transform(clock.progress(0.168f, 0.312f))
    alpha = p.coerceIn(0f, 1f)
    translationX = 150f * (1f - p) * density
    rotationZ = 8f * (1f - p)
    scaleX = 0.9f + 0.1f * p
    scaleY = 0.9f + 0.1f * p
}

/** The toss (`hp-p-fly`): up and to the left for 0.24 s, growing towards the viewer, then back down, two full turns in all. */
private fun Modifier.tossed(clock: SceneClock): Modifier = graphicsLayer {
    val up = TossUpEasing.transform(clock.progress(0f, 0.24f))
    val down = TossDownEasing.transform(clock.progress(0.24f, 0.24f))
    val height = up - down
    translationX = -110f * height * density
    translationY = -430f * height * density
    rotationZ = 360f * (up + down)
    scaleX = 1f + 0.55f * height
    scaleY = 1f + 0.55f * height
}

private fun Modifier.squashed(clock: SceneClock): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(0.432f, 0.168f))
    scaleX = keyframes(p, 0f to 1f, 0.35f to 1.28f, 0.7f to 0.92f, 1f to 1f)
    scaleY = keyframes(p, 0f to 1f, 0.35f to 0.7f, 0.7f to 1.1f, 1f to 1f)
    transformOrigin = SquashOrigin
}

private fun previewPass() = PotatoPass(previewTurn(PotatoLook.HOT), checkNotNull(previewPotatoState.incomingTurn()))

@Preview(name = "HotPotatoPassTransition – In the air", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoPassTransitionPreview() {
    HotPotatoPassTransition(previewPass(), { 0f }, clock = rememberSceneClock(0.25f, frozen = true))
}

@Preview(name = "HotPotatoPassTransition – Dark, catch", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoPassTransitionDarkPreview() {
    HotPotatoPassTransition(previewPass(), { 0f }, clock = rememberSceneClock(0.5f, frozen = true))
}

@Preview(name = "HotPotatoPassCrossFade", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoPassCrossFadePreview() {
    HotPotatoPassCrossFade(previewPass())
}

@Preview(name = "HotPotatoPassCrossFade – Dark", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoPassCrossFadeDarkPreview() {
    HotPotatoPassCrossFade(previewPass())
}
