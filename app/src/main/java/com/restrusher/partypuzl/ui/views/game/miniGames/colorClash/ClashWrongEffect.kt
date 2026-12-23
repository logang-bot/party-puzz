package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.ClashWrong
import com.restrusher.partypuzl.ui.theme.ClashWrongBase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val SIT_OUT_SECONDS = ColorClashViewModel.SIT_OUT_MS / 1000f
private const val OLD_DOTS_FADE = 0.25f

private data class CrossStroke(val width: Float, val alpha: Float)

/** Widest and faintest first. Stacked, they look like a blurred stroke on phones that can't blur. */
private val softStrokes = List(8) { CrossStroke(width = 72f - it * 8f, alpha = 0.06f + it * 0.03f) }

/** The whole half turning red, with a big soft cross on it. */
@Composable
internal fun ClashWrongBackdrop(clock: SceneClock, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.color_clash_wrong)
    Canvas(
        modifier
            .fillMaxSize()
            .semantics { contentDescription = label }
            .graphicsLayer { alpha = blink(clock.progress(0f, SIT_OUT_SECONDS + 0.15f)) }
    ) {
        drawRect(ClashWrongBase)
        drawRect(ClashWrong.copy(alpha = 0.34f))
        softStrokes.forEach { drawCross(ClashWrong.copy(alpha = it.alpha), 90f, it.width) }
    }
}

/** The dots that were there, the one tapped by mistake crossed out, fading as the new ones come. */
@Composable
internal fun ClashWrongDots(effect: ClashEffect, clock: SceneClock, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().graphicsLayer {
            alpha = 1f - clock.progress(SIT_OUT_SECONDS - OLD_DOTS_FADE, OLD_DOTS_FADE)
        }
    ) {
        effect.dots.forEachIndexed { index, dot ->
            val isTapped = index == effect.tapped
            ClashDotView(dot, Modifier.centredAt(dot.centre).graphicsLayer { alpha = if (isTapped) 1f else 0.45f }, glowing = isTapped)
            if (isTapped) Canvas(Modifier.centredAt(dot.centre).size((CLASH_DOT_RADIUS * 2f).dp)) { drawCross(dot.color.ink, 15f, 8f) }
        }
    }
}

/** A cross in the middle of the draw area, reaching [reach] dp each way. */
private fun DrawScope.drawCross(color: Color, reach: Float, width: Float) {
    val arm = reach * density
    drawLine(color, center + Offset(-arm, -arm), center + Offset(arm, arm), width * density, StrokeCap.Round)
    drawLine(color, center + Offset(arm, -arm), center + Offset(-arm, arm), width * density, StrokeCap.Round)
}

/** A quick shake that dies down (`cc-shake`). */
internal fun Modifier.wrongShake(clock: SceneClock): Modifier = graphicsLayer {
    val p = clock.progress(0f, 0.5f)
    translationX = density * keyframes(p, 0f to 0f, 0.12f to -13f, 0.28f to 12f, 0.44f to -9f, 0.6f to 7f, 0.78f to -4f, 1f to 0f)
    rotationZ = keyframes(p, 0f to 0f, 0.12f to -1f, 0.28f to 0.9f, 0.44f to -0.6f, 0.6f to 0f)
}

@Preview(name = "ClashWrongEffect", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun ClashWrongEffectPreview() {
    val clock = rememberSceneClock(0.2f, frozen = true)
    ClashWrongBackdrop(clock)
    ClashWrongDots(previewWrong, clock)
}

@Preview(name = "ClashWrongEffect – Dark, fading", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClashWrongEffectDarkPreview() {
    val clock = rememberSceneClock(0.5f, frozen = true)
    ClashWrongBackdrop(clock)
    ClashWrongDots(previewWrong, clock)
}
