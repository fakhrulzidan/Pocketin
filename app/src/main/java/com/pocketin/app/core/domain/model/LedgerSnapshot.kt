package com.pocketin.app.core.domain.model

import java.time.*
import com.pocketin.app.core.domain.ledger.nameKey

data class EntryInput(val accountId: Long, val categoryId: Long, val direction: Direction,
    val amount: String, val note: String, val local: LocalDateTime, val zone: ZoneId,
    val inclusion: Inclusion?)

data class LedgerSnapshot(val accounts: List<Account>, val categories: List<Category>,
    val entries: List<Entry>, val projection: Projection) {
    internal fun entriesForMonth(month: YearMonth): List<Entry> =
        entries.filter { YearMonth.from(LocalDate.parse(it.time.localDate)) == month }

    fun history(month: YearMonth, account: Long?, direction: Direction?, query: String): List<Entry> =
        entriesForMonth(month).matchingHistoryFilters(account, direction, query)
}

internal fun List<Entry>.matchingHistoryFilters(account: Long?, direction: Direction?, query: String): List<Entry> {
    val key = nameKey(query)
    if (account == null && direction == null && key.isEmpty()) return this
    return filter { row ->
        (account == null || row.accountId == account) &&
            (direction == null || row.direction == direction) &&
            (key.isEmpty() || listOfNotNull(row.note, row.accountName, row.categoryName).any { key in nameKey(it) })
    }
}
