package com.restrusher.partypuzl.data.packs

import android.content.Context
import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.restrusher.partypuzl.data.local.appData.appDataSource.QuestionCatalog
import com.restrusher.partypuzl.data.local.appData.appDataSource.QuestionPackCatalog
import com.restrusher.partypuzl.data.models.PackCategory
import com.restrusher.partypuzl.data.models.PackTier
import com.restrusher.partypuzl.data.models.QuestionSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/**
 * Guards the seam between [QuestionCatalog]'s hardcoded indices and the `string-array`s they point
 * at.
 *
 * That seam is only checked by eye today, and it fails quietly in both directions: an index past
 * the end of its array is dropped by `QuestionPackSeeder` (a silently shorter deck), and an array
 * longer than its declared range leaves prompts that are never dealt at all. Neither shows up as
 * a crash, in a build, or in a smoke test.
 *
 * Instrumented rather than a plain unit test because every check needs real resources — and it
 * needs the *localised* ones, since `QuestionPromptResolver` reads whichever locale is active.
 */
@RunWith(AndroidJUnit4::class)
class QuestionPackIntegrityTest {

    private lateinit var resolver: QuestionPromptResolver

    @Before
    fun setUp() {
        resolver = QuestionPromptResolver(InstrumentationRegistry.getInstrumentation().targetContext)
    }

    /** Every index the catalog declares must produce a prompt, for every pack. */
    @Test
    fun everyCatalogedQuestionResolves() {
        QuestionCatalog.allEntries().forEach { (packId, ref) ->
            val prompt: Any? = when (ref.source.category) {
                PackCategory.TRUTH_OR_DARE -> resolver.textAt(ref.source, ref.index)
                PackCategory.STICKY_DARE -> resolver.stickyDareAt(ref.source, ref.index)
                PackCategory.QUIZ -> resolver.triviaAt(ref.source, ref.index)
                PackCategory.MINI_GAME -> Unit
            }
            assertNotNull(
                "$packId declares ${ref.source}[${ref.index}], which does not resolve",
                prompt
            )
        }
    }

    /**
     * Every official question ships four distinct answers in every language, and its key points
     * at one of them. The resolver drops blank options and a key outside A–D, so a short array or
     * a bad key shows up here as fewer than four options or no prompt at all.
     */
    @Test
    fun everyOfficialQuestionHasFourDistinctOptionsInEveryLanguage() {
        LANGUAGES.forEach { language ->
            val localized = QuestionPromptResolver(contextFor(language))
            quizRefs().forEach { (packId, ref) ->
                val options = localized.triviaAt(ref.source, ref.index)?.options.orEmpty()
                val where = "$language $packId ${ref.source}[${ref.index}]: $options"
                assertEquals(where, 4, options.toSet().size)
            }
        }
    }

    /** An array item the catalog never points at is a question that can never be dealt. */
    @Test
    fun everyQuizQuestionBelongsToAPack() {
        val cataloged = quizRefs().map { (_, ref) -> ref.index }.toSet()
        assertEquals(cataloged, (0 until resolver.sizeOf(QuestionSource.OFFICIAL_TRIVIA)).toSet())
    }

    /**
     * `EnabledPackContent.availableCategories` only offers Truth or Dare when the deck holds both
     * halves, so a Truth-or-Dare pack that ships only one is unplayable on its own.
     */
    @Test
    fun truthOrDarePacksShipBothHalves() {
        QuestionPackCatalog.all
            .filter { it.category == PackCategory.TRUTH_OR_DARE && it.tier != PackTier.PREMIUM }
            .forEach { definition ->
                val sources = QuestionCatalog.questionsFor(definition.id).map { it.source }
                assertTrue(
                    "${definition.id} has no truths",
                    sources.any { !it.isDare && it.category == PackCategory.TRUTH_OR_DARE }
                )
                assertTrue(
                    "${definition.id} has no dares",
                    sources.any { it.isDare }
                )
            }
    }

    /**
     * Sticky dares are assembled from four parallel arrays, and the resolver returns null the
     * moment one is short — which would read as a missing dare rather than a mismatched array.
     */
    @Test
    fun stickyDareArraysAreParallel() {
        listOf(QuestionSource.OFFICIAL_STICKY_DARES)
            .forEach { source ->
                repeat(resolver.sizeOf(source)) { index ->
                    val prompt = resolver.stickyDareAt(source, index)
                    assertNotNull("$source[$index]: parallel arrays disagree", prompt)
                    assertTrue(
                        "$source[$index] has a blank present-continuous, which is the ticker " +
                                "phrasing and the per-player dedup key",
                        prompt!!.presentContinuous.isNotBlank()
                    )
                }
            }
    }

    private fun quizRefs() = QuestionCatalog.allEntries()
        .filter { (_, ref) -> ref.source.category == PackCategory.QUIZ }

    private fun contextFor(language: String): Context {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(language))
        return base.createConfigurationContext(configuration)
    }

    private companion object {
        val LANGUAGES = listOf("en", "es")
    }
}
