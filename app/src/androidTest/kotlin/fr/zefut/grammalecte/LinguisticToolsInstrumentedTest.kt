package fr.zefut.grammalecte

import android.content.Context
import android.os.Debug
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.binding.function
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LinguisticToolsInstrumentedTest {
    @Test
    fun probeVendoredLinguisticApis() {
        val assets = ApplicationProvider.getApplicationContext<Context>().assets

        fun readAsset(path: String): String = assets.open(path).bufferedReader().use { it.readText() }

        val baselineHeap = Debug.getNativeHeapAllocatedSize()
        val coldStart = System.nanoTime()
        val js =
            QuickJs.create(Dispatchers.Default).apply {
                memoryLimit = 256L * 1024L * 1024L
                evaluationTimeoutMillis = 5_000L
            }
        try {
            js.function<String, String>("__androidReadAsset") { path -> readAsset(path) }
            runBlocking {
                js.evaluate<Any?>(
                    """
                    globalThis.self = globalThis;
                    globalThis.console = {log(){}, warn(){}, error(v){throw Error(String(v));}};
                    """.trimIndent(),
                )
                js.evaluate<Any?>(readAsset(ResearchScriptBundle.HELPER_SCRIPT))
                js.evaluate<Any?>("helpers.loadFile = path => __androidReadAsset(path);")
                for (script in ResearchScriptBundle.scriptsAfterHelpers) {
                    js.evaluate<Any?>(readAsset(script))
                }
                js.evaluate<Any?>(readAsset(ResearchScriptBundle.BRIDGE_SCRIPT))
                js.evaluate<Any?>("__grammalecteAndroid.init()")
                val engineReady = System.nanoTime()
                val engineHeap = Debug.getNativeHeapAllocatedSize()
                js.evaluate<Any?>(readAsset("grammalecte/fr/textformatter.js"))
                val formatterReady = System.nanoTime()
                val formatterHeap = Debug.getNativeHeapAllocatedSize()
                Log.i(
                    "LinguisticResearch",
                    "engineMs=${(engineReady - coldStart) / 1_000_000} nativeDelta=${engineHeap - baselineHeap}",
                )
                Log.i(
                    "LinguisticResearch",
                    "formatterMs=${(formatterReady - engineReady) / 1_000_000} nativeDelta=${formatterHeap - engineHeap}",
                )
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
                Log.i("LinguisticResearch", "warm300Ms=$elapsedMillis")
                org.junit.Assert.assertTrue("300 warm evaluations took $elapsedMillis ms", elapsedMillis < 30_000)
            }
        } finally {
            js.close()
        }
    }
}

private object ResearchScriptBundle {
    const val HELPER_SCRIPT = "grammalecte/graphspell/helpers.js"
    const val BRIDGE_SCRIPT = "android_bridge.js"

    val scriptsAfterHelpers =
        listOf(
            "grammalecte/graphspell/str_transform.js",
            "grammalecte/graphspell/dawg.js",
            "grammalecte/graphspell/char_player.js",
            "grammalecte/graphspell/lexgraph_fr.js",
            "grammalecte/graphspell/ibdawg.js",
            "grammalecte/graphspell/spellchecker.js",
            "grammalecte/text.js",
            "grammalecte/graphspell/tokenizer.js",
            "grammalecte/fr/conj.js",
            "grammalecte/fr/mfsp.js",
            "grammalecte/fr/phonet.js",
            "grammalecte/fr/cregex.js",
            "grammalecte/fr/gc_options.js",
            "grammalecte/fr/gc_functions.js",
            "grammalecte/fr/gc_rules.js",
            "grammalecte/fr/gc_rules_graph.js",
            "grammalecte/fr/gc_engine.js",
        )
}
