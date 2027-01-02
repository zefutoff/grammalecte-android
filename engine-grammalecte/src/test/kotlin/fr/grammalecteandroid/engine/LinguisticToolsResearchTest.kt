package fr.grammalecteandroid.engine

import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.binding.function
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path

class LinguisticToolsResearchTest {
    @Test
    fun probeVendoredLinguisticApis() {
        val root =
            generateSequence(Path.of("").toAbsolutePath()) { it.parent }
                .flatMap { sequenceOf(it.resolve("src/main/assets"), it.resolve("engine-grammalecte/src/main/assets")) }
                .first { Files.isRegularFile(it.resolve(GrammalecteScriptBundle.BRIDGE_SCRIPT)) }
        val js =
            QuickJs.create(Dispatchers.Default).apply {
                memoryLimit = 256L * 1024L * 1024L
                evaluationTimeoutMillis = 5_000L
            }
        try {
            js.function<String, String>("__androidReadAsset") { path -> Files.readString(root.resolve(path)) }
            runBlocking {
                js.evaluate<Any?>(
                    """
                    globalThis.self = globalThis;
                    globalThis.console = {log(){}, warn(){}, error(v){throw Error(String(v));}};
                    """.trimIndent(),
                )
                js.evaluate<Any?>(Files.readString(root.resolve(GrammalecteScriptBundle.HELPER_SCRIPT)))
                js.evaluate<Any?>("helpers.loadFile = path => __androidReadAsset(path);")
                for (script in GrammalecteScriptBundle.scriptsAfterHelpers) {
                    js.evaluate<Any?>(Files.readString(root.resolve(script)))
                }
                js.evaluate<Any?>(Files.readString(root.resolve(GrammalecteScriptBundle.BRIDGE_SCRIPT)))
                js.evaluate<Any?>("__grammalecteAndroid.init()")
                js.evaluate<Any?>(Files.readString(root.resolve("grammalecte/fr/textformatter.js")))
                assertEquals(
                    "Un exemple",
                    js.evaluate<String>("new TextFormatter().formatTextRule('Un  exemple', 'between_words')"),
                )
                assertEquals(
                    "Bonjour\u00a0!",
                    js.evaluate<String>("new TextFormatter().formatTextRule('Bonjour !', 'nbsp_before_punctuation')"),
                )
                assertEquals(
                    "Un exemple",
                    js.evaluate<String>(
                        "new TextFormatter().formatTextRule(" +
                            "new TextFormatter().formatTextRule('Un  exemple', 'between_words'), 'between_words')",
                    ),
                )
                assertEquals(
                    "mangeons",
                    js.evaluate<String>("conj.getConj('manger', ':Ip', ':1p')"),
                )
                assertEquals(
                    "je prends",
                    js.evaluate<String>("'je ' + conj.getConj('prendre', ':Ip', ':1s')"),
                )
                assertEquals(
                    "false",
                    js.evaluate<String>("String(conj.isVerb('zzzzgrammalecte'))"),
                )
                assertEquals(
                    "true",
                    js.evaluate<String>("String(gc_engine.getSpellChecker().getLemma('mangeaient').includes('manger'))"),
                )
                assertEquals(
                    "true",
                    js.evaluate<String>("String(gc_engine.getSpellChecker().getLemma('portions').includes('porter'))"),
                )
                assertEquals(
                    "true",
                    js.evaluate<String>("String(gc_engine.getSpellChecker().getLemma('portions').includes('portion'))"),
                )
                assertEquals(
                    "0",
                    js.evaluate<String>("String(gc_engine.getSpellChecker().getLemma('zzzzgrammalecte').length)"),
                )
                assertEquals(
                    "nous avons mangé",
                    js.evaluate<String>("new Verb('manger').conjugue(':Ip', ':1p', false, false, true, false, false)"),
                )
                assertEquals(
                    "true",
                    js.evaluate<String>("String(gc_engine.getSpellChecker().getMorph('portions').length > 1)"),
                )
                for (dictionary in listOf("fr-classic.json", "fr-reform.json", "fr-allvars.json")) {
                    assertEquals(
                        "true",
                        js.evaluate<String>("__grammalecteAndroid.setDictionary('$dictionary')"),
                    )
                    assertEquals(
                        "true",
                        js.evaluate<String>("String(gc_engine.getSpellChecker().getLemma('mangeaient').includes('manger'))"),
                    )
                }
                val url = "https://example.org/a?x=1&y=2"
                val formattedUrl =
                    js.evaluate<String>("new TextFormatter().formatText('$url')")
                assertEquals(url, formattedUrl)
                js.evaluationTimeoutMillis = 2_000L
                val started = System.nanoTime()
                repeat(100) {
                    js.evaluate<String>("new TextFormatter().formatText('Un  exemple !')")
                    js.evaluate<String>("conj.getConj('prendre', ':Ip', ':1s')")
                    js.evaluate<String>("JSON.stringify(gc_engine.getSpellChecker().getLemma('portions'))")
                }
                val elapsedMillis = (System.nanoTime() - started) / 1_000_000
                org.junit.Assert.assertTrue("300 warm evaluations took $elapsedMillis ms", elapsedMillis < 30_000)
            }
        } finally {
            js.close()
        }
    }
}
