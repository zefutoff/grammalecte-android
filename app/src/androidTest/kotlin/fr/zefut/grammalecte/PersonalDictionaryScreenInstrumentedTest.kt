package fr.zefut.grammalecte

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonalDictionaryScreenInstrumentedTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComposeUiTestHostActivity>()

    @Test
    fun addAndRemoveActionsAreWired() {
        var query by mutableStateOf("")
        var added = 0
        var back = 0
        var removed = ""

        composeRule.setContent {
            PersonalDictionaryScreen(
                query = query,
                words = listOf("grammalecte"),
                status = "1 mot",
                statusIsError = false,
                busy = false,
                add = null,
                edit = null,
                onQueryChange = { query = it },
                onAdd = { added++ },
                onAddInputChange = {},
                onAddConfirm = {},
                onAddCancel = {},
                onRemove = { removed = it },
                onEdit = {},
                onEditInputChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onBack = { back++ },
            )
        }

        composeRule.onNodeWithTag("dictionary-search").performTextReplacement("GRAMMA")
        composeRule.onNodeWithTag("dictionary-count").assertTextContains("Résultats : 1 sur 1")
        composeRule.onNodeWithTag("dictionary-add").assertIsEnabled().performClick()
        composeRule.onNodeWithTag("personal-dictionary").performScrollToNode(hasTestTag("dictionary-edit-grammalecte"))
        composeRule.onNodeWithText("Supprimer").assertIsEnabled().performClick()
        composeRule.onNodeWithTag("personal-dictionary").performScrollToNode(hasTestTag("dictionary-heading"))
        composeRule.onNodeWithContentDescription("Retour").performClick()
        composeRule.runOnIdle {
            assertEquals("GRAMMA", query)
            assertEquals(1, added)
            assertEquals(1, back)
            assertEquals("grammalecte", removed)
        }
    }

    @Test
    fun duplicateFeedbackIsAccessible() {
        composeRule.setContent {
            PersonalDictionaryScreen(
                query = "",
                words = listOf("grammalecte"),
                status = "Ce mot est déjà dans le dictionnaire.",
                statusIsError = true,
                busy = false,
                add = null,
                edit = null,
                onQueryChange = {},
                onAdd = {},
                onAddInputChange = {},
                onAddConfirm = {},
                onAddCancel = {},
                onRemove = {},
                onEdit = {},
                onEditInputChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onBack = {},
            )
        }

        composeRule
            .onNodeWithTag("dictionary-status")
            .assertTextContains("Ce mot est déjà dans le dictionnaire.")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun busyStateDisablesEditingAndActions() {
        composeRule.setContent {
            PersonalDictionaryScreen(
                query = "",
                words = listOf("grammalecte"),
                status = "Chargement…",
                statusIsError = false,
                busy = true,
                add = null,
                edit = null,
                onQueryChange = {},
                onAdd = {},
                onAddInputChange = {},
                onAddConfirm = {},
                onAddCancel = {},
                onRemove = {},
                onEdit = {},
                onEditInputChange = {},
                onEditConfirm = {},
                onEditCancel = {},
                onBack = {},
            )
        }

        composeRule.onNodeWithTag("dictionary-search").assertIsEnabled()
        composeRule.onNodeWithTag("dictionary-add").assertIsNotEnabled()
        composeRule.onNodeWithTag("dictionary-status").assertTextContains("Chargement…")
        composeRule.onNodeWithTag("personal-dictionary").performScrollToNode(hasTestTag("dictionary-edit-grammalecte"))
        composeRule.onNodeWithText("Modifier").assertIsNotEnabled()
        composeRule.onNodeWithText("Supprimer").assertIsNotEnabled()
    }
}
