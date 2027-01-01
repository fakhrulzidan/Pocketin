package com.pocketin.app.feature.transactions.detail

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.component.DeleteConfirmation
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.ui.component.*

@Composable
internal fun TransactionDetailSheet(
    entry: Entry?,
    status: SheetStatus,
    hidden: Boolean,
    money: (Long) -> String,
    onClose: () -> Unit,
    onEdit: (Entry) -> Unit,
    onDelete: () -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    FeatureSheet(
        title = entry?.let { it.note ?: it.categoryName } ?: stringResource(R.string.entry_detail),
        status = status,
        onClose = onClose,
        onCancelPrompt = if (confirmDelete) ({ confirmDelete = false }) else null,
        prompt = if (confirmDelete) ({
            DeleteConfirmation(
                title = stringResource(R.string.delete_confirm),
                message = stringResource(R.string.delete_hint),
                actionLabel = stringResource(R.string.delete_entry),
                onCancel = { confirmDelete = false },
                onConfirm = { confirmDelete = false; onDelete() },
            )
        }) else null,
    ) {
        entry?.let {
            TransactionDetail(it, money, !status.busy, { onEdit(it) }, { confirmDelete = true }, hidden)
        }
        SheetSaveError(status.error)
        if (status.uncertain) SheetSaveButton(status, onDelete)
    }
}
