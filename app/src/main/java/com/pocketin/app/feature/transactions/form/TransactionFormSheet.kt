package com.pocketin.app.feature.transactions.form

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.component.*
import com.pocketin.app.feature.transactions.TransactionDraft
import com.pocketin.app.feature.transactions.TransactionForm
import java.time.LocalDateTime

@Composable
internal fun TransactionFormSheet(
    ledger: LedgerSnapshot,
    draft: TransactionDraft,
    status: SheetStatus,
    hidden: Boolean,
    money: (Long) -> String,
    requiresInclusion: Boolean,
    onChange: (TransactionDraft) -> Unit,
    onTimeChange: (LocalDateTime) -> Unit,
    onManageCategories: () -> Unit,
    onClose: () -> Unit,
    onSave: () -> Unit,
) {
    var canSeeAmount by rememberAmountReveal(hidden)
    var attemptedSave by rememberSaveable { mutableStateOf(false) }
    val fields = if (attemptedSave) validateTransactionFields(ledger, draft, requiresInclusion)
    else TransactionFieldErrors()
    val inlineSubmitError = if (status.uncertain) null else fields.withSubmitError(status.error)
    val visibleErrors = inlineSubmitError ?: fields
    val missingCategory = ledger.categories.none { it.direction == draft.direction }
    FeatureSheet(
        stringResource(if (draft.id == null) R.string.record_entry else R.string.edit_entry),
        status, onClose, highlight = missingCategory,
    ) {
        if (missingCategory) {
            MissingCategoryCard(draft.direction, !status.busy && !status.uncertain, onManageCategories)
        } else {
            TransactionForm(ledger, draft, requiresInclusion, onChange, onTimeChange, money,
                canSeeAmount = draft.id == null || canSeeAmount, onReveal = { canSeeAmount = true },
                errors = visibleErrors)
        }
        if (inlineSubmitError == null) SheetSaveError(status.error)
        if (!missingCategory || status.uncertain) {
            SheetSaveButton(status, onSave = {
                if (status.uncertain) onSave()
                else {
                    attemptedSave = true
                    if (!validateTransactionFields(ledger, draft, requiresInclusion).any) onSave()
                }
            })
        }
    }
}
