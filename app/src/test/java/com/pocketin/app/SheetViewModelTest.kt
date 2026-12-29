package com.pocketin.app

import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.AccountRepository
import com.pocketin.app.core.domain.repository.CategoryRepository
import com.pocketin.app.core.domain.repository.LedgerRepository
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.presentation.*
import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.feature.accounts.AccountFormViewModel
import java.time.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test

class SheetViewModelTest {
    @Test fun pendingSaveBlocksRepeatedSubmitEditAndClose() = Fixture().run {
        val pending = CompletableDeferred<Long>()
        repo.write = { pending.await() }

        model.save()
        model.save()
        model.change(draft.copy(name = "Lain"))
        model.close()

        assertTrue(state.busy)
        assertEquals(draft, state.panel)
        assertEquals(1, repo.writes.size)
        pending.complete(42)
        assertFalse(state.busy)
        assertFalse(state.uncertain)
        assertNull(state.panel)
        assertEquals(UiText.Resource(R.string.account_saved), state.message)
    }

    @Test fun uncertainResultBlocksWritesAndExistingResultFinishesWithoutRetry() = Fixture().run {
        repo.write = { error("write outcome unknown") }
        model.save()
        assertTrue(state.uncertain)
        assertFalse(state.busy)
        val action = repo.writes.single()
        val pending = CompletableDeferred<Operation?>()
        repo.lookup = { pending.await() }
        model.save()
        model.save()
        model.change(draft.copy(name = "Lain"))
        model.close()
        assertTrue(state.busy)
        assertEquals(draft, state.panel)
        assertEquals(listOf(action), repo.lookups)
        pending.complete(Operation(action.toString(), "createAccount", 42))
        assertFalse(state.uncertain)
        assertFalse(state.busy)
        assertNull(state.panel)
        assertEquals(UiText.Resource(R.string.account_saved), state.message)
        assertEquals(listOf(action), repo.writes)
    }

    @Test fun missingResultAllowsSameUuidRetryButFailedLookupDoesNot() = Fixture().run {
        repo.write = { error("write outcome unknown") }
        model.save()
        val action = repo.writes.single()
        repo.lookup = { error("lookup unavailable") }
        model.save()
        assertTrue(state.uncertain)
        assertEquals(UiText.Resource(R.string.error_save_unknown), state.error)
        repo.lookup = { null }
        model.save()
        assertFalse(state.uncertain)
        assertEquals(UiText.Resource(R.string.error_save_failed), state.error)
        assertEquals(listOf(action), repo.writes)
        repo.write = { 42 }
        model.save()
        assertEquals(listOf(action, action), repo.writes)
    }

    @Test fun committedWriteWithFailedReadIsCheckedBeforeRetry() = Fixture().run {
        repo.read = { error("read unavailable") }
        model.save()
        val action = repo.writes.single()
        assertTrue(state.uncertain)
        repo.read = { empty }
        repo.lookup = { Operation(it.toString(), "createAccount", 42) }
        model.save()
        assertNull(state.panel)
        assertEquals(listOf(action), repo.writes)
    }

    @Test fun accountDraftAndUncertainUuidRestoreFromSavedState() = Fixture().run {
        val handle = SavedStateHandle()
        val initial = com.pocketin.app.feature.accounts.AccountDraft(false, AccountKind.CASH, "Tunai", "100")
        val form = AccountFormViewModel(handle, repo, repo, repo, scope)
        form.open(initial)
        form.change(initial.copy(opening = "500"))
        repo.write = { error("write outcome unknown") }
        form.save { _, _, _ -> fail("Write should be uncertain") }

        val restored = AccountFormViewModel(SavedStateHandle(handle.keys().associateWith { handle.get<Any>(it) }),
            repo, repo, repo, scope)
        assertEquals("500", restored.uiState.value.draft?.opening)
        assertTrue(restored.uiState.value.dirty)
        assertTrue(restored.uiState.value.uncertain)
        repo.lookup = { null }
        restored.save { _, _, _ -> fail("No committed result") }
        assertEquals(repo.writes, repo.lookups)
        assertFalse(restored.uiState.value.uncertain)
    }

    private class Fixture {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val repo = FakeLedger()
        val draft = Panel.AccountForm(false, AccountKind.CASH, "Tunai", "100")
        val model = SheetViewModel(
            repo, TransactionEngine(Clock.systemUTC()),
            AccountFormViewModel(SavedStateHandle(), repo, repo, repo, scope), scope
        ).also { it.open(draft) }
        val state get() = model.uiState.value

        fun run(block: Fixture.() -> Unit) {
            try { block() } finally { scope.cancel() }
        }
    }

    private class FakeLedger : LedgerRepository, AccountRepository, CategoryRepository {
        val writes = mutableListOf<UUID>()
        val lookups = mutableListOf<UUID>()
        var write: suspend () -> Long = { 42 }
        var read: suspend () -> LedgerSnapshot = { empty }
        var lookup: suspend (UUID) -> Operation? = { null }
        override fun observeSnapshot() = flowOf(empty)
        override suspend fun snapshot() = read()
        override suspend fun result(action: UUID): Operation? { lookups += action; return lookup(action) }
        override suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long {
            writes += action
            return write()
        }
        override suspend fun rename(action: UUID, id: Long, rawName: String): Long = error("unused")
        override suspend fun correctOpening(action: UUID, id: Long, raw: String): Long = error("unused")
        override suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String): Long = error("unused")
        override suspend fun deleteCategory(action: UUID, id: Long): Long = error("unused")
        override suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput): Long = error("unused")
        override suspend fun deleteEntry(action: UUID, id: Long): Long = error("unused")
    }

    private companion object {
        val empty = LedgerSnapshot(emptyList(), emptyList(), emptyList(), Projection(emptyMap(), 0, emptyMap()))
    }
}
