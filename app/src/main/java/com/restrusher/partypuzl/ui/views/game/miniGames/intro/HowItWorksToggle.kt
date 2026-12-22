package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.Wash
import com.restrusher.partypuzl.ui.theme.ink
import com.restrusher.partypuzl.ui.theme.wash
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion

private const val REVEAL_MS = 380

/** "How it works": a pill that opens the game's plain-text summary. Closed until someone asks. */
@Composable
internal fun HowItWorksToggle(
    summary: String,
    modifier: Modifier = Modifier,
    initiallyOpen: Boolean = false
) {
    var open by rememberSaveable { mutableStateOf(initiallyOpen) }
    val reduceMotion = rememberReduceMotion()
    val ink = MaterialTheme.colorScheme.onBackground
    val chevron by animateFloatAsState(if (open) -90f else 90f, tween(300), label = "chevron")
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        OutlinedButton(
            onClick = { open = !open },
            shape = CircleShape,
            border = BorderStroke(1.dp, ink.wash(Wash.Hairline)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (open) ink.wash(Wash.Soft) else Color.Transparent,
                contentColor = ink
            )
        ) {
            Text(
                text = stringResource(if (open) R.string.mini_game_hide_details else R.string.mini_game_how_it_works),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                contentDescription = null,
                modifier = Modifier.padding(start = 6.dp).size(16.dp).rotate(chevron)
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = if (reduceMotion) EnterTransition.None else revealEnter(),
            exit = if (reduceMotion) ExitTransition.None else revealExit()
        ) {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                color = ink.ink(Ink.Strong),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

private fun revealEnter() = expandVertically(tween(REVEAL_MS)) +
        fadeIn(tween(280, delayMillis = 80)) +
        slideInVertically(tween(REVEAL_MS)) { -it / 12 }

private fun revealExit() = shrinkVertically(tween(REVEAL_MS)) + fadeOut(tween(200))

@Preview(name = "HowItWorksToggle – Light", showBackground = true, widthDp = 360)
@Composable
private fun HowItWorksTogglePreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        Box(Modifier.padding(24.dp)) {
            HowItWorksToggle(summary = "Watch the tiles light up, then tap them back.", initiallyOpen = true)
        }
    }
}

@Preview(name = "HowItWorksToggle – Dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HowItWorksToggleDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        Box(Modifier.padding(24.dp)) {
            HowItWorksToggle(summary = "Watch the tiles light up, then tap them back.")
        }
    }
}
