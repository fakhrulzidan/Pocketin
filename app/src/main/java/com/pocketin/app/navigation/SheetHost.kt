package com.pocketin.app.navigation

import androidx.compose.runtime.Composable
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.component.SheetStatus
import com.pocketin.app.feature.accounts.AccountDetailSheet
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountFormSheet
import com.pocketin.app.feature.transactions.detail.TransactionDetailSheet
import com.pocketin.app.feature.transactions.form.TransactionFormSheet
import java.time.LocalDateTime

@Composable
internal fun SheetHost(
    state: SheetUiState,
    ledger: LedgerSnapshot,
    money: (Long) -> String,
    hidden: Boolean,
    onViewAccountEntries: (Long) -> Unit,
    onOpenAccountEditor: (AccountDraft) -> Unit,
    onManageCategories: () -> Unit,
    onClose: () -> Unit,
    onChange: (Panel) -> Unit,
    onEdit: (Entry) -> Unit,
    onSave: () -> Unit,
    requiresInclusion: (Panel.Editor) -> Boolean,
    onTimeChange: (Panel.Editor, LocalDateTime) -> Unit,
) {
    val status = SheetStatus(state.dirty, state.busy, state.uncertain, state.error)
    when (val panel = state.panel) {
        is Panel.AccountForm -> AccountFormSheet(
            panel.draft, ledger.accounts.firstOrNull { it.id == panel.draft.accountId },
            ledger.projection.balances[panel.draft.accountId], status, hidden,
            onChange = { onChange(Panel.AccountForm(it)) }, onClose = onClose, onSave = onSave,
        )
        is Panel.AccountDetail -> AccountDetailSheet(
            ledger.accounts.firstOrNull { it.id == panel.id }, ledger.projection.balances[panel.id],
            money, status, onClose, onViewAccountEntries, onOpenAccountEditor,
        )
        is Panel.Editor -> TransactionFormSheet(
            ledger, panel.draft, status, hidden, money, requiresInclusion(panel),
            onChange = { onChange(Panel.Editor(it)) }, onTimeChange = { onTimeChange(panel, it) },
            onManageCategories = onManageCategories, onClose = onClose, onSave = onSave,
        )
        is Panel.Detail -> TransactionDetailSheet(
            ledger.entries.firstOrNull { it.id == panel.id }, status, hidden, money, onClose, onEdit, onSave,
        )
        null -> Unit
    }
}
