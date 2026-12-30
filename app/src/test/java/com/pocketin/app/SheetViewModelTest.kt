package com.pocketin.app

import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.AccountRepository
import com.pocketin.app.core.domain.repository.CategoryRepository
import com.pocketin.app.core.domain.repository.LedgerRepository
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.navigation.Panel
import com.pocketin.app.navigation.SheetViewModel
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.transactions.TransactionFormViewModel
import com.pocketin.app.feature.transactions.detail.TransactionDetailViewModel
import com.pocketin.app.feature.transactions.TransactionDraft
import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.feature.accounts.AccountFormViewModel
import java.time.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test

class SheetViewModelTest {
    @Test fun oversizedTransactionTextKeepsTheLastValidDraftInSavedState() = Fixture().run {
        val handle = SavedStateHandle()
        val engine = TransactionEngine(Clock.systemUTC())
        val form = TransactionFormViewModel(handle, repo, repo, repo, engine, scope)
        val draft = TransactionDraft(null, 1, 2, Direction.EXPENSE, "100", "Belanja",
            LocalDateTime.of(2026, 12, 25, 10, 0), ZoneOffset.UTC, Inclusion.NOT_INCLUDED)
        form.open(draft)
        val before = handle.get<Any>("form")

        form.change(draft.copy(note = "x".repeat(1_000_000)))

        assertEquals(UiText.Resource(R.string.error_draft_too_long), form.uiState.value.error)
        assertEquals(draft, form.uiState.value.draft)
        assertSame(before, handle.get<Any>("form"))
        form.change(draft.copy(note = "Pasar"))
        assertNull(form.uiState.value.error)
        assertEquals("Pasar", form.uiState.value.draft?.note)
    }

    @Test fun oversizedAccountTextKeepsTheLastValidDraftInSavedState() = Fixture().run {
        val handle = SavedStateHandle()
        val form = AccountFormViewModel(handle, repo, repo, repo, scope)
        val draft = AccountDraft(false, AccountKind.CASH, "Tunai", "100")
        form.open(draft)
        val before = handle.get<Any>("form")

        form.change(draft.copy(opening = "1".repeat(100_000)))

        assertEquals(UiText.Resource(R.string.error_draft_too_long), form.uiState.value.error)
        assertEquals(draft, form.uiState.value.draft)
        assertSame(before, handle.get<Any>("form"))
    }

