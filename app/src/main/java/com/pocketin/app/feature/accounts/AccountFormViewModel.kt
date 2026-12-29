package com.pocketin.app.feature.accounts

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.repository.AccountRepository
import com.pocketin.app.core.domain.repository.LedgerReader
import com.pocketin.app.core.domain.repository.OperationLookup
import com.pocketin.app.core.ui.state.FormSubmitViewModel
import java.io.Serializable
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CoroutineScope

data class AccountDraft(
    val resumeEntry: Boolean,
    val kind: AccountKind? = null,
    val name: String = "",
    val opening: String = "",
) : Serializable

class AccountFormViewModel(
    handle: SavedStateHandle,
    private val accounts: AccountRepository,
    reader: LedgerReader,
    lookup: OperationLookup,
    scope: CoroutineScope? = null,
) : FormSubmitViewModel<AccountDraft>(handle, reader, lookup, scope) {
    override suspend fun write(action: UUID, draft: AccountDraft): Long {
        val kind = requireNotNull(draft.kind) { "Pilih jenis rekening" }
        require(draft.name.isNotBlank()) { "Isi nama rekening" }
        return accounts.createAccount(action, kind, draft.name, draft.opening, ZoneId.systemDefault())
    }
}
