package com.pocketin.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.state.FormSubmitState
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountEdit
import com.pocketin.app.feature.accounts.AccountFormViewModel
import com.pocketin.app.feature.transactions.detail.DeleteDraft
import com.pocketin.app.feature.transactions.detail.TransactionDetailViewModel
import com.pocketin.app.feature.transactions.TransactionDraft
import com.pocketin.app.feature.transactions.TransactionFormViewModel
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SheetUiState(
    val panel: Panel? = null,
    val dirty: Boolean = false,
    val busy: Boolean = false,
    val uncertain: Boolean = false,
    val error: UiText? = null,
    val message: UiText? = null,
    val savedEntry: Long? = null,
)

class SheetViewModel(
    private val accountForm: AccountFormViewModel,
    private val transactionForm: TransactionFormViewModel,
    private val transactionDetail: TransactionDetailViewModel,
    scope: CoroutineScope? = null,
    private val onCommitted: (LedgerSnapshot) -> Unit = {},
) : ViewModel() {
    private val navigation = MutableStateFlow(SheetUiState())
    private val currentUi get() = render(
        navigation.value, accountForm.uiState.value, transactionForm.uiState.value, transactionDetail.uiState.value,
    )
    val uiState = combine(navigation, accountForm.uiState, transactionForm.uiState,
        transactionDetail.uiState, ::render).stateIn(scope ?: viewModelScope, SharingStarted.Eagerly, currentUi)

    private fun render(
        nav: SheetUiState,
        account: FormSubmitState<AccountDraft>,
        entry: FormSubmitState<TransactionDraft>,
        detail: FormSubmitState<DeleteDraft>,
    ): SheetUiState {
        account.draft?.let { return account.asSheet(Panel.AccountForm(it)) }
        entry.draft?.let { return entry.asSheet(Panel.Editor(it)) }
        detail.draft?.let { return detail.asSheet(Panel.Detail(it.id)) }
        return nav
    }

    private fun FormSubmitState<*>.asSheet(panel: Panel) =
        SheetUiState(panel = panel, dirty = dirty, busy = busy, uncertain = uncertain, error = error)

    private fun switchSheet(open: () -> Unit) {
        val state = currentUi
        if (state.busy || state.uncertain) return
        accountForm.close()
        transactionForm.close()
        transactionDetail.close()
        navigation.value = SheetUiState()
        open()
    }

    fun open(next: Panel?) = switchSheet {
        when (next) {
            is Panel.AccountForm -> accountForm.open(next.draft)
            is Panel.AccountDetail -> navigation.value = SheetUiState(panel = next)
            is Panel.Detail -> transactionDetail.open(DeleteDraft(next.id))
            is Panel.Editor -> transactionForm.open(next.draft)
            null -> Unit
        }
    }

    fun change(next: Panel) {
        when (next) {
            is Panel.AccountForm -> accountForm.change(next.draft)
            is Panel.Editor -> transactionForm.change(next.draft)
            else -> Unit
        }
    }

    fun editor(data: LedgerSnapshot, row: Entry? = null, initialDirection: Direction? = null) = switchSheet {
        if (data.accounts.isEmpty()) accountForm.open(AccountDraft(resumeEntry = true))
        else transactionForm.open(data, row, initialDirection)
    }

    fun revalidateCategory(data: LedgerSnapshot) {
        val draft = (currentUi.panel as? Panel.Editor)?.draft ?: return
        val categoryId = draft.category ?: return
        if (data.categories.none { it.id == categoryId && it.direction == draft.direction }) {
            transactionForm.change(draft.copy(category = null))
        }
    }

    fun requiresInclusion(data: LedgerSnapshot, draft: Panel.Editor) =
        transactionForm.requiresInclusion(data, draft.draft)

    fun changeTime(data: LedgerSnapshot, draft: Panel.Editor, time: LocalDateTime) =
        transactionForm.changeTime(data, draft.draft, time)

    fun close() {
        val next = when (val panel = currentUi.panel) {
            is Panel.Editor -> panel.draft.id?.let(Panel::Detail)
            is Panel.AccountForm -> panel.draft.accountId?.let(Panel::AccountDetail)
            else -> null
        }
        open(next)
    }

    fun save() {
        when (currentUi.panel) {
            is Panel.AccountForm -> accountForm.save { saved, _, committed ->
                onCommitted(committed)
                if (saved.resumeEntry) editor(committed)
                else {
                    val message = when (saved.edit) {
                        AccountEdit.RENAME -> R.string.account_renamed
                        AccountEdit.CORRECT_OPENING -> R.string.opening_corrected
                        null -> R.string.account_saved
                    }
                    navigation.value = SheetUiState(
                        panel = saved.accountId?.let(Panel::AccountDetail),
                        message = UiText.Resource(message),
                    )
                }
            }
            is Panel.Editor -> transactionForm.save { draft, id, committed ->
                onCommitted(committed)
                navigation.value = SheetUiState(
                    message = UiText.Resource(R.string.entry_saved, draft.local.toLocalDate().toString()),
                    savedEntry = id,
                )
            }
            is Panel.Detail -> transactionDetail.save { _, _, committed ->
                onCommitted(committed)
                navigation.value = SheetUiState(message = UiText.Resource(R.string.entry_deleted))
            }
            else -> Unit
        }
    }
}
