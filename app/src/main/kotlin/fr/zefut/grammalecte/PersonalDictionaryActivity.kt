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

    private var query by mutableStateOf("")
    private var add by mutableStateOf<DictionaryAddState?>(null)
    private var edit by mutableStateOf<DictionaryEditState?>(null)
    private var words by mutableStateOf<List<String>?>(null)
    private var status by mutableStateOf("Chargement…")
    private var statusIsError by mutableStateOf(false)
    private var busy by mutableStateOf(true)
    private var engine: GrammalecteQuickJsEngine? = null

    @Volatile
    private var destroyed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        query = savedInstanceState?.getString(STATE_QUERY).orEmpty()
        savedInstanceState?.getString(STATE_ADD_INPUT)?.let { draft ->
            add = DictionaryAddState(draft)
        }
        savedInstanceState?.getString(STATE_EDIT_ORIGINAL)?.let { original ->
            edit = DictionaryEditState(original, savedInstanceState.getString(STATE_EDIT_INPUT) ?: original)
        }
        setContent {
            PersonalDictionaryScreen(
                query = query,
                words = words,
                status = status,
                statusIsError = statusIsError,
                busy = busy,
                add = add,
                edit = edit,
                onQueryChange = { query = it },
                onAdd = { if (!busy && edit == null) add = DictionaryAddState() },
                onAddInputChange = { add = add?.copy(input = it, error = null) },
                onAddConfirm = { addWord() },
                onAddCancel = { if (!busy) add = null },
                onRemove = { removeWord(it) },
                onEdit = { if (!busy && add == null) edit = DictionaryEditState(it, it) },
                onEditInputChange = { edit = edit?.copy(input = it, error = null) },
                onEditConfirm = { editWord() },
                onEditCancel = { if (!busy) edit = null },
                onBack = { finish() },
            )
        }
        loadWords()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_QUERY, query)
        add?.let { outState.putString(STATE_ADD_INPUT, it.input) }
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
        if (busy) return
        val draft = add ?: return
        val word = draft.input.trim()
        wordValidationError(word)?.let { error ->
            add = draft.copy(error = error)
            return
        }

        busy = true
        add = draft.copy(error = null)
        executor.execute {
            val result =
                runCatching {
                    val currentEngine = currentEngine()
                    val added = currentEngine.addPersonalDictionaryWord(word)
                    added to currentEngine.personalDictionaryWords()
                }
            mainHandler.post {
                if (destroyed) return@post
                busy = false
                result
                    .onSuccess { (added, updatedWords) ->
                        renderWords(updatedWords)
                        if (added) {
                            add = null
                            status = "Mot ajouté."
                        } else {
                            add = draft.copy(error = DUPLICATE_MESSAGE)
                        }
                    }.onFailure {
                        add = draft.copy(error = "Impossible d’ajouter ce mot. Réessayez.")
                    }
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
        if (busy) return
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
        status = ""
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
        const val STATE_QUERY = "personal_dictionary_query"
        const val STATE_ADD_INPUT = "personal_dictionary_add_input"
        const val STATE_EDIT_ORIGINAL = "personal_dictionary_edit_original"
        const val STATE_EDIT_INPUT = "personal_dictionary_edit_input"
        const val DUPLICATE_MESSAGE = "Ce mot est déjà dans le dictionnaire."
    }
}
