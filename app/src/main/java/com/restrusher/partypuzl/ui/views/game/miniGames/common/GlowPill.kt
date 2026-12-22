package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.AccentCoral
import com.restrusher.partypuzl.ui.theme.AccentYellow
import com.restrusher.partypuzl.ui.theme.bodyFontFamily

/** A tinted, outlined pill with an icon, for a status or an award. */
@Composable
internal fun GlowPill(text: String, @DrawableRes iconRes: Int, color: Color, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .background(color.copy(alpha = 0.12f), CircleShape)
            .border(1.5.dp, color.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Text(text = text.uppercase(), style = TextStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.2.em, color = color))
    }
}

@Preview(name = "GlowPill", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun GlowPillPreview() {
    GlowPill("Has the potato", R.drawable.ic_deal_dare_flame, AccentCoral, Modifier.padding(12.dp))
}

@Preview(name = "GlowPill – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GlowPillDarkPreview() {
    GlowPill("Got burned!", R.drawable.ic_deal_dare_flame, AccentYellow, Modifier.padding(12.dp))
}
