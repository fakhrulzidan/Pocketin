package com.pocketin.app

import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.feature.transactions.TransactionDraft
import com.pocketin.app.feature.transactions.form.TransactionFieldErrors
import com.pocketin.app.feature.transactions.form.validateTransactionFields
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Assert.*
import org.junit.Test

class TransactionFieldErrorsTest {
    private val account = Account(1, AccountKind.CASH, "Tunai", "tunai", 100, 0, "UTC", 0)
    private val category = Category(2, Direction.EXPENSE, "Makan", "makan", "utensils")
    private val ledger = LedgerSnapshot(listOf(account), listOf(category), emptyList(),
        Projection(mapOf(1L to 100L), 100, emptyMap()))
    private val draft = TransactionDraft(null, 1, 2, Direction.EXPENSE, "1", "",
        LocalDateTime.of(2026, 12, 25, 10, 0), ZoneOffset.UTC, null)

    @Test fun invalidFieldsAreReportedTogether() {
        val errors = validateTransactionFields(ledger, draft.copy(
            amount = "", account = 99, direction = Direction.INCOME, note = "😀".repeat(251),
        ), requiresInclusion = true)
        assertEquals(R.string.entry_amount_required, errors.amount)
        assertEquals(R.string.entry_account_required, errors.account)
        assertEquals(R.string.entry_category_required, errors.category)
        assertEquals(R.string.entry_note_length, errors.note)
        assertEquals(R.string.entry_inclusion_required, errors.inclusion)
    }

    @Test fun validBoundariesAndRequiredInclusionFollowLedgerRules() {
        val boundary = draft.copy(amount = "999999999999", note = " ${"😀".repeat(250)} ",
            inclusion = Inclusion.NOT_INCLUDED)
        assertFalse(validateTransactionFields(ledger, boundary, requiresInclusion = true).any)
        assertEquals(R.string.entry_amount_range,
            validateTransactionFields(ledger, boundary.copy(amount = "0"), requiresInclusion = false).amount)
        assertEquals(R.string.entry_inclusion_required,
            validateTransactionFields(ledger, boundary.copy(inclusion = Inclusion.AFTER_REFERENCE), true).inclusion)
    }

    @Test fun unknownSaveOutcomeStaysGlobalAndTimeErrorIsInline() {
        val fields = TransactionFieldErrors()
        assertNull(fields.withSubmitError(UiText.Resource(R.string.error_check_save)))
        assertEquals(R.string.error_future_time, fields.withSubmitError(UiText.Resource(R.string.error_future_time))?.time)
    }
}
