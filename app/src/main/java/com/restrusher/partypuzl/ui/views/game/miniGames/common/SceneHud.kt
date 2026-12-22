package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.MiniGameSceneLine
import com.restrusher.partypuzl.ui.theme.bodyFontFamily

/** The row of chips across the top of a game scene, for how the game is going. */
@Composable
internal fun SceneHud(
    modifier: Modifier = Modifier,
    arrangement: Arrangement.Horizontal = Arrangement.SpaceBetween,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        content = content,
        horizontalArrangement = arrangement,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, top = 14.dp, end = 16.dp)
    )
}

/** One HUD chip: [label] in small capitals, before [trailing]. */
@Composable
internal fun SceneChip(
    label: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(34.dp)
            .background(Color.White.copy(alpha = 0.07f), CircleShape)
            .border(1.dp, MiniGameSceneLine, CircleShape)
            .padding(horizontal = 14.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.18.em, color = MiniGameSceneInkSoft)
        )
        trailing()
    }
}

/** The number in a chip, brighter than its label. */
@Composable
internal fun SceneChipValue(value: String, modifier: Modifier = Modifier) {
    Text(text = value, style = TextStyle(fontFamily = bodyFontFamily, fontSize = 15.sp, color = Color.White), modifier = modifier)
}

@Preview(name = "SceneHud", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 400)
@Composable
private fun SceneHudPreview() {
    SceneHud {
        SceneChip("Hot Potato")
        SceneChip("Passes", trailing = { SceneChipValue("3") })
    }
}

@Preview(name = "SceneHud – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SceneHudDarkPreview() {
    SceneHud {
        SceneChip("Papa Caliente")
        SceneChip("Pases", trailing = { SceneChipValue("12") })
    }
}
