package fr.zefut.grammalecte

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

internal data class DictionaryAddState(
    val input: String = "",
    val error: String? = null,
)

internal data class DictionaryEditState(
    val original: String,
    val input: String,
    val error: String? = null,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PersonalDictionaryScreen(
    query: String,
    words: List<String>?,
    status: String,
    statusIsError: Boolean,
    busy: Boolean,
    add: DictionaryAddState?,
    edit: DictionaryEditState?,
    onQueryChange: (String) -> Unit,
    onAdd: () -> Unit,
    onAddInputChange: (String) -> Unit,
    onAddConfirm: () -> Unit,
    onAddCancel: () -> Unit,
    onRemove: (String) -> Unit,
    onEdit: (String) -> Unit,
    onEditInputChange: (String) -> Unit,
    onEditConfirm: () -> Unit,
    onEditCancel: () -> Unit,
    onBack: () -> Unit,
) {
    val filteredWords =
        remember(words, query) {
            words.orEmpty().filter { it.contains(query, ignoreCase = true) }
        }
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    LaunchedEffect(query) {
        // Keep the search header visible and restart the filtered list at its beginning.
        if (listState.firstVisibleItemIndex >= SEARCH_HEADER_INDEX) {
            listState.scrollToItem(SEARCH_HEADER_INDEX)
        }
    }

    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkPalette else lightPalette) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .testTag("personal-dictionary"),
                state = listState,
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Retour",
                            )
                        }
                        Text(
                            "Dictionnaire personnel",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .semantics { heading() }
                                    .testTag("dictionary-heading"),
                        )
                    }
                }
                item {
                    Text(
                        "Ajoutez les mots que Grammalecte doit considérer comme corrects. " +
                            "Ils sont utilisés par tous les modes de correction.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                stickyHeader {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                label = { Text("Rechercher un mot") },
                                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { onQueryChange("") }) {
                                            Icon(Icons.Outlined.Clear, contentDescription = "Effacer la recherche")
                                        }
                                    }
                                },
                                keyboardOptions =
                                    KeyboardOptions(
                                        capitalization = KeyboardCapitalization.None,
                                        imeAction = ImeAction.Done,
                                    ),
                                modifier = Modifier.weight(1f).testTag("dictionary-search"),
                            )
                            FloatingActionButton(
                                onClick = {
                                    if (!busy) {
                                        focusManager.clearFocus()
                                        onAdd()
                                    }
                                },
                                containerColor =
                                    if (busy) {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                contentColor =
                                    if (busy) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                modifier =
                                    Modifier
                                        .semantics { if (busy) disabled() }
                                        .testTag("dictionary-add"),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Ajouter un mot")
                            }
                        }
                        if (words != null) {
                            Text(
                                if (query.isNotEmpty()) {
                                    "Résultats : ${filteredWords.size} sur ${words.size}"
                                } else if (words.isEmpty()) {
                                    "Aucun mot enregistré."
                                } else {
                                    pluralStringResource(
                                        R.plurals.personal_dictionary_word_count,
                                        words.size,
                                        words.size,
                                    )
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier =
                                    Modifier
                                        .semantics { liveRegion = LiveRegionMode.Polite }
                                        .testTag("dictionary-count"),
                            )
                        }
                        if (status.isNotEmpty()) {
                            Text(
                                status,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (statusIsError) FontWeight.Medium else FontWeight.Normal,
                                color =
                                    if (statusIsError) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color =
                                                if (statusIsError) {
                                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                                } else {
                                                    MaterialTheme.colorScheme.background
                                                },
                                            shape = RoundedCornerShape(12.dp),
                                        ).padding(
                                            horizontal = if (statusIsError) 12.dp else 0.dp,
                                            vertical = if (statusIsError) 10.dp else 0.dp,
                                        ).semantics { liveRegion = LiveRegionMode.Polite }
                                        .testTag("dictionary-status"),
                            )
                        }
                    }
                }
                if (words != null && words.isEmpty() && query.isNotEmpty()) {
                    item {
                        Text("Aucun mot enregistré.", modifier = Modifier.testTag("dictionary-empty"))
                    }
                } else if (words != null && words.isNotEmpty() && filteredWords.isEmpty()) {
                    item {
                        Text(
                            "Aucun mot ne correspond à la recherche.",
                            modifier = Modifier.testTag("dictionary-no-results"),
                        )
                    }
                }
                items(filteredWords, key = { it }) { word ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                word,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        onEdit(word)
                                    },
                                    enabled = !busy,
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Modifier $word" }
                                            .testTag("dictionary-edit-$word"),
                                ) { Text("Modifier") }
                                OutlinedButton(
                                    onClick = { onRemove(word) },
                                    enabled = !busy,
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Supprimer $word" }
                                            .testTag("dictionary-remove-$word"),
                                ) { Text("Supprimer") }
                            }
                        }
                    }
                }
            }
        }

        if (add != null) {
            DictionaryWordDialog(
                title = "Ajouter un mot",
                label = "Mot à ajouter",
                confirmLabel = "Ajouter",
                tagPrefix = "dictionary-add",
                input = add.input,
                error = add.error,
                busy = busy,
                onInputChange = onAddInputChange,
                onConfirm = onAddConfirm,
                onCancel = onAddCancel,
            )
        } else if (edit != null) {
            DictionaryWordDialog(
                title = "Modifier le mot",
                label = "Mot corrigé",
                confirmLabel = "Enregistrer",
                tagPrefix = "dictionary-edit",
                input = edit.input,
                error = edit.error,
                busy = busy,
                onInputChange = onEditInputChange,
                onConfirm = onEditConfirm,
                onCancel = onEditCancel,
            )
        }
    }
}

@Composable
private fun DictionaryWordDialog(
    title: String,
    label: String,
    confirmLabel: String,
    tagPrefix: String,
    input: String,
    error: String?,
    busy: Boolean,
    onInputChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onCancel() },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    enabled = !busy,
                    singleLine = true,
                    isError = error != null,
                    label = { Text(label) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                    modifier = Modifier.fillMaxWidth().testTag("$tagPrefix-input"),
                )
                error?.let { message ->
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier =
                            Modifier
                                .semantics { liveRegion = LiveRegionMode.Polite }
                                .testTag("$tagPrefix-error"),
                    )
                }
                if (busy) {
                    Text("Enregistrement…")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !busy) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !busy) {
                Text("Annuler")
            }
        },
    )
}

private const val SEARCH_HEADER_INDEX = 2
