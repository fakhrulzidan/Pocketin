package com.pocketin.app

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.Operation
import com.pocketin.app.core.domain.model.Projection
import com.pocketin.app.core.domain.repository.AccountRepository
import com.pocketin.app.core.domain.repository.LedgerReader
import com.pocketin.app.core.domain.repository.OperationLookup
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountEdit
import com.pocketin.app.feature.accounts.AccountFormViewModel
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountEditSubmitTest {
    @Test fun renameAffectsOnlyTheSelectedAccount() = withAccounts { repo, form ->
        val other = repo.accounts.getValue(1)
        form.open(AccountDraft(false, name = "Tabungan", accountId = 2, edit = AccountEdit.RENAME))
        form.save { _, id, snapshot ->
            assertEquals(2L, id)
            assertEquals("Tabungan", snapshot.accounts.single { it.id == 2L }.name)
        }
        assertEquals(other, repo.accounts.getValue(1))
        assertEquals("Tabungan", repo.accounts.getValue(2).name)
        assertEquals(1, repo.writes.size)
    }

    @Test fun openingCorrectionChecksTheOriginalCommitBeforeRetrying() = withAccounts { repo, form ->
        val other = repo.accounts.getValue(1)
        repo.failSnapshotOnce = true
        form.open(AccountDraft(false, opening = "450", accountId = 2, edit = AccountEdit.CORRECT_OPENING))
        form.save { _, _, _ -> error("A failed snapshot must leave an uncertain result") }
        assertTrue(form.uiState.value.uncertain)

        var completed = false
        form.save { _, id, snapshot ->
            assertEquals(2L, id)
            assertEquals(450L, snapshot.accounts.single { it.id == 2L }.opening)
            completed = true
        }

        assertTrue(completed)
        assertEquals(other, repo.accounts.getValue(1))
        assertEquals(450L, repo.accounts.getValue(2).opening)
        assertEquals(listOf(repo.writes.single()), repo.lookups)
    }

    private fun withAccounts(test: (FakeAccounts, AccountFormViewModel) -> Unit) {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        try {
            val repo = FakeAccounts()
            test(repo, AccountFormViewModel(SavedStateHandle(), repo, repo, repo, scope))
        } finally {
            scope.cancel()
        }
    }

    private class FakeAccounts : AccountRepository, LedgerReader, OperationLookup {
        val accounts = mutableMapOf(
            1L to Account(1, AccountKind.CASH, "Tunai", "tunai", 100, 0, "UTC", 0),
            2L to Account(2, AccountKind.BANK, "Bank", "bank", 200, 0, "UTC", 0),
        )
        val writes = mutableListOf<UUID>()
        val lookups = mutableListOf<UUID>()
        private val operations = mutableMapOf<UUID, Operation>()
        var failSnapshotOnce = false

        override suspend fun rename(action: UUID, id: Long, rawName: String): Long {
            accounts[id] = accounts.getValue(id).copy(name = rawName)
            return record(action, id, "rename")
        }

        override suspend fun correctOpening(action: UUID, id: Long, raw: String): Long {
            accounts[id] = accounts.getValue(id).copy(opening = raw.toLong())
            return record(action, id, "correctOpening")
        }

        private fun record(action: UUID, id: Long, kind: String): Long {
            writes += action
            operations[action] = Operation(action.toString(), kind, id)
            return id
        }

        override suspend fun result(action: UUID): Operation? {
            lookups += action
            return operations[action]
        }

        override suspend fun snapshot(): LedgerSnapshot {
            if (failSnapshotOnce) {
                failSnapshotOnce = false
                error("Snapshot temporarily unavailable")
            }
            val balances = accounts.mapValues { it.value.opening }
            return LedgerSnapshot(accounts.values.toList(), emptyList(), emptyList(),
                Projection(balances, balances.values.sum(), emptyMap()))
        }

        override suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long =
            error("Unexpected account creation")
    }
}
