package com.pocketin.app.ledger

import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.domain.model.CashFlow
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.EventTime
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.domain.model.Projection

import java.math.BigInteger
import java.text.Normalizer
import java.time.*

class TransactionEngine(private val clock: Clock) {
    fun formatRupiah(value: Long): String {
        val digits = value.toBigInteger().abs().toString().reversed().chunked(3).joinToString(".").reversed()
        return if (value < 0) "−Rp$digits" else "Rp$digits"
    }

    fun now(zone: ZoneId): EventTime {
        val current = clock.instant().atZone(zone)
        return time(current.toLocalDateTime(), zone, current.offset)
    }

    fun time(local: LocalDateTime, zone: ZoneId, previous: ZoneOffset? = null): EventTime {
        val minute = local.withSecond(0).withNano(0)
        val offsets = zone.rules.getValidOffsets(minute)
        require(offsets.isNotEmpty()) { "Jam tidak tersedia di zona ini" }
        val offset = previous?.takeIf { it in offsets } ?: offsets.first()
        return EventTime(minute.toLocalDate().toString(), minute.hour * 60 + minute.minute,
            zone.id, offset.totalSeconds, Math.floorDiv(minute.toEpochSecond(offset), 60L))
    }

    fun inclusion(event: EventTime, reference: Long, choice: Inclusion?): Inclusion {
        require(event.epochMinute <= Math.floorDiv(clock.instant().epochSecond, 60L)) { "Waktu di masa depan" }
        if (event.epochMinute > reference) return Inclusion.AFTER_REFERENCE
        return requireNotNull(choice?.takeUnless { it == Inclusion.AFTER_REFERENCE }) { "Pilih inklusi saldo awal" }
    }

    fun retainedChoice(oldAccount: Long, newAccount: Long, oldMinute: Long, newMinute: Long,
        reference: Long, choice: Inclusion?): Inclusion? = choice?.takeIf {
        oldAccount == newAccount && oldMinute <= reference && newMinute <= reference
    }

    fun amount(raw: String, opening: Boolean = false): Long {
        require(raw.isNotEmpty() && raw.all { it in '0'..'9' }) { "Masukkan rupiah utuh" }
        val digits = raw.trimStart('0')
        require(digits.length <= 12 && (opening || digits.isNotEmpty())) { "Nominal di luar batas" }
        return digits.ifEmpty { "0" }.toLong()
    }

    fun label(raw: String, limit: Int, required: Boolean): String = raw.trim().also {
        require((!required || it.isNotEmpty()) && it.codePointCount(0, it.length) <= limit)
    }

    fun project(accounts: List<Account>, entries: List<Entry>): Projection {
        val balances = accounts.associate { it.id to it.opening.toBigInteger() }.toMutableMap()
        val months = mutableMapOf<YearMonth, MutableMap<Direction, BigInteger>>()
        for (entry in entries) {
            val amount = entry.amount.toBigInteger()
            val month = YearMonth.from(LocalDate.parse(entry.time.localDate))
            val sums = months.getOrPut(month) { mutableMapOf() }
            sums[entry.direction] = sums.getOrDefault(entry.direction, BigInteger.ZERO) + amount
            if (entry.inclusion != Inclusion.INCLUDED) {
                val delta = if (entry.direction == Direction.INCOME) amount else -amount
                balances[entry.accountId] = balances.getValue(entry.accountId) + delta
            }
        }
        return Projection(balances.mapValues { it.value.checkedLong() },
            balances.values.fold(BigInteger.ZERO, BigInteger::add).checkedLong(),
            months.mapValues { (_, sums) -> CashFlow(sums.getOrDefault(Direction.INCOME, BigInteger.ZERO).checkedLong(),
                sums.getOrDefault(Direction.EXPENSE, BigInteger.ZERO).checkedLong()) })
    }
}

private fun BigInteger.checkedLong(): Long {
    if (bitLength() > 63) throw ArithmeticException("Hasil perhitungan di luar batas")
    return toLong()
}

internal fun nameKey(raw: String): String {
    val normalized = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
    return Normalizer.normalize(android.icu.lang.UCharacter.foldCase(normalized, true), Normalizer.Form.NFC)
}
