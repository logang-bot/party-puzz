package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.FuseCord
import com.restrusher.partypuzl.ui.theme.FuseCore
import com.restrusher.partypuzl.ui.theme.FuseFlame
import com.restrusher.partypuzl.ui.theme.FuseHalo
import com.restrusher.partypuzl.ui.theme.FuseStrand
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase

/** One spark thrown off the fuse: where it flies to, in potato units, and how long that takes. */
private data class FuseSpark(val reach: Offset, val seconds: Float)

private val fuseSparks = listOf(
    FuseSpark(Offset(-16f, -24f), 0.55f),
    FuseSpark(Offset(12f, -28f), 0.7f),
    FuseSpark(Offset(20f, -12f), 0.6f),
    FuseSpark(Offset(-7f, -32f), 0.8f),
    FuseSpark(Offset(2f, -20f), 0.5f),
)

private const val SPARK_STAGGER = 0.17f

/** The lit fuse. It never gets shorter, whatever the look, so it gives nothing away. */
internal fun DrawScope.drawPotatoFuse(condition: PotatoCondition, seconds: Float) {
    drawFuseCord()
    val tip = potatoPoint(92f, -9f)
    drawFuseFlame(condition, tip, seconds)
    fuseSparks.take(sparkCount(condition)).forEachIndexed { index, spark ->
        val period = if (condition.sizzling) spark.seconds * 0.4f else spark.seconds
        drawFuseSpark(spark, tip, loopPhase(seconds, period, offset = index * SPARK_STAGGER))
    }
}

private fun DrawScope.drawFuseCord() {
    val u = potatoUnit
    val cord = Path().apply {
        moveTo(78f * u, 18f * u)
        cubicTo(75f * u, 4f * u, 90f * u, 6f * u, 92f * u, -8f * u)
    }
    drawPath(cord, FuseCord, style = Stroke(5f * u, cap = StrokeCap.Round))
    val twist = PathEffect.dashPathEffect(floatArrayOf(3f * u, 4f * u))
    drawPath(cord, FuseStrand, style = Stroke(1.8f * u, cap = StrokeCap.Round, pathEffect = twist))
}

private fun DrawScope.drawFuseFlame(condition: PotatoCondition, tip: Offset, seconds: Float) {
    val halo = 13f + condition.heat * 5f + if (condition.sizzling) 9f else 0f
    val flame = if (condition.sizzling) 8.9f else 6.4f
    drawCircle(FuseHalo, halo * potatoUnit * flicker(seconds, 0.44f), tip)
    drawCircle(FuseFlame, flame * potatoUnit * flicker(seconds, 0.32f), tip)
    drawCircle(FuseCore, 3.4f * potatoUnit, tip)
}

private fun flicker(seconds: Float, period: Float): Float =
    keyframes(loopPhase(seconds, period), 0f to 0.78f, 0.5f to 1.3f, 1f to 0.78f)

private fun sparkCount(condition: PotatoCondition): Int = when {
    condition.sizzling -> 5
    condition.heat > 0.55f -> 4
    else -> 3
}

private fun DrawScope.drawFuseSpark(spark: FuseSpark, tip: Offset, phase: Float) {
    val alpha = keyframes(phase, 0f to 0f, 0.15f to 1f, 1f to 0f)
    val radius = 1.7f * potatoUnit * (1f - 0.75f * phase)
    drawCircle(AccentYellow.copy(alpha = alpha), radius, tip + spark.reach * (phase * potatoUnit))
}
