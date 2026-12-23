package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SPLASH_SECONDS = 0.5f
private const val CORE_SECONDS = 0.3f
private const val SPARK_SECONDS = 0.45f
private const val MOST_SPLASHES = 8
private const val SPARK_COUNT = 7

/** Where a finger landed, in dp. */
@Immutable
internal data class TapSplash(val id: Int, val at: Offset)

/** The latest splashes on one half. */
@Stable
internal class TapSplashes {
    var latest by mutableStateOf(emptyList<TapSplash>())
        private set

    private var landed = 0

    fun land(at: Offset) {
        latest = (latest + TapSplash(landed++, at)).takeLast(MOST_SPLASHES)
    }
}

/** How a splash looks: its player's [color], and whether it bursts or only fades. */
@Immutable
internal data class SplashLook(val color: Color, val animate: Boolean)

@Composable
internal fun TapSplashLayer(splashes: List<TapSplash>, look: SplashLook, modifier: Modifier = Modifier) {
    splashes.forEach { splash ->
        key(splash.id) { TapSplashView(splash, look, rememberSceneClock(SPLASH_SECONDS, fullSpeed = true), modifier) }
    }
}

@Composable
private fun TapSplashView(splash: TapSplash, look: SplashLook, clock: SceneClock, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        if (clock.seconds >= SPLASH_SECONDS) return@Canvas
        val at = splash.at * density
        drawCore(at, look, easeOut(clock.progress(0f, CORE_SECONDS)))
        if (!look.animate) return@Canvas
        drawSplashRing(at, easeOut(clock.progress(0f, SPLASH_SECONDS)))
        drawSparks(at, look.color, easeOut(clock.progress(0f, SPARK_SECONDS)))
    }
}

private fun DrawScope.drawCore(at: Offset, look: SplashLook, progress: Float) {
    val shrink = if (look.animate) 1f - 0.5f * progress else 1f
    drawCircle(look.color.copy(alpha = 0.95f * (1f - progress)), 24f * shrink * density, at)
}

private fun DrawScope.drawSplashRing(at: Offset, progress: Float) {
    val growth = (0.35f + 1.55f * progress) * density
    drawCircle(Color.White.copy(alpha = 1f - progress), 36f * growth, at, style = Stroke(3f * growth))
}

private fun DrawScope.drawSparks(at: Offset, color: Color, progress: Float) = sparkThrows.forEachIndexed { index, throwBy ->
    val radius = (if (index % 2 == 0) 5.5f else 4f) * (1f - 0.7f * progress)
    val tone = if (index % 3 == 0) Color.White else color
    drawCircle(tone.copy(alpha = 1f - progress), radius * density, at + throwBy * (progress * density))
}

/** How far each spark flies, in dp: evenly spread directions, uneven distances. */
private val sparkThrows = List(SPARK_COUNT) { index ->
    val angle = index * 2f * PI.toFloat() / SPARK_COUNT + 0.3f
    val distance = 44f + (index * 37 % 5) * 7f
    Offset(cos(angle) * distance, sin(angle) * distance)
}

@Preview(name = "TapSplash", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 200, heightDp = 200)
@Composable
private fun TapSplashPreview() {
    TapSplashView(TapSplash(0, Offset(100f, 100f)), SplashLook(playerTint(0).primary, animate = true), rememberSceneClock(0.08f, frozen = true))
}

@Preview(name = "TapSplash – Dark, reduce motion", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 200, heightDp = 200, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapSplashDarkPreview() {
    TapSplashView(TapSplash(0, Offset(100f, 100f)), SplashLook(playerTint(1).primary, animate = false), rememberSceneClock(0.05f, frozen = true))
}
