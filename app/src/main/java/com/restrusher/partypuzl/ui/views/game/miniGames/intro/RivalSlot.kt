package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.TapWarAccent
import com.restrusher.partypuzl.ui.theme.Wash
import com.restrusher.partypuzl.ui.theme.wash
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion
import kotlinx.coroutines.delay

private const val SPIN_STEPS = 14

/**
 * The rival's place in a 1 vs 1 matchup. It flicks through the other players, slowing down,
 * and lands on [rival], the one the game already picked. With reduce motion on it shows [rival] at once.
 */
@Composable
internal fun RivalSlot(
    candidates: List<Player>,
    rival: Player,
    accent: Color,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 84.dp
) {
    val reduceMotion = rememberReduceMotion()
    var shown by remember { mutableStateOf(rival) }
    var landed by rememberSaveable { mutableStateOf(reduceMotion || candidates.size < 2) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(rival) {
        if (landed) return@LaunchedEffect
        repeat(SPIN_STEPS) { step ->
            shown = candidates[step % candidates.size]
            delay(spinStepMillis(step + 1))
        }
        shown = rival
        landed = true
        pop.animateTo(1f, keyframes { durationMillis = 420; 0.6f at 0; 1.12f at 250 })
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                .then(if (landed) Modifier.shadow(24.dp, CircleShape, ambientColor = accent, spotColor = accent) else Modifier)
                .background(ringBrush(landed, accent), CircleShape)
                .padding(3.dp)
        ) {
            CirclePlayerAvatar(
                player = if (landed) rival else shown,
                size = avatarSize,
                modifier = Modifier.alpha(if (landed) 1f else 0.7f)
            )
        }
        Text(
            text = (if (landed) rival else shown).nickName,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = if (landed) 1f else 0.55f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Each flick waits a little longer than the last (60 ms + 1.6·step² ms), so the reel slows to a stop. */
private fun spinStepMillis(step: Int): Long = (60 + step * step * 1.6).toLong()

@Composable
private fun ringBrush(landed: Boolean, accent: Color): Brush =
    if (landed) Brush.sweepGradient(listOf(accent, Color.White, accent))
    else Brush.linearGradient(List(2) { MaterialTheme.colorScheme.onBackground.wash(Wash.Hairline) })

@Preview(name = "RivalSlot – Light", showBackground = true)
@Composable
private fun RivalSlotPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        RivalSlot(introPreviewPlayers.drop(1), introPreviewPlayers[2], TapWarAccent.primary)
    }
}

@Preview(name = "RivalSlot – Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RivalSlotDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        RivalSlot(introPreviewPlayers.drop(1), introPreviewPlayers[2], TapWarAccent.primary)
    }
}
