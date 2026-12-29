package com.pocketin.app.navigation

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
        title = { Text("Buang perubahan?") },
        confirmButton = {
            TextButton(onClick = { onDismissDiscard(); onDiscard() }) {
                Text("Buang perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissDiscard) {
                Text("Lanjut mengisi")
            }
        }
    )

    if (showDelete) AlertDialog(
        onDismissRequest = onDismissDelete,
        title = { Text("Hapus transaksi ini?") },
        text = { Text("Saldo dan arus kas akan dihitung kembali.") },
        confirmButton = {
            TextButton(onClick = { onDismissDelete(); onDelete() }) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissDelete) {
                Text("Batal")
            }
        }
    )
}
