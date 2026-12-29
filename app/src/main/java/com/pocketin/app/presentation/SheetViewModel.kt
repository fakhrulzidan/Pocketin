package com.pocketin.app.presentation

import com.pocketin.app.feature.transactions.TransactionDraftEditor
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountFormViewModel
import com.pocketin.app.core.ui.state.submitError
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.pocketin.app.core.domain.ledger.InputValidationException
import com.pocketin.app.core.domain.ledger.InputValidationReason
import com.pocketin.app.core.domain.ledger.TransactionEngine

import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.EntryInput
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.repository.LedgerRepository

import com.pocketin.app.core.domain.repository.LedgerConstraintException
import com.pocketin.app.R
import com.pocketin.app.core.ui.state.UiText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.*
import java.util.UUID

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
    private val repo: LedgerRepository,
    engine: TransactionEngine,
    private val accountForm: AccountFormViewModel,
    scope: CoroutineScope? = null,
    private val onCommitted: (LedgerSnapshot) -> Unit = {},
) : ViewModel() {
    private val workScope = scope ?: viewModelScope
    private val transactionEditor = TransactionDraftEditor(engine)
    private val state = MutableStateFlow(SheetUiState())
    private fun accountPanel(draft: AccountDraft) = Panel.AccountForm(draft.resumeEntry, draft.kind, draft.name, draft.opening)
    private fun Panel.AccountForm.toDraft() = AccountDraft(resumeEntry, kind, name, opening)
    private fun render(base: SheetUiState, form: com.pocketin.app.core.ui.state.FormSubmitState<AccountDraft>): SheetUiState {
        val draft = form.draft ?: return base
        if (base.panel != null && base.panel !is Panel.AccountForm) return base
        return base.copy(panel = accountPanel(draft), dirty = form.dirty, busy = form.busy,
            uncertain = form.uncertain, error = form.error)
    }
    val uiState: StateFlow<SheetUiState> = combine(state, accountForm.uiState, ::render)
        .stateIn(workScope, SharingStarted.Eagerly, render(state.value, accountForm.uiState.value))
    private val currentUi get() = render(state.value, accountForm.uiState.value)
    private var initial: Panel? = null
    private var action = UUID.randomUUID()


    fun open(next: Panel?) {
        if (currentUi.busy || currentUi.uncertain) return
        if (next is Panel.AccountForm) accountForm.open(next.toDraft()) else accountForm.close()
        initial = next
        state.value = SheetUiState(panel = next)
        action = UUID.randomUUID()
    }

    fun change(next: Panel) {
        if (state.value.busy || state.value.uncertain) return
        if (next is Panel.AccountForm) {
            accountForm.change(next.toDraft())
            return
        }
        action = UUID.randomUUID()
        state.value = state.value.copy(panel = next, dirty = next != initial, error = null)
    }

    fun editor(data: com.pocketin.app.core.domain.model.LedgerSnapshot, row: Entry? = null) {
        if (data.accounts.isEmpty()) { open(Panel.AccountForm(true)); return }
        open(transactionEditor.open(data, row))
    }

    fun requiresInclusion(snapshot: com.pocketin.app.core.domain.model.LedgerSnapshot, draft: Panel.Editor) = transactionEditor.requiresInclusion(snapshot, draft)

    fun changeTime(snapshot: com.pocketin.app.core.domain.model.LedgerSnapshot, draft: Panel.Editor, local: LocalDateTime) {
        change(transactionEditor.changeTime(snapshot, draft, local))
    }

    fun close() {
        val id = (state.value.panel as? Panel.Editor)?.id
        open(id?.let(Panel::Detail))
    }

    fun save() {
        val draft = currentUi.panel ?: return
        if (draft is Panel.AccountForm) {
            accountForm.save { saved, _, committed ->
                onCommitted(committed)
                if (saved.resumeEntry) editor(committed)
                else {
                    open(null)
                    state.value = state.value.copy(message = UiText.Resource(R.string.account_saved))
                }
            }
            return
        }
        if (state.value.uncertain) { checkResult(draft); return }
        val token = action
        mutate {
            when (draft) {
                is Panel.Editor -> {
                    val account = draft.account ?: throw InputValidationException(InputValidationReason.ACCOUNT_REQUIRED)
                    val category = draft.category ?: throw InputValidationException(InputValidationReason.CATEGORY_REQUIRED)
                    val input = EntryInput(account, category, draft.direction, draft.amount,
                        draft.note, draft.local, draft.zone, draft.inclusion)
                    repo.saveEntry(token, draft.id, input)
                }
                is Panel.Detail -> repo.deleteEntry(token, draft.id)
                else -> error("Aksi tidak tersedia")
            }
        }
    }

    private fun mutate(write: suspend () -> Long) {
        if (state.value.busy || state.value.uncertain) return
        state.value = state.value.copy(busy = true)
        val draft = state.value.panel
        workScope.launch {
            try {
                val id = write()
                state.value = state.value.copy(uncertain = true)
                finish(draft, id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val message = submitError(e) ?: run {
                    state.value = state.value.copy(uncertain = true)
                    UiText.Resource(R.string.error_check_save)
                }
                state.value = state.value.copy(error = message)
            } finally { state.value = state.value.copy(busy = false) }
        }
    }

    private fun checkResult(draft: Panel) {
        if (state.value.busy) return
        state.value = state.value.copy(busy = true)
        workScope.launch {
            try {
                val result = repo.result(action)
                if (result != null) finish(draft, result.resultId)
                else state.value = state.value.copy(uncertain = false, error = UiText.Resource(R.string.error_save_failed))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                state.value = state.value.copy(error = UiText.Resource(R.string.error_save_unknown))
            } finally { state.value = state.value.copy(busy = false) }
        }
    }

    private suspend fun finish(draft: Panel?, id: Long) {
        onCommitted(repo.snapshot())
        state.value = state.value.copy(uncertain = false, busy = false)
        open(null)
        if (draft is Panel.Editor) {
            state.value = state.value.copy(message = UiText.Resource(R.string.entry_saved, draft.local.toLocalDate().toString()), savedEntry = id)
        } else state.value = state.value.copy(message = if (draft is Panel.Detail) UiText.Resource(R.string.entry_deleted) else UiText.Resource(R.string.account_saved))
    }
}
