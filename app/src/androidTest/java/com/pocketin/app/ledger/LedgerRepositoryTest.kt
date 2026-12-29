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
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LedgerRepositoryTest {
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
