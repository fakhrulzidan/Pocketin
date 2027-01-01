package com.pocketin.app.ledger

import com.pocketin.app.core.domain.ledger.TransactionEngine

import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.repository.RoomLedgerRepository
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.EntryInput
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.domain.model.Operation

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LedgerRepositoryTest {
    @Test fun snapshotFlowEmitsConsistentLedgerAfterEachCommit() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java)
            .addCallback(LedgerDatabase.defaults).build()
        val zone = ZoneOffset.UTC
        val now = LocalDateTime.parse("2026-12-25T10:00")
        val engine = TransactionEngine(Clock.fixed(now.toInstant(zone), zone))
        val repo = RoomLedgerRepository(db, engine)
        val snapshots = Channel<com.pocketin.app.core.domain.model.LedgerSnapshot>(Channel.UNLIMITED)
        val observer = launch { repo.observeSnapshot().collect { snapshots.send(it) } }
        suspend fun next() = withTimeout(5_000) { snapshots.receive() }

        try {
            val empty = next()
            assertTrue(empty.accounts.isEmpty())
            val id = repo.createAccount(UUID.randomUUID(), AccountKind.CASH, "Dompet", "100000", zone)
            val created = next()
            assertEquals(mapOf(id to 100000L), created.projection.balances)
            val food = created.categories.single { it.name == "Makanan" }
            val input = EntryInput(id, food.id, Direction.EXPENSE, "20000", "", now, zone, Inclusion.NOT_INCLUDED)
            val entry = repo.saveEntry(UUID.randomUUID(), null, input)
            val saved = next()
            assertEquals(entry, saved.entries.single().id)
            assertEquals(80000L, saved.projection.total)
            assertEquals(20000L, saved.projection.months.getValue(YearMonth.from(now)).expense)

            repo.deleteEntry(UUID.randomUUID(), entry)
            val deleted = next()
            assertTrue(deleted.entries.isEmpty())
            assertEquals(100000L, deleted.projection.total)
            assertTrue(deleted.projection.months.isEmpty())
        } finally {
            observer.cancelAndJoin()
            snapshots.close()
            db.close()
        }
    }

    @Test fun rollbackAndConcurrentRetrySurviveReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = "test-" + UUID.randomUUID() + ".db"
        fun open() = Room.databaseBuilder(context, LedgerDatabase::class.java, file)
            .addCallback(LedgerDatabase.defaults).build()
        var db = open()
        val zone = ZoneOffset.UTC
        val now = LocalDateTime.parse("2026-12-25T10:00")
        val engine = TransactionEngine(Clock.fixed(now.toInstant(zone), zone))
        try {
            var repo = RoomLedgerRepository(db, engine)
            val account = repo.createAccount(UUID.randomUUID(), AccountKind.CASH, "Dompet", "100000", zone)
            val before = repo.snapshot()
            assertEquals(7, before.categories.size)
            val food = before.categories.single { it.name == "Makanan" }
            val input = EntryInput(account, food.id, Direction.EXPENSE, "50000", "", now, zone, Inclusion.NOT_INCLUDED)
            val action = UUID.randomUUID()
            val sql = db.openHelper.writableDatabase
            sql.execSQL("CREATE TRIGGER fail_result BEFORE INSERT ON Operation BEGIN SELECT RAISE(ABORT,'simulated'); END")
            try {
                repo.saveEntry(action, null, input)
                fail("Commit seharusnya gagal")
            } catch (expected: com.pocketin.app.core.domain.repository.LedgerConstraintException) {
                assertNull(repo.result(action))
                assertEquals(before, repo.snapshot())
            }
            sql.execSQL("DROP TRIGGER fail_result")
            val ids = coroutineScope { List(2) { async { repo.saveEntry(action, null, input) } }.awaitAll() }
            assertEquals(ids.first(), ids.last())
            db.close()
            db = open()
            repo = RoomLedgerRepository(db, engine)
            assertEquals(ids.first(), repo.saveEntry(action, null, input))
            assertEquals(1, repo.snapshot().entries.size)
            assertEquals(50000L, repo.snapshot().projection.total)
            repo.saveEntry(UUID.randomUUID(), null, input)
            assertEquals(2, repo.snapshot().entries.size)
            assertEquals(0L, repo.snapshot().projection.total)
        } finally {
            db.close()
            context.deleteDatabase(file)
        }
        Unit
    }
}
