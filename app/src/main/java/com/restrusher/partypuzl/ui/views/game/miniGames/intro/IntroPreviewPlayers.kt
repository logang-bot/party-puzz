package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import com.restrusher.partypuzl.data.models.Gender
import com.restrusher.partypuzl.data.models.InterestedIn
import com.restrusher.partypuzl.data.models.Player

internal val introPreviewPlayers = listOf(
    Player(1, "Alex", Gender.Male, InterestedIn.Woman),
    Player(2, "Maya", Gender.Female, InterestedIn.Man),
    Player(3, "Sam", Gender.Unknown, InterestedIn.Both),
    Player(4, "Jordan", Gender.Male, InterestedIn.Both),
    Player(5, "Riley", Gender.Female, InterestedIn.Woman),
)
