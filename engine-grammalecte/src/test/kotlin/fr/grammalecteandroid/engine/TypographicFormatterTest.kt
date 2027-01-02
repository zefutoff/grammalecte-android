package fr.grammalecteandroid.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path

class TypographicFormatterTest {
    @Test
    fun formatsExplicitRulesWithoutChangingProtectedText() {
        val root =
            generateSequence(Path.of("").toAbsolutePath()) { it.parent }
                .flatMap { sequenceOf(it.resolve("src/main/assets"), it.resolve("engine-grammalecte/src/main/assets")) }
                .first { Files.exists(it.resolve("android_bridge.js")) }
        val engine = GrammalecteQuickJsEngine(FileAssetTextLoader(root))
        try {
            val original = "Bonjour  !\n\nL'ami... 😀 https://example.org/a?x=1&y=2 test@example.org"
            val expected = "Bonjour\u00a0!\n\nL’ami… 😀 https://example.org/a?x=1&y=2 test@example.org"
            assertEquals(expected, engine.formatTypography(original))
            assertEquals(expected, engine.formatTypography(expected))
            assertEquals(original, engine.formatTypography(original, emptySet()))
            assertEquals("L'ami…", engine.formatTypography("L'ami...", setOf(TypographicRule.ELLIPSIS)))
            assertEquals("L’ami…", engine.formatTypography("L'ami..."))
            assertEquals("`a  b...`", engine.formatTypography("`a  b...`"))
            engine.close()
            assertEquals(expected, engine.formatTypography(original))
        } finally {
            engine.close()
        }
    }

    private class FileAssetTextLoader(
        private val root: Path,
    ) : AssetTextLoader {
        override fun readText(path: String): String {
            val file = root.resolve(AssetPathNormalizer.normalize(path)).normalize()
            check(file.startsWith(root))
            return Files.readString(file)
        }
    }
}
