package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.ResultLoseTone
import com.restrusher.partypuzl.ui.theme.ResultWinTone
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn

/** The heroes' names in big glowing type, and the game's badge under them. */
@Composable
internal fun ResultNameBadge(
    spec: MiniGameResultSpec,
    colors: NameBadgeColors,
    clock: SceneClock,
    modifier: Modifier = Modifier
) {
    val title = spec.heroes.joinToString(" & ") { it.player.nickName }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = displayFontFamily,
                fontSize = titleSize(title),
                lineHeight = 1.em,
                color = Color.White,
                textAlign = TextAlign.Center,
                shadow = Shadow(colors.glow, blurRadius = 48f),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp).riseIn(clock, 0.8f)
        )
        spec.badge?.let { ResultBadgePill(it, colors.badge, Modifier.riseIn(clock, 0.95f)) }
    }
}

/** The glow behind the name and the badge's colour. */
internal data class NameBadgeColors(val glow: Color, val badge: Color)

/** Short names get the full 48 sp; longer ones step down so they stay on one line. */
private fun titleSize(title: String): TextUnit = when {
    title.length <= 13 -> 48.sp
    title.length <= 18 -> 40.sp
    else -> 30.sp
}

@Composable
private fun ResultBadgePill(badge: ResultBadge, color: Color, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .background(color.copy(alpha = 0.12f), CircleShape)
            .border(BorderStroke(1.5.dp, color.copy(alpha = 0.6f)), CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(painterResource(badge.iconRes), contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Text(
            text = stringResource(badge.textRes),
            style = TextStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.2.em, color = color),
        )
    }
}

@Preview(name = "ResultNameBadge", showBackground = true, backgroundColor = 0xFF0D1A2B, widthDp = 400)
@Composable
private fun ResultNameBadgePreview() {
    ResultNameBadge(previewWinSpec, NameBadgeColors(Color(0xFFA58BFF), ResultWinTone.badge), rememberSceneClock(2.2f, frozen = true))
}

@Preview(name = "ResultNameBadge – Dark", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultNameBadgeDarkPreview() {
    ResultNameBadge(previewSharedLoseSpec, NameBadgeColors(Color(0xFF4C5FE0), ResultLoseTone.badge), rememberSceneClock(2.2f, frozen = true))
}
