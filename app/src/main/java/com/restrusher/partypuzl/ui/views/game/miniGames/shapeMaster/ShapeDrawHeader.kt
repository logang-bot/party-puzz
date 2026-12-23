package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.common.RingedPhoto
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShapeMascot
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

private const val LONG_NAME = 13

private val TileShape = RoundedCornerShape(22.dp)

/** Whose turn it is, and the shape to draw. */
@Composable
internal fun ShapeDrawHeader(player: Player, shape: MiniGameShape, tint: PlayerTint, seconds: () -> Float, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth().height(92.dp).padding(horizontal = 16.dp)
    ) {
        RingedPhoto(player, tint, seconds)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = player.nickName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = displayFontFamily,
                    fontSize = if (player.nickName.length > LONG_NAME) 24.sp else 28.sp,
                    lineHeight = 1.1.em,
                    color = Color.White
                )
            )
            Text(
                text = stringResource(shape.drawRes()).uppercase(),
                style = TextStyle(fontFamily = bodyFontFamily, fontSize = 13.sp, letterSpacing = 0.18.em, color = tint.primary)
            )
        }
        ShapeTile(shape)
    }
}

@Composable
private fun ShapeTile(shape: MiniGameShape, modifier: Modifier = Modifier) {
    val color = shape.tint.secondary
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(88.dp)
            .background(color.copy(alpha = 0.12f), TileShape)
            .border(1.5.dp, color.copy(alpha = 0.53f), TileShape)
    ) {
        ShapeMascot(shape = shape, size = 74.dp)
    }
}

@Preview(name = "ShapeDrawHeader", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun ShapeDrawHeaderPreview() {
    ShapeDrawHeader(introPreviewPlayers[0], MiniGameShape.STAR, playerTint(0), { 0f })
}

@Preview(name = "ShapeDrawHeader – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeDrawHeaderDarkPreview() {
    ShapeDrawHeader(introPreviewPlayers[1].copy(nickName = "Maximiliano Fernández"), MiniGameShape.BOLT, playerTint(1), { 0f })
}
