package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily

private const val LAST_SECONDS = 3

/** Along the band: the seconds left, yellow for the last three, and whose half this is unless [name] is null. */
@Composable
internal fun DuelHalfHeader(name: String?, seconds: Int?, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, end = 16.dp).height(40.dp)
    ) {
        SecondsLeft(seconds)
        if (name != null) Text(
            text = name.substringBefore(' '),
            style = TextStyle(fontFamily = displayFontFamily, fontSize = 20.sp, color = Color.White),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 116.dp)
        )
    }
}

@Composable
private fun SecondsLeft(seconds: Int?) {
    val text = buildAnnotatedString {
        if (seconds == null) return@buildAnnotatedString
        append(seconds.toString())
        withStyle(SpanStyle(fontSize = 16.sp, color = MiniGameSceneInkSoft)) { append(" s") }
    }
    val color = if (seconds != null && seconds in 1..LAST_SECONDS) AccentYellow else Color.White
    Text(text = text, style = TextStyle(fontFamily = bodyFontFamily, fontSize = 30.sp, color = color))
}

@Preview(name = "DuelHalfHeader", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun DuelHalfHeaderPreview() {
    DuelHalfHeader("Alex", 8)
}

@Preview(name = "DuelHalfHeader – Dark, last seconds", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DuelHalfHeaderDarkPreview() {
    DuelHalfHeader("Maximiliano-Alejandro Fernández", 3)
}
