package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.MiniGameSceneLine
import com.restrusher.partypuzl.ui.theme.SuccessGreen
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn

private const val MAX_SAFE_SHOWN = 6

/** A game everyone plays: the stat about the loss, then everyone who got away with a green check. */
@Composable
internal fun ResultSafeRow(safe: ResultDetails.Safe, cutout: Color, clock: SceneClock, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        StatPill(stringResource(safe.statRes), safe.statValue, Modifier.riseIn(clock, 1.1f))
        if (safe.safe.isNotEmpty()) {
            SafePlayers(safe.safe, cutout, Modifier.riseIn(clock, 1.25f))
        }
    }
}

/** One number about the game: "LOST IN ROUND 6", or "9 PASSES" with [valueFirst]. */
@Composable
internal fun StatPill(label: String, value: String, modifier: Modifier = Modifier, valueFirst: Boolean = false) {
    Text(
        text = buildAnnotatedString {
            if (!valueFirst) append("$label ")
            withStyle(SpanStyle(color = Color.White, fontSize = 15.sp, letterSpacing = 0.em)) { append(value) }
            if (valueFirst) append(" $label")
        },
        style = TextStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.14.em, color = MiniGameSceneInkSoft),
        modifier = modifier
            .background(Color.White.copy(alpha = 0.07f), CircleShape)
            .border(1.dp, MiniGameSceneLine, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

/** Everyone who got away, each with a green check. [cutout] is the scene colour behind them. */
@Composable
internal fun SafePlayers(players: List<ResultPlayer>, cutout: Color, modifier: Modifier = Modifier) {
    val muted = TextStyle(fontFamily = bodyFontFamily, color = MiniGameSceneInkSoft)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = modifier) {
        Text(
            text = stringResource(R.string.mini_game_result_safe),
            style = muted.copy(fontSize = 10.5.sp, letterSpacing = 0.2.em),
            modifier = Modifier.height(36.dp).padding(top = 12.dp)
        )
        players.take(MAX_SAFE_SHOWN).forEach { SafePlayer(it, cutout) }
        if (players.size > MAX_SAFE_SHOWN) {
            Text(
                text = stringResource(R.string.mini_game_result_more, players.size - MAX_SAFE_SHOWN),
                style = muted.copy(fontSize = 15.sp),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun SafePlayer(player: ResultPlayer, cutout: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
        Box {
            CirclePlayerAvatar(player = player.player, size = 36.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = 23.dp, y = 23.dp)
                    .size(17.dp)
                    .border(2.dp, cutout, CircleShape)
                    .background(SuccessGreen, CircleShape)
            ) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = BrandInk, modifier = Modifier.size(10.dp))
            }
        }
        player.note?.let {
            Text(text = it, style = TextStyle(fontFamily = bodyFontFamily, fontSize = 14.sp, color = MiniGameSceneInkSoft), modifier = Modifier.padding(top = 7.dp))
        }
    }
}

@Preview(name = "ResultSafeRow", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 400)
@Composable
private fun ResultSafeRowPreview() {
    ResultSafeRow(previewGroupLoseSpec.details as ResultDetails.Safe, Color(0xFF0B1020), rememberSceneClock(2.2f, frozen = true))
}

@Preview(name = "ResultSafeRow – Dark", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultSafeRowDarkPreview() {
    ResultSafeRow(previewSharedLoseSpec.details as ResultDetails.Safe, Color(0xFF0B1020), rememberSceneClock(2.2f, frozen = true))
}
