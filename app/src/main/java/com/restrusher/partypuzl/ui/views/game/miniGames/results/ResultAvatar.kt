package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.ResultLoserRing
import com.restrusher.partypuzl.ui.theme.ResultWinTone
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.LoserDimming
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dimmed
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds

/** How a hero's avatar is dressed: a spinning gold ring, the loser's cold blue halo, or a tie's plain colour ring. */
internal enum class AvatarLook { CHAMPION, LOSER, EVEN }

private val LoserHalo = Color(0xFF506EFF)

/** A hero's round photo with the dressing for [look]. Draws its glow outside its own bounds. */
@Composable
internal fun ResultAvatar(
    hero: ResultPlayer,
    look: AvatarLook,
    size: Dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val seconds by rememberAmbientSeconds(animate && look == AvatarLook.CHAMPION)
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        if (look == AvatarLook.CHAMPION) {
            Canvas(modifier = Modifier.requiredSize(size + 18.dp).spin { seconds }) { drawChampionRing(hero) }
        }
        Canvas(modifier = Modifier.requiredSize(size)) { drawHalo(look, hero) }
        val photo = if (look == AvatarLook.LOSER) Modifier.dimmed(LoserDimming) else Modifier
        CirclePlayerAvatar(player = hero.player, size = size - ringWidth(look) * 2, modifier = photo)
    }
}

private fun ringWidth(look: AvatarLook): Dp = when (look) {
    AvatarLook.CHAMPION -> 0.dp
    AvatarLook.LOSER -> 5.dp
    AvatarLook.EVEN -> 4.dp
}

private fun DrawScope.drawChampionRing(hero: ResultPlayer) {
    val (c, c2) = hero.tint
    val glowRadius = size.minDimension / 2f + 54.dp.toPx()
    drawCircle(Brush.radialGradient(0.55f to c.copy(alpha = 0.53f), 1f to Color.Transparent, radius = glowRadius), glowRadius)
    drawCircle(Brush.sweepGradient(listOf(c, AccentYellow, c2, c)))
}

private fun DrawScope.drawHalo(look: AvatarLook, hero: ResultPlayer) {
    when (look) {
        AvatarLook.CHAMPION -> drawCircle(ResultWinTone.background, size.minDimension / 2f + 4.dp.toPx())
        AvatarLook.LOSER -> {
            val glow = size.minDimension / 2f + 44.dp.toPx()
            drawCircle(Brush.radialGradient(0.6f to LoserHalo.copy(alpha = 0.45f), 1f to Color.Transparent, radius = glow), glow)
            drawCircle(ResultLoserRing.copy(alpha = 0.67f), style = Stroke(10.dp.toPx()))
        }
        AvatarLook.EVEN -> drawCircle(hero.tint.primary, style = Stroke(8.dp.toPx()))
    }
}

@Preview(name = "ResultAvatar", showBackground = true, backgroundColor = 0xFF0D1A2B, widthDp = 360, heightDp = 220)
@Composable
private fun ResultAvatarPreview() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ResultAvatar(previewWinSpec.heroes.first(), AvatarLook.CHAMPION, 120.dp, animate = false)
    }
}

@Preview(name = "ResultAvatar – Dark", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 360, heightDp = 220, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultAvatarDarkPreview() {
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        ResultAvatar(previewDuelLoseSpec.heroes.first(), AvatarLook.LOSER, 120.dp, animate = false)
        ResultAvatar(previewTieSpec.heroes.first(), AvatarLook.EVEN, 120.dp, animate = false)
    }
}
