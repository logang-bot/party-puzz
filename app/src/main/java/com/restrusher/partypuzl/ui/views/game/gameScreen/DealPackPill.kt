package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.PackAccent
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.Wash
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.theme.color
import com.restrusher.partypuzl.ui.theme.ink
import com.restrusher.partypuzl.ui.theme.wash
import com.restrusher.partypuzl.ui.views.gameConfig.PackLabel
import com.restrusher.partypuzl.ui.views.gameConfig.text

/** Says which pack the prompt below it came from. A long name is cut short, never wrapped. */
@Composable
internal fun DealPackPill(pack: DealPack, modifier: Modifier = Modifier) {
    val accent = pack.accent.color
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .widthIn(max = 300.dp)
            .heightIn(min = 30.dp)
            .background(accent.wash(Wash.Fill), CircleShape)
            .border(1.dp, accent.ink(Ink.Faint), CircleShape)
            .padding(start = 5.dp, end = 13.dp)
    ) {
        DealPackIcon(iconRes = pack.iconRes, accent = accent)
        Text(
            text = pack.name.text(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DealPackIcon(iconRes: Int, accent: Color, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(20.dp)
            .background(accent, RoundedCornerShape(7.dp))
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = BrandInk,
            modifier = Modifier.size(13.dp)
        )
    }
}

internal val previewDealPack = DealPack(
    name = PackLabel.Resource(R.string.pack_icebreakers),
    iconRes = R.drawable.ic_spice_mild_brain,
    accent = PackAccent.TEAL
)

@Composable
private fun DealPackPillSamples() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.appBackground().padding(16.dp)
    ) {
        DealPackPill(pack = previewDealPack)
        DealPackPill(
            pack = DealPack(PackLabel.Literal("Marta's truths"), R.drawable.ic_spice_medium_sparkle, PackAccent.VIOLET)
        )
        DealPackPill(
            pack = DealPack(
                name = PackLabel.Literal("Questions only my cousins would understand"),
                iconRes = R.drawable.ic_spice_spicy_flame,
                accent = PackAccent.PINK
            )
        )
    }
}

@Preview(name = "DealPackPill – Light", showBackground = true, widthDp = 360)
@Composable
private fun DealPackPillPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) { DealPackPillSamples() }
}

@Preview(name = "DealPackPill – Dark", showBackground = true, widthDp = 360)
@Composable
private fun DealPackPillDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) { DealPackPillSamples() }
}
