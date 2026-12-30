package com.pocketin.app.feature.accounts

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.ui.component.*

@Composable
internal fun AccountFormSheet(
    draft: AccountDraft,
    account: Account?,
    balance: Long?,
    status: SheetStatus,
    hidden: Boolean,
    onChange: (AccountDraft) -> Unit,
    onClose: () -> Unit,
    onSave: () -> Unit,
) {
    val correction = draft.edit == AccountEdit.CORRECT_OPENING
    var canSeeAmount by rememberAmountReveal(hidden)
    val title = when (draft.edit) {
        AccountEdit.RENAME -> R.string.rename_account
        AccountEdit.CORRECT_OPENING -> R.string.correct_opening
        null -> R.string.create_account
    }
    FeatureSheet(stringResource(title), status, onClose, highlight = correction) {
        if (draft.edit == null) AccountForm(draft, onChange)
        else if (account != null && balance != null) {
            AccountEditForm(draft, account, balance, canSeeAmount, { canSeeAmount = true }, onChange)
        }
        SheetSaveError(status.error)
        SheetSaveButton(status, onSave, label = if (draft.edit == null) R.string.save else R.string.save_changes,
            enabled = !correction || canSeeAmount, fullWidth = correction)
    }
}

@Composable
internal fun AccountDetailSheet(
    account: Account?,
    balance: Long?,
    money: (Long) -> String,
    status: SheetStatus,
    onClose: () -> Unit,
    onViewEntries: (Long) -> Unit,
    onOpenEditor: (AccountDraft) -> Unit,
) {
    FeatureSheet(account?.name ?: stringResource(R.string.account_detail), status, onClose) {
        if (account != null && balance != null) {
            AccountDetail(
                account, balance, money,
                onViewTransactions = { onViewEntries(account.id) },
                onRename = { onOpenEditor(AccountDraft(false, name = account.name,
                    accountId = account.id, edit = AccountEdit.RENAME)) },
                onAdjustOpening = { onOpenEditor(AccountDraft(false,
                    accountId = account.id, edit = AccountEdit.CORRECT_OPENING)) },
            )
        }
    }
}
