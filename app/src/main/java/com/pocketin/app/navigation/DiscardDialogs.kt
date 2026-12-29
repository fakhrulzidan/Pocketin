package com.pocketin.app.navigation

import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
internal fun SheetDialogs(
    showDiscard: Boolean, showDelete: Boolean,
    onDismissDiscard: () -> Unit, onDiscard: () -> Unit,
    onDismissDelete: () -> Unit, onDelete: () -> Unit,
) {
    if (showDiscard) AlertDialog(
        onDismissRequest = onDismissDiscard,
        title = { Text(stringResource(R.string.discard_title)) },
        confirmButton = {
            TextButton(onClick = { onDismissDiscard(); onDiscard() }) {
                Text(stringResource(R.string.discard_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissDiscard) {
                Text(stringResource(R.string.discard_dismiss))
            }
        }
    )

    if (showDelete) AlertDialog(
        onDismissRequest = onDismissDelete,
        title = { Text(stringResource(R.string.delete_confirm)) },
        text = { Text(stringResource(R.string.delete_hint)) },
        confirmButton = {
            TextButton(onClick = { onDismissDelete(); onDelete() }) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissDelete) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
