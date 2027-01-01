package com.pocketin.app.ledger

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.repository.RoomLedgerRepository
import com.pocketin.app.core.domain.ledger.TransactionEngine
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.EntryInput
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.domain.repository.CategoryInUseException
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryDeleteTest {
    @Test fun deleteRejectsUsedCategoryAndRemovesUnusedCategory() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java).build()
        try {
            val utc = ZoneOffset.UTC
            val now = LocalDateTime.of(2026, 1, 15, 10, 0)
            val repo = RoomLedgerRepository(db, TransactionEngine(Clock.fixed(now.toInstant(utc), utc)))
            val account = repo.createAccount(UUID.randomUUID(), AccountKind.CASH, "Tunai", "1000", utc)
            val used = repo.saveCategory(UUID.randomUUID(), null, Direction.EXPENSE, "Kopi", "coffee")
            val unused = repo.saveCategory(UUID.randomUUID(), null, Direction.EXPENSE, "Buku", "tag")
            repo.saveEntry(UUID.randomUUID(), null, EntryInput(account, used, Direction.EXPENSE,
                "200", "", now, utc, Inclusion.NOT_INCLUDED))
            val before = repo.snapshot()
            val action = UUID.randomUUID()

            try {
                repo.deleteCategory(action, used)
                error("A category referenced by an entry must not be deleted")
            } catch (_: CategoryInUseException) {
                assertNull(repo.result(action))
                assertEquals(before, repo.snapshot())
            }

            assertEquals(unused, repo.deleteCategory(UUID.randomUUID(), unused))
            val after = repo.snapshot()
            assertFalse(after.categories.any { it.id == unused })
            assertEquals(before.entries, after.entries)
            assertEquals(before.projection, after.projection)
        } finally {
            db.close()
        }
    }
}
