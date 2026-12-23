package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.DuelBandBase
import com.restrusher.partypuzl.ui.theme.DuelBandFill
import com.restrusher.partypuzl.ui.theme.MiniGameSceneLine
import com.restrusher.partypuzl.ui.views.game.miniGames.common.FullSpeedMotion
import kotlinx.coroutines.withContext

/**
 * The band between two players, which empties over [seconds] once [running]. It is the clock, so
 * it keeps moving with reduce motion on.
 */
@Composable
internal fun DrainingBand(running: Boolean, seconds: Int, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val left = remember { Animatable(1f) }
    LaunchedEffect(running) {
        if (running) withContext(FullSpeedMotion) { left.animateTo(0f, tween(seconds * 1000, easing = LinearEasing)) }
    }
    Box(modifier.fillMaxSize().drawBehind { drawBand(left.value) }, content = content)
}

private fun DrawScope.drawBand(left: Float) {
    drawRect(DuelBandBase)
    drawRect(DuelBandFill, size = size.copy(width = size.width * left))
    val line = 1.dp.toPx()
    drawLine(MiniGameSceneLine, Offset(0f, line / 2f), Offset(size.width, line / 2f), line)
    drawLine(MiniGameSceneLine, Offset(0f, size.height - line / 2f), Offset(size.width, size.height - line / 2f), line)
}

@Preview(name = "DrainingBand", showBackground = true, widthDp = 396)
@Composable
private fun DrainingBandPreview() {
    DrainingBand(running = false, seconds = 10, Modifier.height(80.dp)) {}
}

@Preview(name = "DrainingBand – Dark", showBackground = true, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DrainingBandDarkPreview() {
    DrainingBand(running = true, seconds = 10, Modifier.height(80.dp)) {}
}
