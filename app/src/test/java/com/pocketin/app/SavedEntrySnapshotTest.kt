package com.pocketin.app

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.EntryInput
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.Projection
import com.pocketin.app.core.domain.repository.AccountRepository
import com.pocketin.app.core.domain.repository.CategoryRepository
import com.pocketin.app.core.domain.repository.LedgerRepository
import com.pocketin.app.feature.accounts.AccountFormViewModel
import com.pocketin.app.presentation.LedgerViewModel
import com.pocketin.app.feature.transactions.detail.TransactionDetailViewModel
import com.pocketin.app.feature.transactions.TransactionDraft
import com.pocketin.app.feature.transactions.TransactionFormViewModel
import com.pocketin.app.navigation.Panel
import com.pocketin.app.navigation.SheetViewModel
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedEntrySnapshotTest {
    @Test fun savedEntryIsAvailableBeforeTheDatabaseObserverEmits() = runBlocking {
        val engine = TransactionEngine(Clock.systemUTC())
        val local = LocalDateTime.of(2026, 1, 15, 10, 0)
        val zone = ZoneOffset.UTC
        val entry = Entry(
            42, 1, 2, Direction.INCOME, 100, null, Inclusion.AFTER_REFERENCE,
            engine.time(local, zone), "Tunai", "Gaji", "salary",
        )
        val repo = DelayedLedger(entry)
        val scope = CoroutineScope(coroutineContext + Job())
        try {
            val ledger = LedgerViewModel(repo, emptyFlow(), scope)
            val account = AccountFormViewModel(SavedStateHandle(), repo, repo, repo, scope)
            val form = TransactionFormViewModel(SavedStateHandle(), repo, repo, repo, engine, scope)
            val detail = TransactionDetailViewModel(SavedStateHandle(), repo, repo, repo, scope)
            val sheets = SheetViewModel(account, form, detail, scope, ledger::publishCommitted)

            sheets.open(Panel.Editor(TransactionDraft(null, 1, 2, Direction.INCOME, "100", "", local, zone, null)))
            sheets.save()

            val feedback = withTimeout(5_000) { sheets.uiState.first { it.savedEntry != null } }
            assertEquals(entry.id, feedback.savedEntry)
            assertEquals(entry, ledger.uiState.value.snapshot?.entries?.single())
            assertEquals(100L, ledger.uiState.value.snapshot?.projection?.total)
        } finally {
            scope.cancel()
        }
    }

    private class DelayedLedger(private val entry: Entry) : LedgerRepository, AccountRepository, CategoryRepository {
        private val updates = MutableSharedFlow<LedgerSnapshot>()
        private val committed = LedgerSnapshot(
            emptyList(), emptyList(), listOf(entry), Projection(mapOf(1L to 100L), 100, emptyMap()),
        )

        override fun observeSnapshot() = updates
        override suspend fun snapshot() = committed
        override suspend fun result(action: UUID) = null
        override suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput) = entry.id
        override suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long =
            error("Unexpected account creation")
        override suspend fun rename(action: UUID, id: Long, rawName: String): Long = error("Unexpected rename")
        override suspend fun correctOpening(action: UUID, id: Long, raw: String): Long = error("Unexpected correction")
        override suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String): Long =
            error("Unexpected category save")
        override suspend fun deleteCategory(action: UUID, id: Long): Long = error("Unexpected category deletion")
        override suspend fun deleteEntry(action: UUID, id: Long): Long = error("Unexpected entry deletion")
    }
}
