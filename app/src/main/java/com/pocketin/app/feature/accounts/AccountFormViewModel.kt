package com.pocketin.app.feature.accounts

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.ledger.InputValidationException
import com.pocketin.app.core.domain.ledger.InputValidationReason
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.repository.AccountRepository
import com.pocketin.app.core.domain.repository.LedgerReader
import com.pocketin.app.core.domain.repository.OperationLookup
import com.pocketin.app.core.ui.state.FormSubmitViewModel
import java.io.Serializable
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CoroutineScope

enum class AccountEdit { RENAME, CORRECT_OPENING }

data class AccountDraft(
    val resumeEntry: Boolean,
    val kind: AccountKind? = null,
    val name: String = "",
    val opening: String = "",
    val accountId: Long? = null,
    val edit: AccountEdit? = null,
) : Serializable

class AccountFormViewModel(
    handle: SavedStateHandle,
    private val accounts: AccountRepository,
    reader: LedgerReader,
    lookup: OperationLookup,
    scope: CoroutineScope? = null,
) : FormSubmitViewModel<AccountDraft>(handle, reader, lookup, scope) {
    override fun fitsSavedState(draft: AccountDraft) = fitsSavedText(draft.name, draft.opening)

    override suspend fun write(action: UUID, draft: AccountDraft): Long {
        when (draft.edit) {
            AccountEdit.RENAME -> {
                if (draft.name.isBlank()) throw InputValidationException(InputValidationReason.ACCOUNT_NAME_REQUIRED)
                return accounts.rename(action, requireNotNull(draft.accountId), draft.name)
            }

            AccountEdit.CORRECT_OPENING ->
                return accounts.correctOpening(
                    action,
                    requireNotNull(draft.accountId),
                    draft.opening
                )

            null -> Unit
        }
        val kind = draft.kind ?: throw InputValidationException(InputValidationReason.ACCOUNT_KIND_REQUIRED)
        if (draft.name.isBlank()) throw InputValidationException(InputValidationReason.ACCOUNT_NAME_REQUIRED)
        return accounts.createAccount(
            action,
            kind,
            draft.name,
            draft.opening,
            ZoneId.systemDefault()
        )
    }
}
