package com.pocketin.app.core.domain.ledger

import com.pocketin.app.core.domain.model.*
import java.time.*

import java.math.BigInteger

object BalanceProjector {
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
