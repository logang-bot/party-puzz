package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase

private const val LOOP_SECONDS = 1.8f

/** "Double-tap to pass", under a dot that taps twice and sends out two ripples. */
@Composable
internal fun DoubleTapHint(seconds: () -> Float, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            drawTapRipple(loopPhase(seconds(), LOOP_SECONDS))
            drawTapRipple(loopPhase(seconds(), LOOP_SECONDS, offset = LOOP_SECONDS - 0.28f))
            drawTapDot(loopPhase(seconds(), LOOP_SECONDS))
        }
        Text(
            text = stringResource(R.string.hot_potato_double_tap).uppercase(),
            style = TextStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.22.em, color = MiniGameSceneInkSoft)
        )
    }
}

private fun DrawScope.drawTapRipple(phase: Float) {
    val alpha = keyframes(phase, 0f to 0f, 0.08f to 1f, 0.42f to 0f)
    val growth = keyframes(phase, 0f to 0.3f, 0.42f to 1.05f)
    drawCircle(Color.White.copy(alpha = 0.75f * alpha), size.minDimension / 2f * growth, style = Stroke(2.dp.toPx()))
}

private fun DrawScope.drawTapDot(phase: Float) {
    val press = keyframes(phase, 0f to 1f, 0.1f to 0.7f, 0.2f to 1f, 0.3f to 0.7f, 0.4f to 1f)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.5f), Color.Transparent), radius = 17.dp.toPx()), 17.dp.toPx())
    drawCircle(Color.White, 7.dp.toPx() * press)
}

@Preview(name = "DoubleTapHint", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun DoubleTapHintPreview() {
    DoubleTapHint({ 0.3f })
}

@Preview(name = "DoubleTapHint – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DoubleTapHintDarkPreview() {
    DoubleTapHint({ 0.3f })
}
