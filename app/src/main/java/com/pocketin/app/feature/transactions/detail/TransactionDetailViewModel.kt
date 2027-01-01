package com.pocketin.app.feature.transactions.detail

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.repository.LedgerReader
import com.pocketin.app.core.domain.repository.OperationLookup
import com.pocketin.app.core.domain.repository.TransactionRepository
import com.pocketin.app.core.ui.state.FormSubmitViewModel
import java.util.UUID
import java.io.Serializable
import kotlinx.coroutines.CoroutineScope

data class DeleteDraft(val id: Long) : Serializable

class TransactionDetailViewModel(
    handle: SavedStateHandle,
    private val transactions: TransactionRepository,
    reader: LedgerReader,
    lookup: OperationLookup,
    scope: CoroutineScope? = null,
) : FormSubmitViewModel<DeleteDraft>(handle, reader, lookup, scope) {
    override suspend fun write(action: UUID, draft: DeleteDraft) =
        transactions.deleteEntry(action, draft.id)
}
