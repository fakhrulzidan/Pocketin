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
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class EntryLookupTest {
    @Test fun editAndDeleteTargetOneEntryAndKeepTheSibling() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java).build()
        try {
            val utc = ZoneOffset.UTC
            val now = LocalDateTime.of(2026, 1, 15, 10, 0)
            val repo = RoomLedgerRepository(db, TransactionEngine(Clock.fixed(now.toInstant(utc), utc)))
            val account = repo.createAccount(UUID.randomUUID(), AccountKind.CASH, "Tunai", "1000", utc)
            val category = repo.saveCategory(UUID.randomUUID(), null, Direction.EXPENSE, "Makan", "utensils")
            val input = EntryInput(account, category, Direction.EXPENSE, "100", "", now, utc, Inclusion.NOT_INCLUDED)
            val target = repo.saveEntry(UUID.randomUUID(), null, input)
            val sibling = repo.saveEntry(UUID.randomUUID(), null, input.copy(note = "Lainnya"))
            val untouched = repo.snapshot().entries.single { it.id == sibling }

            repo.saveEntry(UUID.randomUUID(), target, input.copy(note = "Edit", amount = "200"))
            val edited = repo.snapshot()
            assertEquals("Edit", edited.entries.single { it.id == target }.note)
            assertEquals(untouched, edited.entries.single { it.id == sibling })
            assertEquals(700L, edited.projection.total)

            repo.deleteEntry(UUID.randomUUID(), target)
            val after = repo.snapshot()
            assertEquals(listOf(untouched), after.entries)
            assertEquals(900L, after.projection.total)
        } finally {
            db.close()
        }
    }
}
