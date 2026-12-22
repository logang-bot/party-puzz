package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.BurnHalo
import com.restrusher.partypuzl.ui.theme.FlameEdge
import com.restrusher.partypuzl.ui.theme.Soot
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dropIn
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.popIn
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DIZZY_STARS = 3
private val AvatarSize = 156.dp
private val BurntOrigin = TransformOrigin(0.5f, 0.9f)

/** Height of the band the burnt holder, their dizzy stars and the burnt potato take up. */
private val SootyHolderHeight = 240.dp

/** Whoever was holding it: dropped in covered in soot, seeing stars, with what is left of the potato. */
@Composable
internal fun SootyHolder(player: Player, clock: SceneClock, seconds: () -> Float, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxWidth().height(SootyHolderHeight)) {
        SootyAvatar(player, Modifier.offset(y = 54.dp).dropIn(clock, SceneBeat(0.53f, 0.7f)))
        DizzyStars(clock, seconds, Modifier.offset(y = 32.dp))
        HotPotatoArt(
            condition = PotatoCondition(heat = 1f, burnt = true),
            seconds = { 0f },
            width = 92.dp,
            modifier = Modifier.offset(x = 74.dp, y = 147.dp).popIn(clock, SceneBeat(0.78f, 0.4f), BurntOrigin)
        )
    }
}

@Composable
private fun SootyAvatar(player: Player, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(AvatarSize)) {
        Canvas(modifier = Modifier.requiredSize(AvatarSize)) { drawBurnHalo() }
        CirclePlayerAvatar(player = player, size = AvatarSize)
        Canvas(modifier = Modifier.size(AvatarSize).clip(CircleShape)) { drawSoot() }
    }
}

private fun DrawScope.drawBurnHalo() {
    val glow = size.minDimension / 2f + 44.dp.toPx()
    drawCircle(Brush.radialGradient(0.6f to BurnHalo.copy(alpha = 0.5f), 1f to Color.Transparent, radius = glow), glow)
    drawCircle(FlameEdge.copy(alpha = 0.67f), style = Stroke(10.dp.toPx()))
}

private fun DrawScope.drawSoot() {
    val rim = Brush.radialGradient(0.3f to Color.Transparent, 1f to Soot.copy(alpha = 0.82f), center = Offset(size.width / 2f, size.height * 0.4f), radius = size.width * 0.75f)
    drawCircle(rim)
    drawSmudge(Offset(45.dp.toPx(), 33.dp.toPx()), 32.dp.toPx())
    drawSmudge(Offset(113.dp.toPx(), 83.dp.toPx()), 27.dp.toPx())
}

private fun DrawScope.drawSmudge(center: Offset, radius: Float) {
    val soot = Brush.radialGradient(0.3f to Soot.copy(alpha = 0.6f), 1f to Color.Transparent, center = center, radius = radius)
    scale(scaleX = 1f, scaleY = 0.68f, pivot = center) { drawCircle(soot, radius, center) }
}

@Composable
private fun DizzyStars(clock: SceneClock, seconds: () -> Float, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.graphicsLayer { alpha = clock.progress(0.98f, 0.3f) }) {
        repeat(DIZZY_STARS) { index ->
            Icon(
                painter = painterResource(R.drawable.ic_deal_sticky_sparkle),
                contentDescription = null,
                tint = AccentYellow,
                modifier = Modifier.size(22.dp).orbiting(index, seconds)
            )
        }
    }
}

/** One star's place on a flat 2.2 s orbit round the head, 72 dp wide each way, bigger at the front. */
private fun Modifier.orbiting(index: Int, seconds: () -> Float): Modifier = graphicsLayer {
    val angle = (loopPhase(seconds(), 2.2f) + index.toFloat() / DIZZY_STARS) * 2f * PI.toFloat()
    val depth = sin(angle)
    translationX = cos(angle) * 72f * density
    translationY = depth * 13f * density
    scaleX = 0.975f + 0.175f * depth
    scaleY = 0.975f + 0.175f * depth
}

@Preview(name = "SootyHolder", showBackground = true, backgroundColor = 0xFF120C0B, widthDp = 396)
@Composable
private fun SootyHolderPreview() {
    SootyHolder(introPreviewPlayers[0], rememberSceneClock(3f, frozen = true), { 0.3f })
}

@Preview(name = "SootyHolder – Dark", showBackground = true, backgroundColor = 0xFF120C0B, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SootyHolderDarkPreview() {
    SootyHolder(introPreviewPlayers[1], rememberSceneClock(3f, frozen = true), { 1f })
}
