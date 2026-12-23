package com.restrusher.partypuzl.data.packs

import com.restrusher.partypuzl.data.local.appData.appDataSource.QuestionPackCatalog
import com.restrusher.partypuzl.data.models.EnabledPackContent
import com.restrusher.partypuzl.data.repositories.interfaces.CustomPackRepository
import com.restrusher.partypuzl.data.repositories.interfaces.QuestionPackRepository
import com.restrusher.partypuzl.data.repositories.interfaces.QuestionRepository
import javax.inject.Inject

/**
 * Turns "which packs are enabled" into "what can actually be drawn this game".
 *
 * Reads the question rows for enabled packs, resolves each one's text from resources, and pools
 * everything by category. Each prompt keeps the id of the pack it came from, which is what lets the
 * game screen name it.
 */
class QuestionPackContentLoader @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val questionPackRepository: QuestionPackRepository,
    private val customPackRepository: CustomPackRepository,
    private val promptResolver: QuestionPromptResolver,
    private val seeder: QuestionPackSeeder,
    private val premiumPackContentLoader: PremiumPackContentLoader
) {

    suspend fun loadEnabledContent(): EnabledPackContent {
        seeder.seedIfNeeded()

        val deck = DeckBuilder(promptResolver)
        questionRepository.getPlayableQuestions().forEach(deck::add)
        customPackRepository.getPlayableEntries().forEach(deck::add)
        return deck.build(isMiniGamePackEnabled()) + premiumPackContentLoader.load()
    }

    /** Mini-games are code rather than prompts, so their pack is checked directly. */
    private suspend fun isMiniGamePackEnabled(): Boolean =
        questionPackRepository.getPacksOnce().any {
            it.id == QuestionPackCatalog.OFFICIAL_MINI_GAMES.id && it.isEnabled
        }
}
