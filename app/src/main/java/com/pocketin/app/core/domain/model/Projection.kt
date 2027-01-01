package com.pocketin.app.core.domain.model

import java.time.YearMonth

data class CashFlow(val income: Long, val expense: Long) {
    val net: Long get() = Math.subtractExact(income, expense)
}
data class Projection(val balances: Map<Long, Long>, val total: Long, val months: Map<YearMonth, CashFlow>)
