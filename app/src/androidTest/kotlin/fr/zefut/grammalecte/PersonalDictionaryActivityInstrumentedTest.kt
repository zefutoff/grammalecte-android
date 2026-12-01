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
