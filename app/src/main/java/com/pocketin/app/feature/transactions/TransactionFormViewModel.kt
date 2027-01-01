package com.pocketin.app.feature.transactions

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.ledger.InputValidationException
import com.pocketin.app.core.domain.ledger.InputValidationReason
import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.*
import com.pocketin.app.core.ui.state.FormSubmitViewModel
import java.io.Serializable
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CoroutineScope

data class TransactionDraft(
    val id: Long?,
    val account: Long?,
    val category: Long?,
    val direction: Direction,
    val amount: String,
    val note: String,
    val local: LocalDateTime,
    val zone: ZoneId,
    val inclusion: Inclusion?,
) : Serializable

class TransactionFormViewModel(
    handle: SavedStateHandle,
    private val transactions: TransactionRepository,
    reader: LedgerReader,
    lookup: OperationLookup,
    engine: TransactionEngine,
    scope: CoroutineScope? = null,
) : FormSubmitViewModel<TransactionDraft>(handle, reader, lookup, scope) {
    private val editor = TransactionDraftEditor(engine)

    fun open(snapshot: LedgerSnapshot, row: Entry?, initialDirection: Direction? = null) {
        val draft = editor.open(snapshot, row)
        open(if (row == null && initialDirection != null) draft.copy(direction = initialDirection) else draft)
    }

    fun requiresInclusion(snapshot: LedgerSnapshot, draft: TransactionDraft) =
        editor.requiresInclusion(snapshot, draft)

    fun changeTime(snapshot: LedgerSnapshot, draft: TransactionDraft, time: LocalDateTime) {
        change(editor.changeTime(snapshot, draft, time))
    }

    override fun fitsSavedState(draft: TransactionDraft) = fitsSavedText(draft.amount, draft.note)

    override suspend fun write(action: UUID, draft: TransactionDraft): Long {
        val input = EntryInput(
            draft.account ?: throw InputValidationException(InputValidationReason.ACCOUNT_REQUIRED),
            draft.category ?: throw InputValidationException(InputValidationReason.CATEGORY_REQUIRED),
            draft.direction, draft.amount, draft.note, draft.local, draft.zone, draft.inclusion
        )
        return transactions.saveEntry(action, draft.id, input)
    }
}