    @Test fun pendingSaveBlocksRepeatedSubmitEditAndClose() = Fixture().run {
        val pending = CompletableDeferred<Long>()
        repo.write = { pending.await() }

        model.save()
        model.save()
        model.change(Panel.AccountForm(draft.draft.copy(name = "Lain")))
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
        model.change(Panel.AccountForm(draft.draft.copy(name = "Lain")))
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

    @Test fun interruptedTransactionRestoresDraftAndChecksOriginalAction() = Fixture().run {
        val handle = SavedStateHandle()
        val engine = TransactionEngine(Clock.systemUTC())
        val form = TransactionFormViewModel(handle, repo, repo, repo, engine, scope)
        val draft = TransactionDraft(null, 1, 2, Direction.EXPENSE, "100", "",
            LocalDateTime.of(2026, 12, 25, 10, 0), ZoneOffset.UTC, Inclusion.NOT_INCLUDED)
        form.open(draft)
        form.change(draft.copy(note = "Belanja"))
        val pending = CompletableDeferred<Long>()
        repo.write = { pending.await() }
        form.save { _, _, _ -> fail("Original write is suspended") }
        assertTrue(form.uiState.value.busy)

        val persisted = handle.keys().associateWith { handle.get<Any>(it) }
        val bytes = java.io.ByteArrayOutputStream()
        java.io.ObjectOutputStream(bytes).use { it.writeObject(persisted) }
        @Suppress("UNCHECKED_CAST")
        val restoredData = java.io.ObjectInputStream(bytes.toByteArray().inputStream()).use {
            it.readObject() as Map<String, Any?>
        }
        val restored = TransactionFormViewModel(SavedStateHandle(restoredData), repo, repo, repo, engine, scope)
        assertEquals(draft.copy(note = "Belanja"), restored.uiState.value.draft)
        assertFalse(restored.uiState.value.busy)
        assertTrue(restored.uiState.value.uncertain)
        val action = repo.writes.single()
        repo.lookup = { Operation(it.toString(), "createEntry", 42) }
        var completedId: Long? = null
        restored.save { _, id, _ -> completedId = id }
        assertEquals(42L, completedId)
        assertEquals(listOf(action), repo.lookups)
        assertEquals(listOf(action), repo.writes)
        assertNull(restored.uiState.value.draft)
    }

    @Test fun transactionDetailDoesNotRepeatDeleteAfterRecovery() = Fixture().run {
        model.open(Panel.Detail(42))
        repo.write = { error("delete outcome unknown") }
        model.save()
        assertTrue(state.uncertain)
        val action = repo.writes.single()
        repo.lookup = { Operation(it.toString(), "deleteEntry", 42) }
        model.save()
        assertEquals(listOf(action), repo.writes)
        assertEquals(listOf(action), repo.lookups)
        assertNull(state.panel)
        assertEquals(UiText.Resource(R.string.entry_deleted), state.message)
    }

    @Test fun firstAccountResumesRecordingWithCommittedAccount() = Fixture().run {
        model.editor(empty)
        val freshStart = (state.panel as Panel.AccountForm).draft
        assertTrue(freshStart.resumeEntry)
        model.change(Panel.AccountForm(freshStart.copy(kind = AccountKind.CASH, name = "Tunai", opening = "100")))
        val account = Account(42, AccountKind.CASH, "Tunai", "tunai", 100, 0, "UTC", 0)
        repo.read = { empty.copy(accounts = listOf(account), projection = Projection(mapOf(42L to 100L), 100, emptyMap())) }

        model.save()

        val editor = (state.panel as Panel.Editor).draft
        assertEquals(42L, editor.account)
        assertNull(editor.id)
        assertFalse(state.dirty)
        assertEquals(1, repo.writes.size)
    }

    @Test fun accountEditsTargetExistingAccountAndReturnToDetail() = Fixture().run {
        model.open(Panel.AccountForm(AccountDraft(false, name = "Tunai Utama", accountId = 42,
            edit = com.pocketin.app.feature.accounts.AccountEdit.RENAME)))
        model.save()
        assertEquals(Panel.AccountDetail(42), state.panel)
        assertEquals(UiText.Resource(R.string.account_renamed), state.message)

        model.open(Panel.AccountForm(AccountDraft(false, opening = "0", accountId = 42,
            edit = com.pocketin.app.feature.accounts.AccountEdit.CORRECT_OPENING)))
        model.save()
        assertEquals(Panel.AccountDetail(42), state.panel)
        assertEquals(UiText.Resource(R.string.opening_corrected), state.message)
        assertEquals(listOf(42L to "Tunai Utama", 42L to "0"), repo.accountEdits)
        assertEquals(2, repo.writes.distinct().size)
    }

    @Test fun categoryRecoveryKeepsDraftAndRequiresExplicitSelection() = Fixture().run {
        val draft = TransactionDraft(null, 1, 2, Direction.EXPENSE, "15000", "Makan",
            LocalDateTime.of(2026, 12, 25, 10, 0), ZoneOffset.UTC, Inclusion.INCLUDED)
        model.open(Panel.Editor(draft))
        model.revalidateCategory(empty)
        val withoutCategory = draft.copy(category = null)
        assertEquals(Panel.Editor(withoutCategory), state.panel)

        val fresh = Category(5, Direction.EXPENSE, "Makan", "makan", "noodles")
        model.revalidateCategory(empty.copy(categories = listOf(fresh)))
        assertEquals(Panel.Editor(withoutCategory), state.panel)
        assertTrue(repo.writes.isEmpty())

        model.change(Panel.Editor(withoutCategory.copy(category = fresh.id)))
        assertEquals(Panel.Editor(draft.copy(category = fresh.id)), state.panel)
    }

    private class Fixture {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val repo = FakeLedger()
        val draft = Panel.AccountForm(AccountDraft(false, AccountKind.CASH, "Tunai", "100"))
        val model = SheetViewModel(
            AccountFormViewModel(SavedStateHandle(), repo, repo, repo, scope),
            TransactionFormViewModel(SavedStateHandle(), repo, repo, repo, TransactionEngine(Clock.systemUTC()), scope),
            TransactionDetailViewModel(SavedStateHandle(), repo, repo, repo, scope),
            scope,
        ).also { it.open(draft) }
        val state get() = model.uiState.value

        fun run(block: Fixture.() -> Unit) {
            try { block() } finally { scope.cancel() }
        }
    }

    private class FakeLedger : LedgerRepository, AccountRepository, CategoryRepository {
        val writes = mutableListOf<UUID>()
        val lookups = mutableListOf<UUID>()
        val accountEdits = mutableListOf<Pair<Long, String>>()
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
        override suspend fun rename(action: UUID, id: Long, rawName: String): Long {
            writes += action
            accountEdits += id to rawName
            return write()
        }
        override suspend fun correctOpening(action: UUID, id: Long, raw: String): Long {
            writes += action
            accountEdits += id to raw
            return write()
        }
        override suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String): Long = error("unused")
        override suspend fun deleteCategory(action: UUID, id: Long): Long = error("unused")
        override suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput): Long { writes += action; return write() }
        override suspend fun deleteEntry(action: UUID, id: Long): Long { writes += action; return write() }
    }

    private companion object {
        val empty = LedgerSnapshot(emptyList(), emptyList(), emptyList(), Projection(emptyMap(), 0, emptyMap()))
    }
}
