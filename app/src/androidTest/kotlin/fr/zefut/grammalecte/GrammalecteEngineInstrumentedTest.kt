package fr.zefut.grammalecte

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.grammalecteandroid.core.IssueKind
import fr.grammalecteandroid.engine.GrammalecteDictionary
import fr.grammalecteandroid.engine.GrammalecteDictionaryPreferences
import fr.grammalecteandroid.engine.GrammalectePersonalDictionaryPreferences
import fr.grammalecteandroid.engine.GrammalecteQuickJsEngine
import fr.grammalecteandroid.engine.GrammalecteRulePreferences
import fr.grammalecteandroid.engine.PersonalDictionaryEditResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GrammalecteEngineInstrumentedTest {
    @Test
    fun grammalecteDictionaryIsPackagedInApplication() {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        context.assets
            .open(
                "grammalecte/graphspell/" +
                    "_dictionaries/fr-allvars.json",
            ).use { stream ->
                assertTrue(
                    "Expected packaged Grammalecte dictionary",
                    stream.read() >= 0,
                )
            }
    }

    @Test
    fun realPackagedEngineChecksSpellingAndGrammar() {
        val text = "🙂 Je suis aller au magasin."

        withEngine { engine ->
            val wordResult =
                engine.checkWord(
                    word = "magazin",
                    localeTag = "fr-FR",
                    suggestionLimit = 8,
                )

            assertFalse(wordResult.valid)

            assertTrue(
                "Expected «magasin» in ${wordResult.suggestions}",
                "magasin" in wordResult.suggestions,
            )

            val issues =
                engine.check(
                    text = text,
                    localeTag = "fr-FR",
                )

            val issue =
                issues.firstOrNull { candidate ->
                    candidate.start >= 0 &&
                        candidate.endExclusive <= text.length &&
                        text.substring(
                            candidate.start,
                            candidate.endExclusive,
                        ) == "aller"
                } ?: error(
                    "Expected issue on «aller», got $issues",
                )

            assertEquals(
                IssueKind.GRAMMAR,
                issue.kind,
            )

            assertEquals(
                text.indexOf("aller"),
                issue.start,
            )

            assertEquals(
                text.indexOf("aller") + "aller".length,
                issue.endExclusive,
            )

            assertTrue(
                "Expected «allé» in ${issue.suggestions}",
                "allé" in issue.suggestions,
            )
        }
    }

    @Test
    fun existingEngineRefreshesStoredRuleOptions() {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        val preferences =
            GrammalecteRulePreferences(context)

        preferences.reset()

        val engine =
            GrammalecteQuickJsEngine(context)

        val text =
            "Elle c'est rendu compte de son erreur."

        fun hasApostropheIssue(): Boolean =
            engine
                .check(
                    text = text,
                    localeTag = "fr-FR",
                ).any { issue ->
                    text.substring(
                        issue.start,
                        issue.endExclusive,
                    ) == "c'" &&
                        "c’" in issue.suggestions
                }

        try {
            assertTrue(
                "Expected apostrophe correction by default",
                hasApostropheIssue(),
            )

            preferences.setRuleOption(
                id = "apos",
                enabled = false,
            )

            assertFalse(
                "Expected existing engine to pick up disabled apos option",
                hasApostropheIssue(),
            )

            preferences.reset()

            assertTrue(
                "Expected reset to restore apostrophe correction",
                hasApostropheIssue(),
            )
        } finally {
            preferences.reset()
            engine.close()
        }
    }

    @Test
    fun existingEngineRefreshesStoredDictionarySelection() {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        val preferences =
            GrammalecteDictionaryPreferences(context)

        preferences.reset()

        val engine =
            GrammalecteQuickJsEngine(context)

        fun isValid(word: String): Boolean =
            engine
                .checkWord(
                    word = word,
                    localeTag = "fr-FR",
                    suggestionLimit = 5,
                ).valid

        try {
            assertTrue(
                "Expected classic spelling to be valid by default",
                isValid("coût"),
            )

            assertTrue(
                "Expected reformed spelling to be valid by default",
                isValid("cout"),
            )

            preferences.select(
                GrammalecteDictionary.CLASSIC,
            )

            assertTrue(
                "Expected classic spelling after selecting classic dictionary",
                isValid("coût"),
            )

            assertFalse(
                "Expected reformed spelling to be rejected by classic dictionary",
                isValid("cout"),
            )

            preferences.select(
                GrammalecteDictionary.REFORM_1990,
            )

            assertFalse(
                "Expected classic spelling to be rejected by reformed dictionary",
                isValid("coût"),
            )

            assertTrue(
                "Expected reformed spelling after selecting reform dictionary",
                isValid("cout"),
            )

            preferences.reset()

            assertTrue(
                "Expected classic spelling after restoring all variants",
                isValid("coût"),
            )

            assertTrue(
                "Expected reformed spelling after restoring all variants",
                isValid("cout"),
            )
        } finally {
            preferences.reset()
            engine.close()
        }
    }

    @Test
    fun existingEngineRefreshesStoredPersonalDictionary() {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        val preferences =
            GrammalectePersonalDictionaryPreferences(context)

        val personalWord =
            "grammalecteandroidique"

        preferences.reset()

        val engine =
            GrammalecteQuickJsEngine(context)

        fun isValid(): Boolean =
            engine
                .checkWord(
                    word = personalWord,
                    localeTag = "fr-FR",
                    suggestionLimit = 5,
                ).valid

        try {
            assertFalse(
                "Expected personal word to be unknown initially",
                isValid(),
            )

            preferences.replace(
                listOf(personalWord),
            )

            assertTrue(
                "Expected existing engine to load stored personal word",
                isValid(),
            )

            preferences.reset()

            assertFalse(
                "Expected existing engine to remove cleared personal word",
                isValid(),
            )
        } finally {
            preferences.reset()
            engine.close()
        }
    }

    @Test
    fun replacingPersonalDictionaryWordPreservesEntriesAndRefreshesOtherEngines() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = GrammalectePersonalDictionaryPreferences(context)
        val original = "grammalecteandroidique"
        val replacement = "grammalecteandroidissime"
        val other = "grammalectepersonnelique"
        preferences.replace(listOf(original, other))
        val editor = GrammalecteQuickJsEngine(context)
        val reader = GrammalecteQuickJsEngine(context)

        try {
            val initial = listOf(original, other).sorted()
            assertEquals(initial, editor.personalDictionaryWords())
            assertEquals(initial, reader.personalDictionaryWords())

            assertEquals(PersonalDictionaryEditResult.DUPLICATE, editor.replacePersonalDictionaryWord(original, other))
            assertEquals(PersonalDictionaryEditResult.UNCHANGED, editor.replacePersonalDictionaryWord(original, original))
            assertEquals(PersonalDictionaryEditResult.MISSING, editor.replacePersonalDictionaryWord("absent", replacement))
            assertTrue(runCatching { editor.replacePersonalDictionaryWord(original, "deux mots") }.isFailure)
            // JavaScript rejects an embedded BOM as whitespace even though Kotlin does not.
            assertTrue(runCatching { editor.replacePersonalDictionaryWord(original, "mot\uFEFFinvalide") }.isFailure)
            assertEquals(initial, preferences.words())
            assertEquals(initial, editor.personalDictionaryWords())
            assertTrue(editor.checkWord(original, "fr-FR", 5).valid)

            assertEquals(
                PersonalDictionaryEditResult.REPLACED,
                editor.replacePersonalDictionaryWord(original, replacement),
            )
            val updated = listOf(replacement, other).sorted()
            assertEquals(updated, editor.personalDictionaryWords())
            assertEquals(updated, preferences.words())
            assertEquals(updated, reader.personalDictionaryWords())
            assertTrue(reader.checkWord(replacement, "fr-FR", 5).valid)
            assertFalse(reader.checkWord(original, "fr-FR", 5).valid)

            val reopened = GrammalecteQuickJsEngine(context)
            try {
                assertEquals(updated, reopened.personalDictionaryWords())
            } finally {
                reopened.close()
            }
        } finally {
            reader.close()
            editor.close()
            preferences.reset()
        }
    }

    @Test
    fun resetToDefaultsPersistsAcrossEngineRestart() {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        val rulePreferences =
            GrammalecteRulePreferences(context)

        val dictionaryPreferences =
            GrammalecteDictionaryPreferences(context)

        val personalPreferences =
            GrammalectePersonalDictionaryPreferences(context)

        val personalWord =
            "grammalecteandroidique"

        rulePreferences.reset()
        dictionaryPreferences.reset()
        personalPreferences.reset()

        var firstEngine: GrammalecteQuickJsEngine? =
            GrammalecteQuickJsEngine(context)

        var secondEngine: GrammalecteQuickJsEngine? = null

        fun isValid(
            engine: GrammalecteQuickJsEngine,
            word: String,
        ): Boolean =
            engine
                .checkWord(
                    word = word,
                    localeTag = "fr-FR",
                    suggestionLimit = 5,
                ).valid

        try {
            val currentEngine =
                requireNotNull(firstEngine)

            currentEngine.setDictionary(
                GrammalecteDictionary.CLASSIC,
            )

            currentEngine.addPersonalDictionaryWord(
                personalWord,
            )

            currentEngine.setRuleOption(
                id = "apos",
                enabled = false,
            )

            assertEquals(
                GrammalecteDictionary.CLASSIC,
                currentEngine.selectedDictionary(),
            )

            assertTrue(
                personalWord in
                    currentEngine.personalDictionaryWords(),
            )

            assertFalse(
                currentEngine
                    .ruleOptions()
                    .first { option ->
                        option.id == "apos"
                    }.enabled,
            )

            currentEngine.resetToDefaults()

            currentEngine.close()
            firstEngine = null

            secondEngine =
                GrammalecteQuickJsEngine(context)

            val reopenedEngine =
                requireNotNull(secondEngine)

            assertEquals(
                GrammalecteDictionary.ALL_VARIANTS,
                reopenedEngine.selectedDictionary(),
            )

            assertTrue(
                reopenedEngine
                    .personalDictionaryWords()
                    .isEmpty(),
            )

            assertFalse(
                "Expected personal word to remain removed after restart",
                isValid(
                    reopenedEngine,
                    personalWord,
                ),
            )

            assertTrue(
                "Expected classic spelling after restart",
                isValid(
                    reopenedEngine,
                    "coût",
                ),
            )

            assertTrue(
                "Expected reformed spelling after restart",
                isValid(
                    reopenedEngine,
                    "cout",
                ),
            )

            assertTrue(
                "Expected rule options to remain at defaults after restart",
                reopenedEngine
                    .ruleOptions()
                    .all { option ->
                        option.enabled ==
                            option.defaultEnabled
                    },
            )

            assertEquals(
                GrammalecteDictionary.ALL_VARIANTS,
                dictionaryPreferences.selected(),
            )

            assertTrue(
                personalPreferences.words().isEmpty(),
            )

            assertTrue(
                rulePreferences.overrides().isEmpty(),
            )
        } finally {
            firstEngine?.close()
            secondEngine?.close()

            rulePreferences.reset()
            dictionaryPreferences.reset()
            personalPreferences.reset()
        }
    }

    @Test
    fun importedPreferencesPersistAcrossEngineRestart() {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        val rulePreferences =
            GrammalecteRulePreferences(context)

        val dictionaryPreferences =
            GrammalecteDictionaryPreferences(context)

        val personalPreferences =
            GrammalectePersonalDictionaryPreferences(context)

        val personalWord =
            "grammalecteandroidique"

        rulePreferences.reset()
        dictionaryPreferences.reset()
        personalPreferences.reset()

        var firstEngine: GrammalecteQuickJsEngine? =
            GrammalecteQuickJsEngine(context)

        var secondEngine: GrammalecteQuickJsEngine? = null

        try {
            val currentEngine =
                requireNotNull(firstEngine)

            currentEngine.setDictionary(
                GrammalecteDictionary.CLASSIC,
            )

            currentEngine.setRuleOption(
                id = "apos",
                enabled = false,
            )

            currentEngine.addPersonalDictionaryWord(
                personalWord,
            )

            val exported =
                currentEngine.exportPreferences()

            currentEngine.setDictionary(
                GrammalecteDictionary.REFORM_1990,
            )

            currentEngine.resetRuleOptions()

            currentEngine.importPreferences(
                exported,
            )

            currentEngine.close()
            firstEngine = null

            secondEngine =
                GrammalecteQuickJsEngine(context)

            val reopenedEngine =
                requireNotNull(secondEngine)

            assertEquals(
                GrammalecteDictionary.CLASSIC,
                reopenedEngine.selectedDictionary(),
            )

            assertFalse(
                "Expected imported apos override after restart",
                reopenedEngine
                    .ruleOptions()
                    .first { option ->
                        option.id == "apos"
                    }.enabled,
            )

            assertEquals(
                listOf(personalWord),
                reopenedEngine.personalDictionaryWords(),
            )

            assertTrue(
                "Personal dictionary must remain untouched by import",
                reopenedEngine
                    .checkWord(
                        word = personalWord,
                        localeTag = "fr-FR",
                        suggestionLimit = 5,
                    ).valid,
            )

            assertEquals(
                GrammalecteDictionary.CLASSIC,
                dictionaryPreferences.selected(),
            )

            assertEquals(
                mapOf(
                    "apos" to false,
                ),
                rulePreferences.overrides(),
            )

            assertEquals(
                listOf(personalWord),
                personalPreferences.words(),
            )
        } finally {
            firstEngine?.close()
            secondEngine?.close()

            rulePreferences.reset()
            dictionaryPreferences.reset()
            personalPreferences.reset()
        }
    }

    private fun withEngine(block: (GrammalecteQuickJsEngine) -> Unit) {
        val context =
            ApplicationProvider.getApplicationContext<Context>()

        val engine =
            GrammalecteQuickJsEngine(context)

        try {
            block(engine)
        } finally {
            engine.close()
        }
    }
}
