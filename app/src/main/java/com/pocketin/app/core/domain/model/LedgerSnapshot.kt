package com.pocketin.app.core.domain.model

import java.time.*
import com.pocketin.app.core.domain.ledger.nameKey

data class EntryInput(val accountId: Long, val categoryId: Long, val direction: Direction,
    val amount: String, val note: String, val local: LocalDateTime, val zone: ZoneId,
    val inclusion: Inclusion?)

data class LedgerSnapshot(val accounts: List<Account>, val categories: List<Category>,
    val entries: List<Entry>, val projection: Projection) {
    fun history(month: YearMonth, account: Long?, direction: Direction?, query: String): List<Entry> {
        val key = nameKey(query)
        return entries.filter { row ->
            YearMonth.from(LocalDate.parse(row.time.localDate)) == month &&
                (account == null || row.accountId == account) && (direction == null || row.direction == direction) &&
                listOfNotNull(row.note, row.accountName, row.categoryName).any { key in nameKey(it) }
        }
    }
}
