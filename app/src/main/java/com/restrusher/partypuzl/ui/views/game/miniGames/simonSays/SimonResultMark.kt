package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.SimonCorrectTone
import com.restrusher.partypuzl.ui.theme.SimonMarkTone
import com.restrusher.partypuzl.ui.theme.SimonWrongTone
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val MARK_BOX = 320f

/** Stroke widths from the faint outer edge to the solid core. Blur would do this, but only from Android 12. */
private val SoftStrokes = listOf(86f, 76f, 66f, 56f, 46f, 36f)
private const val SOFT_STROKE_ALPHA = 0.32f

/** How the turn ended. It comes in [at] seconds into [clock]. */
@Immutable
internal data class SimonVerdict(val correct: Boolean, val clock: SceneClock, val at: Float) {
    val tone: SimonMarkTone get() = if (correct) SimonCorrectTone else SimonWrongTone
}

/** Tints the whole scene green or red. */
@Composable
internal fun SimonResultTint(verdict: SimonVerdict, modifier: Modifier = Modifier) {
    val tone = verdict.tone
    Canvas(modifier.fillMaxSize().graphicsLayer { alpha = easeOut(verdict.clock.progress(verdict.at, 0.3f)) }) {
        drawRect(tone.backdrop)
        drawRect(tone.mark.copy(alpha = 0.12f))
        val ellipse = GlowEllipse(Offset(size.width / 2f, size.height * 0.53f), Size(size.width * 0.9f, size.height * 0.6f))
        drawEllipseGlow(tone.mark.copy(alpha = tone.glow), ellipse)
    }
}

/** The big out-of-focus check or cross behind the tiles. */
@Composable
internal fun SimonResultMark(verdict: SimonVerdict, modifier: Modifier = Modifier) {
    val label = stringResource(if (verdict.correct) R.string.simon_says_correct else R.string.simon_says_wrong)
    val outline = remember(verdict.correct) { if (verdict.correct) checkPath() else crossPath() }
    Canvas(
        modifier = modifier
            .requiredSize(600.dp)
            .semantics { contentDescription = label }
            .graphicsLayer {
                val p = easeOut(verdict.clock.progress(verdict.at, 0.5f))
                alpha = p
                scaleX = 0.7f + 0.3f * p
                scaleY = 0.7f + 0.3f * p
            }
    ) {
        scale(size.width / MARK_BOX, Offset.Zero) { drawSoftMark(outline, verdict.tone) }
    }
}

private fun checkPath(): Path = Path().apply {
    moveTo(62f, 176f)
    lineTo(132f, 246f)
    lineTo(262f, 72f)
}

private fun crossPath(): Path = Path().apply {
    moveTo(80f, 64f)
    lineTo(240f, 256f)
    moveTo(240f, 64f)
    lineTo(80f, 256f)
}

private fun DrawScope.drawSoftMark(outline: Path, tone: SimonMarkTone) = SoftStrokes.forEach { width ->
    val stroke = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(outline, tone.mark.copy(alpha = SOFT_STROKE_ALPHA), style = stroke)
}

@Composable
private fun SimonResultMarkPreviewBox(correct: Boolean) {
    val verdict = SimonVerdict(correct, rememberSceneClock(1f, frozen = true), at = 0f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        SimonResultTint(verdict)
        SimonResultMark(verdict)
    }
}

@Preview(name = "SimonResultMark – Correct", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun SimonResultMarkPreview() {
    SimonResultMarkPreviewBox(correct = true)
}

@Preview(name = "SimonResultMark – Dark, wrong", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonResultMarkDarkPreview() {
    SimonResultMarkPreviewBox(correct = false)
}
