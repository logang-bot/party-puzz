package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import kotlinx.coroutines.delay

private const val START_HINT_MS = 1_200L

/** One line of help along a player's own edge. */
@Composable
internal fun DuelHint(text: String, modifier: Modifier = Modifier, color: Color = MiniGameSceneInkSoft) {
    Text(
        text = text,
        style = TextStyle(fontFamily = bodyFontFamily, fontSize = 13.sp, letterSpacing = 0.2.em, color = color),
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 22.dp)
    )
}

/** True for the first moments after [started], while the players still need telling what to do. */
@Composable
internal fun rememberStartHint(started: Boolean): Boolean {
    var isOver by remember { mutableStateOf(false) }
    LaunchedEffect(started) {
        if (!started) return@LaunchedEffect
        delay(START_HINT_MS)
        isOver = true
    }
    return started && !isOver
}

@Preview(name = "DuelHint", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun DuelHintPreview() {
    DuelHint("TAP THE COLOR IN THE MIDDLE")
}

@Preview(name = "DuelHint – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DuelHintDarkPreview() {
    DuelHint("TOCA EL COLOR DEL CENTRO")
}
