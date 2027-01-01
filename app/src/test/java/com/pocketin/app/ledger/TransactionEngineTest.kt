package com.pocketin.app.ledger

import com.pocketin.app.core.ui.format.formatRupiah

import com.pocketin.app.core.domain.ledger.TransactionEngine

import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.CashFlow
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.Inclusion

import org.junit.Assert.*
import org.junit.Test
import java.time.*

class TransactionEngineTest {
    private val zone = ZoneOffset.UTC
    private val local = LocalDateTime.parse("2026-12-25T10:00")
    private val engine = TransactionEngine(Clock.fixed(local.toInstant(zone), zone))
    private val time = engine.now(zone)
    private fun account(id: Long, opening: Long) = Account(id, AccountKind.CASH, "A", "a", opening, time.epochMinute, "UTC", 0)
    private fun entry(account: Long, amount: Long, direction: Direction = Direction.EXPENSE,
        inclusion: Inclusion = Inclusion.NOT_INCLUDED) = Entry(1, account, 1, direction, amount, null, inclusion, time, "A", "B", "tag")
    private val month = YearMonth.from(local)

    @Test fun editMovesImpactAndDeleteRestoresTotal() {
        val accounts = listOf(account(1, 1000000), account(2, 200000))
        val original = entry(1, 50000)
        val first = engine.project(accounts, listOf(original))
        assertEquals(mapOf(1L to 950000L, 2L to 200000L), first.balances)
        assertEquals(1150000L, first.total)
        assertEquals(50000L, first.months.getValue(month).expense)
        val edited = engine.project(accounts, listOf(original.copy(accountId = 2, amount = 80000)))
        assertEquals(mapOf(1L to 1000000L, 2L to 120000L), edited.balances)
        assertEquals(1120000L, edited.total)
        assertEquals(80000L, edited.months.getValue(month).expense)
        val deleted = engine.project(accounts, emptyList())
        assertEquals(1200000L, deleted.total)
        assertTrue(deleted.months.isEmpty())
    }

    @Test fun bothBackdatedChoicesHaveSameCashFlow() {
        val rows = listOf(entry(1, 5000000, Direction.INCOME), entry(1, 50000), entry(1, 25000))
            .map { it.copy(time = engine.time(local.minusDays(1), zone)) }
        val applied = engine.project(listOf(account(1, 0)), rows)
        val included = engine.project(listOf(account(1, 4925000)), rows.map { it.copy(inclusion = Inclusion.INCLUDED) })
        assertEquals(applied, included)
        assertEquals(4925000L, included.total)
        assertEquals(CashFlow(5000000, 75000), included.months.getValue(month))
    }

    @Test fun inputAndCapacityBoundaries() {
        assertEquals("−Rp9.223.372.036.854.775.808", formatRupiah(Long.MIN_VALUE))
        assertEquals(999999999999L, engine.amount("999999999999"))
        assertEquals(0L, engine.amount("0", true))
        for (raw in listOf("", "0", "-1", "1.0", "2e1", "1000000000000")) {
            assertThrows(IllegalArgumentException::class.java) { engine.amount(raw) }
        }
        for (size in listOf(60, 250)) {
            val exact = "😀".repeat(size)
            assertEquals(exact, engine.label(" $exact ", size, true))
            assertThrows(IllegalArgumentException::class.java) { engine.label(exact + "x", size, true) }
        }
        assertThrows(ArithmeticException::class.java) {
            engine.project(listOf(account(1, Long.MAX_VALUE), account(2, 1)), emptyList())
        }
        assertThrows(ArithmeticException::class.java) {
            engine.project(listOf(account(1, 0)), listOf(entry(1, Long.MAX_VALUE), entry(1, 1)))
        }
        assertEquals(-1L, engine.project(listOf(account(1, 0)), listOf(entry(1, 1))).total)
    }

    @Test fun referenceTransitionsAndFutureMinute() {
        val ref = time.epochMinute
        assertThrows(IllegalArgumentException::class.java) { engine.inclusion(time, ref, null) }
        assertEquals(Inclusion.INCLUDED, engine.inclusion(time, ref, Inclusion.INCLUDED))
        assertEquals(Inclusion.AFTER_REFERENCE, engine.inclusion(time, ref - 1, null))
        assertThrows(IllegalArgumentException::class.java) { engine.inclusion(engine.time(local.plusMinutes(1), zone), ref, null) }
        assertNull(engine.retainedChoice(1, 2, ref, ref, ref, Inclusion.INCLUDED))
        assertNull(engine.retainedChoice(1, 1, ref + 1, ref, ref, Inclusion.INCLUDED))
        assertEquals(Inclusion.INCLUDED, engine.retainedChoice(1, 1, ref - 1, ref, ref, Inclusion.INCLUDED))
    }

    @Test fun dstGapOverlapAndHistoricalDate() {
        val berlin = ZoneId.of("Europe/Berlin")
        assertThrows(IllegalArgumentException::class.java) { engine.time(LocalDateTime.parse("2026-03-29T02:30"), berlin) }
        val overlap = LocalDateTime.parse("2026-10-25T02:30")
        val first = engine.time(overlap, berlin)
        val second = engine.time(overlap, berlin, ZoneOffset.ofHours(1))
        assertEquals(60L, second.epochMinute - first.epochMinute)
        assertEquals("2026-10-25", second.localDate)
    }
}
