package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.local.appData.appDataSource.QuestionPackCatalog
import com.restrusher.partypuzl.data.local.dao.CustomPackSummary
import com.restrusher.partypuzl.data.models.PackAccent
import com.restrusher.partypuzl.data.models.PackTopic
import com.restrusher.partypuzl.data.models.SpiceLevel
import com.restrusher.partypuzl.data.repositories.interfaces.CustomPackRepository
import com.restrusher.partypuzl.ui.views.gameConfig.PackLabel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DealPackSourceTest {

    private val customPackRepository = mockk<CustomPackRepository>()
    private val source = DealPackSource(customPackRepository)

    @Test
    fun `every built-in pack can be shown`() = runTest {
        every { customPackRepository.getSummaries() } returns flowOf(emptyList())
        assertEquals(QuestionPackCatalog.all.map { it.id }.toSet(), source.load().keys)
    }

    @Test
    fun `a built-in pack keeps its translatable name and spice look`() = runTest {
        every { customPackRepository.getSummaries() } returns flowOf(emptyList())
        val expected = DealPack(
            PackLabel.Resource(R.string.pack_party_animals), R.drawable.ic_spice_spicy_flame, PackAccent.PINK
        )
        assertEquals(expected, source.load()[QuestionPackCatalog.OFFICIAL_PARTY_ANIMALS.id])
    }

    @Test
    fun `a custom pack shows its typed name and spice look`() = runTest {
        every { customPackRepository.getSummaries() } returns flowOf(listOf(customPack()))
        val expected = DealPack(
            PackLabel.Literal("Road trip"), R.drawable.ic_spice_medium_sparkle, PackAccent.VIOLET
        )
        assertEquals(expected, source.load()["custom_1"])
    }

    private fun customPack() = CustomPackSummary(
        packId = "custom_1",
        name = "Road trip",
        description = "",
        topic = PackTopic.TRAVEL,
        spice = SpiceLevel.MEDIUM,
        createdAt = 0L,
        isAvailable = true,
        isEnabled = true,
        entryCount = 1,
        truthCount = 1,
        dareCount = 0
    )
}
