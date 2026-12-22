package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.data.models.Gender
import com.restrusher.partypuzl.data.models.InterestedIn
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.common.PlayerPhoto

private val previewAvatarPlayer = Player(1, "Alex", Gender.Female, InterestedIn.Man)

/** A player's photo or avatar, cropped to a circle. */
@Composable
internal fun CirclePlayerAvatar(player: Player, size: Dp, modifier: Modifier = Modifier) {
    PlayerPhoto(player = player, modifier = modifier.size(size).clip(CircleShape))
}

@Preview(name = "CirclePlayerAvatar – Light", showBackground = true)
@Composable
private fun CirclePlayerAvatarPreview() {
    CirclePlayerAvatar(player = previewAvatarPlayer, size = 56.dp)
}

@Preview(name = "CirclePlayerAvatar – Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CirclePlayerAvatarDarkPreview() {
    CirclePlayerAvatar(player = previewAvatarPlayer, size = 56.dp)
}
