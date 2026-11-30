package fr.zefut.grammalecte

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import fr.grammalecteandroid.engine.GrammalecteQuickJsEngine
import fr.grammalecteandroid.engine.PersonalDictionaryEditResult
import java.util.concurrent.Executors

class PersonalDictionaryActivity : ComponentActivity() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "GrammalectePersonalDictionary")
        }

    private var input by mutableStateOf("")
    private var edit by mutableStateOf<DictionaryEditState?>(null)
    private var words by mutableStateOf<List<String>>(emptyList())
    private var status by mutableStateOf("Chargement…")
    private var statusIsError by mutableStateOf(false)
    private var busy by mutableStateOf(true)
    private var engine: GrammalecteQuickJsEngine? = null

    @Volatile
    private var destroyed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        input = savedInstanceState?.getString(STATE_INPUT).orEmpty()
        savedInstanceState?.getString(STATE_EDIT_ORIGINAL)?.let { original ->
            edit = DictionaryEditState(original, savedInstanceState.getString(STATE_EDIT_INPUT) ?: original)
        }
        setContent {
            PersonalDictionaryScreen(
                input = input,
                words = words,
                status = status,
                statusIsError = statusIsError,
                busy = busy,
                edit = edit,
                onInputChange = {
                    input = it
                    if (statusIsError) renderWords(words)
                },
                onAdd = { addWord() },
                onRemove = { removeWord(it) },
                onEdit = { edit = DictionaryEditState(it, it) },
                onEditInputChange = { edit = edit?.copy(input = it, error = null) },
                onEditConfirm = { editWord() },
                onEditCancel = { if (!busy) edit = null },
                onBack = { finish() },
            )
        }
        loadWords()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_INPUT, input)
        edit?.let {
            outState.putString(STATE_EDIT_ORIGINAL, it.original)
            outState.putString(STATE_EDIT_INPUT, it.input)
        }
        super.onSaveInstanceState(outState)
    }

    private fun loadWords() {
        busy = true
        status = "Chargement…"
        statusIsError = false
        executor.execute {
            val result = runCatching { currentEngine().personalDictionaryWords() }
            mainHandler.post {
                if (destroyed) return@post
                result
                    .onSuccess { loadedWords ->
                        renderWords(loadedWords)
                        busy = false
                    }.onFailure { showError(it) }
            }
        }
    }

    private fun addWord() {
        val word = input.trim()
        wordValidationError(word)?.let { error ->
            statusIsError = true
            status = error
            return
        }

        busy = true
        statusIsError = false
        status = "Ajout en cours…"
        executor.execute {
            val result =
                runCatching {
                    val currentEngine = currentEngine()
                    val added = currentEngine.addPersonalDictionaryWord(word)
                    added to currentEngine.personalDictionaryWords()
                }
            mainHandler.post {
                if (destroyed) return@post
                result
                    .onSuccess { (added, updatedWords) ->
                        input = ""
                        renderWords(updatedWords)
                        busy = false
                        status = if (added) "Mot ajouté." else DUPLICATE_MESSAGE
                        statusIsError = !added
                    }.onFailure { showError(it) }
            }
        }
    }

    private fun editWord() {
        if (busy) return
        val draft = edit ?: return
        val replacement = draft.input.trim()
        wordValidationError(replacement)?.let { error ->
            edit = draft.copy(error = error)
            return
        }

        busy = true
        edit = draft.copy(error = null)
        executor.execute {
            val result =
                runCatching {
                    val currentEngine = currentEngine()
                    val outcome = currentEngine.replacePersonalDictionaryWord(draft.original, replacement)
                    outcome to currentEngine.personalDictionaryWords()
                }
            mainHandler.post {
                if (destroyed) return@post
                busy = false
                result
                    .onSuccess { (outcome, updatedWords) ->
                        renderWords(updatedWords)
                        when (outcome) {
                            PersonalDictionaryEditResult.REPLACED -> {
                                edit = null
                                status = "Mot modifié."
                            }
                            PersonalDictionaryEditResult.UNCHANGED -> {
                                edit = null
                                status = "Mot inchangé."
                            }
                            PersonalDictionaryEditResult.DUPLICATE -> {
                                edit = draft.copy(error = DUPLICATE_MESSAGE)
                            }
                            PersonalDictionaryEditResult.MISSING -> {
                                edit = null
                                status = "Le mot d’origine n’est plus dans le dictionnaire."
                                statusIsError = true
                            }
                        }
                    }.onFailure {
                        edit = draft.copy(error = "Impossible de modifier ce mot. Réessayez.")
                    }
            }
        }
    }

    private fun wordValidationError(word: String): String? =
        when {
            word.isEmpty() -> "Saisissez un mot."
            word.length > 64 -> "Le mot ne doit pas dépasser 64 caractères."
            word.any(Char::isWhitespace) -> "Saisissez un seul mot à la fois."
            else -> null
        }

    private fun removeWord(word: String) {
        busy = true
        statusIsError = false
        status = "Suppression en cours…"
        executor.execute {
            val result =
                runCatching {
                    val currentEngine = currentEngine()
                    currentEngine.removePersonalDictionaryWord(word)
                    currentEngine.personalDictionaryWords()
                }
            mainHandler.post {
                if (destroyed) return@post
                result
                    .onSuccess { updatedWords ->
                        renderWords(updatedWords)
                        busy = false
                        status = "Mot supprimé."
                    }.onFailure { showError(it) }
            }
        }
    }

    private fun renderWords(updatedWords: List<String>) {
        words = updatedWords
        statusIsError = false
        status =
            if (updatedWords.isEmpty()) {
                "Aucun mot enregistré."
            } else {
                resources.getQuantityString(
                    R.plurals.personal_dictionary_word_count,
                    updatedWords.size,
                    updatedWords.size,
                )
            }
    }

    private fun currentEngine(): GrammalecteQuickJsEngine =
        engine
            ?: GrammalecteQuickJsEngine(applicationContext).also {
                engine = it
            }

    private fun showError(error: Throwable) {
        statusIsError = true
        status = "Erreur : " + (error.message ?: error.javaClass.simpleName)
        busy = false
    }

    override fun onDestroy() {
        destroyed = true
        executor.execute {
            engine?.close()
            engine = null
        }
        executor.shutdown()
        super.onDestroy()
    }

    private companion object {
        const val STATE_INPUT = "personal_dictionary_input"
        const val STATE_EDIT_ORIGINAL = "personal_dictionary_edit_original"
        const val STATE_EDIT_INPUT = "personal_dictionary_edit_input"
        const val DUPLICATE_MESSAGE = "Ce mot est déjà dans le dictionnaire."
    }
}
