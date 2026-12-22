package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import android.content.res.Configuration
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.MiniGameArtTile
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.ink
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion

private val heroTileShape = RoundedCornerShape(40.dp)

/** The game's picture on its own coloured tile, then its name and one-line pitch. */
@Composable
internal fun MiniGameIntroHero(miniGame: MiniGame, modifier: Modifier = Modifier) {
    val accent = miniGame.accent
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.padding(horizontal = 24.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(168.dp)
                .shadow(28.dp, heroTileShape, ambientColor = accent.primary, spotColor = accent.primary)
                .background(MiniGameArtTile, heroTileShape)
                .background(
                    Brush.linearGradient(listOf(accent.primary.copy(alpha = 0.25f), accent.secondary.copy(alpha = 0.08f))),
                    heroTileShape
                )
                .border(1.5.dp, accent.primary.copy(alpha = 0.4f), heroTileShape)
        ) {
            FloatingArt(miniGame)
        }
        Text(
            text = stringResource(miniGame.nameRes),
            style = MaterialTheme.typography.displaySmall,
            fontSize = 40.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 18.dp)
        )
        Text(
            text = stringResource(miniGame.taglineRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.ink(Ink.Prominent),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun FloatingArt(miniGame: MiniGame) {
    val reduceMotion = rememberReduceMotion()
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "floatY"
    )
    MiniGameArt(
        miniGame = miniGame,
        size = 140.dp,
        modifier = Modifier.graphicsLayer { translationY = if (reduceMotion) 0f else float * density }
    )
}

@Preview(name = "MiniGameIntroHero – Light", showBackground = true, widthDp = 360)
@Composable
private fun MiniGameIntroHeroPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) { MiniGameIntroHero(MiniGame.TAP_WAR) }
}

@Preview(name = "MiniGameIntroHero – Dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameIntroHeroDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) { MiniGameIntroHero(MiniGame.HOT_POTATO) }
}
