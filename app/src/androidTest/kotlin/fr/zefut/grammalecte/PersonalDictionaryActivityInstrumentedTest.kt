package fr.zefut.grammalecte

import android.content.Context
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.grammalecteandroid.engine.GrammalectePersonalDictionaryPreferences
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonalDictionaryActivityInstrumentedTest {
    @get:Rule val composeRule = createEmptyComposeRule()

    @Test
    fun editValidatesCancelsAndPersistsAcrossRecreation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = GrammalectePersonalDictionaryPreferences(context)
        val original = "grammalecteandroidique"
        val other = "grammalectepersonnelique"
        val replacement = "grammalecteandroidissime"
        val initial = listOf(original, other).sorted()
        preferences.replace(initial)

        try {
            ActivityScenario.launch(PersonalDictionaryActivity::class.java).use { scenario ->
                waitForWordCount()
                openEdit(original)
                composeRule.onNodeWithTag("dictionary-edit-input").assertTextContains(original)
                composeRule.onNodeWithTag("dictionary-edit-input").performTextReplacement(replacement)
                composeRule.onNodeWithText("Annuler").performClick()
                composeRule.onNodeWithTag("dictionary-edit-input").assertDoesNotExist()
                assertEquals(initial, preferences.words())

                openEdit(original)
                submit("")
                assertError("Saisissez un mot.")
                submit("a".repeat(65))
                assertError("Le mot ne doit pas dépasser 64 caractères.")
                submit("deux mots")
                assertError("Saisissez un seul mot à la fois.")
                submit(other)
                composeRule.waitUntil(30_000) {
                    composeRule.onAllNodesWithTag("dictionary-edit-error").fetchSemanticsNodes().isNotEmpty()
                }
                assertError("Ce mot est déjà dans le dictionnaire.")
                assertEquals(initial, preferences.words())
                composeRule.onNodeWithTag("dictionary-edit-input").assertTextContains(other)

                submit(replacement)
                composeRule.waitUntil(30_000) {
                    composeRule.onAllNodesWithTag("dictionary-edit-input").fetchSemanticsNodes().isEmpty()
                }
                val updated = listOf(replacement, other).sorted()
                assertEquals(updated, preferences.words())

                scenario.recreate()
                waitForWordCount()
                openEdit(replacement)
                composeRule.onNodeWithTag("dictionary-edit-input").assertTextContains(replacement)
                composeRule.onNodeWithText("Annuler").performClick()
                assertEquals(updated, preferences.words())
            }
        } finally {
            preferences.reset()
        }
    }

    @Test
    fun searchMatchesSubstringsIgnoresCaseAndSurvivesRecreation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = GrammalectePersonalDictionaryPreferences(context)
        val matching = listOf("Alphaunique", "betaalphaunique")
        val initial = (matching + (1..18).map { "syntheticword$it" }).sorted()
        preferences.replace(initial)

        try {
            ActivityScenario.launch(PersonalDictionaryActivity::class.java).use { scenario ->
                waitForCount("20 mots enregistrés.")
                search("ALPHA")
                waitForCount("Résultats : 2 sur 20")
                scrollTo("dictionary-edit-Alphaunique")
                scrollTo("dictionary-edit-betaalphaunique")
                assertEquals(initial, preferences.words())

                scenario.recreate()
                waitForCount("Résultats : 2 sur 20")
                composeRule.onNodeWithTag("dictionary-search").assertTextContains("ALPHA")
                search("inexistant")
                waitForCount("Résultats : 0 sur 20")
                composeRule.onNodeWithTag("dictionary-no-results").assertExists()
                composeRule.onNodeWithContentDescription("Effacer la recherche").performClick()
                waitForCount("20 mots enregistrés.")
                assertEquals(initial, preferences.words())
            }
        } finally {
            preferences.reset()
        }
    }

    @Test
    fun addAndFilteredMutationsPreserveQueryAndStoredWords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = GrammalectePersonalDictionaryPreferences(context)
        val original = "alphasynthétique"
        val other = "betasynthétique"
        val added = "alphainédit"
        val replacement = "gammasynthétique"
        val initial = listOf(original, other).sorted()
        preferences.replace(initial)

        try {
            ActivityScenario.launch(PersonalDictionaryActivity::class.java).use { scenario ->
                waitForWordCount()
                search("ALPHA")
                waitForCount("Résultats : 1 sur 2")

                openAdd()
                composeRule.onNodeWithTag("dictionary-add-input").performTextReplacement(added)
                composeRule.onNodeWithText("Annuler").performClick()
                assertEquals(initial, preferences.words())
                waitForCount("Résultats : 1 sur 2")

                openAdd()
                submitAdd("")
                assertAddError("Saisissez un mot.")
                submitAdd("a".repeat(65))
                assertAddError("Le mot ne doit pas dépasser 64 caractères.")
                submitAdd("deux mots")
                assertAddError("Saisissez un seul mot à la fois.")
                submitAdd(other)
                composeRule.waitUntil(30_000) {
                    composeRule.onAllNodesWithTag("dictionary-add-error").fetchSemanticsNodes().isNotEmpty()
                }
                assertAddError("Ce mot est déjà dans le dictionnaire.")
                composeRule.onNodeWithTag("dictionary-add-input").assertTextContains(other)
                assertEquals(initial, preferences.words())

                submitAdd(added)
                composeRule.waitUntil(30_000) {
                    composeRule.onAllNodesWithTag("dictionary-add-input").fetchSemanticsNodes().isEmpty()
                }
                waitForCount("Résultats : 2 sur 3")
                composeRule.onNodeWithTag("dictionary-status").assertTextContains("Mot ajouté.")
                assertEquals((initial + added).sorted(), preferences.words())

                openEdit(original)
                submit(replacement)
                composeRule.waitUntil(30_000) {
                    composeRule.onAllNodesWithTag("dictionary-edit-input").fetchSemanticsNodes().isEmpty()
                }
                waitForCount("Résultats : 1 sur 3")
                composeRule.onNodeWithTag("dictionary-status").assertTextContains("Mot modifié.")
                assertEquals(listOf(added, other, replacement).sorted(), preferences.words())

                scrollTo("dictionary-remove-$added")
                composeRule.onNodeWithTag("dictionary-remove-$added").performClick()
                waitForCount("Résultats : 0 sur 2")
                composeRule.onNodeWithTag("dictionary-status").assertTextContains("Mot supprimé.")
                composeRule.onNodeWithTag("dictionary-no-results").assertExists()
                composeRule.onNodeWithTag("dictionary-search").assertTextContains("ALPHA")
                val updated = listOf(other, replacement).sorted()
                assertEquals(updated, preferences.words())

                scenario.recreate()
                waitForCount("Résultats : 0 sur 2")
                composeRule.onNodeWithContentDescription("Effacer la recherche").performClick()
                waitForWordCount()
                assertEquals(updated, preferences.words())
            }
        } finally {
            preferences.reset()
        }
    }

    @Test
    fun emptyDictionaryRemainsDistinctFromNoMatches() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = GrammalectePersonalDictionaryPreferences(context)
        preferences.reset()
        try {
            ActivityScenario.launch(PersonalDictionaryActivity::class.java).use {
                waitForCount("Aucun mot enregistré.")
                search("absent")
                waitForCount("Résultats : 0 sur 0")
                composeRule.onNodeWithTag("dictionary-empty").assertExists()
                composeRule.onNodeWithTag("dictionary-no-results").assertDoesNotExist()
                openAdd()
                submitAdd("synthétiquement")
                composeRule.waitUntil(30_000) {
                    composeRule.onAllNodesWithTag("dictionary-add-input").fetchSemanticsNodes().isEmpty()
                }
                waitForCount("Résultats : 0 sur 1")
                composeRule.onNodeWithTag("dictionary-no-results").assertExists()
                composeRule.onNodeWithTag("dictionary-search").assertTextContains("absent")
                assertEquals(listOf("synthétiquement"), preferences.words())
            }
        } finally {
            preferences.reset()
        }
    }

    private fun search(query: String) {
        composeRule.onNodeWithTag("dictionary-search").performTextReplacement(query)
    }

    private fun waitForCount(count: String) {
        composeRule.waitUntil(30_000) {
            composeRule.onAllNodesWithText(count).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun scrollTo(tag: String) {
        composeRule.onNodeWithTag("personal-dictionary").performScrollToNode(hasTestTag(tag))
        composeRule.onNodeWithTag(tag).assertExists()
    }

    private fun openAdd() {
        composeRule.onNodeWithTag("dictionary-add").performClick()
    }

    private fun submitAdd(word: String) {
        composeRule.onNodeWithTag("dictionary-add-input").performTextReplacement(word)
        composeRule.onNodeWithText("Ajouter").performClick()
    }

    private fun assertAddError(message: String) {
        composeRule
            .onNodeWithTag("dictionary-add-error")
            .assertTextContains(message)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    private fun waitForWordCount() {
        composeRule.waitUntil(30_000) {
            composeRule.onAllNodesWithText("2 mots enregistrés.").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun openEdit(word: String) {
        val tag = "dictionary-edit-$word"
        composeRule.onNodeWithTag("personal-dictionary").performScrollToNode(hasTestTag(tag))
        composeRule.onNodeWithTag(tag).performClick()
    }

    private fun submit(word: String) {
        composeRule.onNodeWithTag("dictionary-edit-input").performTextReplacement(word)
        composeRule.onNodeWithText("Enregistrer").performClick()
    }

    private fun assertError(message: String) {
        composeRule
            .onNodeWithTag("dictionary-edit-error")
            .assertTextContains(message)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }
}
