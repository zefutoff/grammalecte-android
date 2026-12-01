package fr.zefut.grammalecte

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

internal data class DictionaryEditState(
    val original: String,
    val input: String,
    val error: String? = null,
)

@Composable
internal fun PersonalDictionaryScreen(
    input: String,
    words: List<String>,
    status: String,
    statusIsError: Boolean,
    busy: Boolean,
    edit: DictionaryEditState?,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onEdit: (String) -> Unit,
    onEditInputChange: (String) -> Unit,
    onEditConfirm: () -> Unit,
    onEditCancel: () -> Unit,
    onBack: () -> Unit,
) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkPalette else lightPalette) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .testTag("personal-dictionary"),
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
                item {
                    OutlinedTextField(
                        value = input,
                        onValueChange = onInputChange,
                        enabled = !busy,
                        singleLine = true,
                        label = { Text("Mot à ajouter") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                        modifier = Modifier.fillMaxWidth().testTag("dictionary-input"),
                    )
                }
                item {
                    Button(
                        onClick = onAdd,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text("Ajouter") }
                }
                item {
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
                items(words, key = { it }) { word ->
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
                                    onClick = { onEdit(word) },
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
                                            .semantics { contentDescription = "Supprimer $word" },
                                ) { Text("Supprimer") }
                            }
                        }
                    }
                }
            }
        }

        if (edit != null) {
            DictionaryEditDialog(
                edit = edit,
                busy = busy,
                onInputChange = onEditInputChange,
                onConfirm = onEditConfirm,
                onCancel = onEditCancel,
            )
        }
    }
}

@Composable
private fun DictionaryEditDialog(
    edit: DictionaryEditState,
    busy: Boolean,
    onInputChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onCancel() },
        title = { Text("Modifier le mot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = edit.input,
                    onValueChange = onInputChange,
                    enabled = !busy,
                    singleLine = true,
                    isError = edit.error != null,
                    label = { Text("Mot corrigé") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                    modifier = Modifier.fillMaxWidth().testTag("dictionary-edit-input"),
                )
                edit.error?.let { error ->
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier =
                            Modifier
                                .semantics { liveRegion = LiveRegionMode.Polite }
                                .testTag("dictionary-edit-error"),
                    )
                }
                if (busy) {
                    Text("Enregistrement…")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !busy) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !busy) {
                Text("Annuler")
            }
        },
    )
}
