package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.data.local.appData.appDataSource.QuestionPackCatalog
import com.restrusher.partypuzl.data.models.SpiceLevel
import com.restrusher.partypuzl.data.models.packAccent
import com.restrusher.partypuzl.data.repositories.interfaces.CustomPackRepository
import com.restrusher.partypuzl.ui.common.iconRes
import com.restrusher.partypuzl.ui.views.gameConfig.PackLabel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Every pack a prompt can come from, by id. */
class DealPackSource @Inject constructor(
    private val customPackRepository: CustomPackRepository
) {

    suspend fun load(): Map<String, DealPack> = builtInPacks() + customPacks()

    private fun builtInPacks(): Map<String, DealPack> =
        QuestionPackCatalog.all.associate { it.id to it.spice.dealPack(PackLabel.Resource(it.nameRes)) }

    private suspend fun customPacks(): Map<String, DealPack> =
        customPackRepository.getSummaries().first()
            .associate { it.packId to it.spice.dealPack(PackLabel.Literal(it.name)) }

    private fun SpiceLevel.dealPack(name: PackLabel) = DealPack(name, iconRes, packAccent)
}
