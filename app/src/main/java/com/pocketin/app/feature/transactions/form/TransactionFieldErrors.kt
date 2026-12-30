package com.pocketin.app.feature.transactions.form

import com.pocketin.app.R
import com.pocketin.app.core.domain.ledger.InputValidator
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.feature.transactions.TransactionDraft

internal data class TransactionFieldErrors(
    val amount: Int? = null,
    val account: Int? = null,
    val category: Int? = null,
    val note: Int? = null,
    val time: Int? = null,
    val inclusion: Int? = null,
) {
    val any get() = amount != null || account != null || category != null || note != null ||
        time != null || inclusion != null

    // Repository validation still runs inside the atomic save. Errors it
    // discovers there use the same inline slots.
    fun withSubmitError(error: UiText?): TransactionFieldErrors? = when ((error as? UiText.Resource)?.id) {
        R.string.error_amount_format, R.string.error_amount_range -> copy(amount = R.string.entry_amount_range)
        R.string.pick_account -> copy(account = R.string.entry_account_required)
        R.string.pick_category -> copy(category = R.string.entry_category_required)
        R.string.error_future_time, R.string.error_invalid_time -> copy(time = (error as UiText.Resource).id)
        R.string.error_inclusion_required -> copy(inclusion = R.string.entry_inclusion_required)
        else -> null
    }
}

internal fun validateTransactionFields(
    ledger: LedgerSnapshot,
    draft: TransactionDraft,
    requiresInclusion: Boolean,
): TransactionFieldErrors {
    val amountError = if (draft.amount.isBlank()) R.string.entry_amount_required else try {
        InputValidator.amount(draft.amount)
        null
    } catch (_: IllegalArgumentException) {
        R.string.entry_amount_range
    }
    val note = draft.note.trim()
    return TransactionFieldErrors(
        amount = amountError,
        account = R.string.entry_account_required.takeIf { ledger.accounts.none { it.id == draft.account } },
        category = R.string.entry_category_required.takeIf {
            ledger.categories.none { it.id == draft.category && it.direction == draft.direction }
        },
        note = R.string.entry_note_length.takeIf { note.codePointCount(0, note.length) > 250 },
        inclusion = R.string.entry_inclusion_required.takeIf {
            requiresInclusion && (draft.inclusion == null || draft.inclusion == Inclusion.AFTER_REFERENCE)
        },
    )
}
