package com.pocketin.app.ledger

import androidx.room.withTransaction
import java.time.*
import java.util.UUID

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

class LedgerRepository(private val db: LedgerDatabase, private val engine: TransactionEngine) : CoreFinanceLedger {
    private val dao = db.ledger()
    override suspend fun snapshot(): LedgerSnapshot = db.withTransaction {
        val accounts = dao.accounts()
        val entries = dao.entries()
        LedgerSnapshot(accounts, dao.categories(), entries, engine.project(accounts, entries))
    }

    override suspend fun result(action: UUID) = db.withTransaction { dao.result(action.toString()) }

    private suspend fun commit(action: UUID, kind: String, mutation: suspend () -> Long): Long = db.withTransaction {
        val key = action.toString()
        val prior = dao.result(key)
        if (prior != null) {
            require(prior.kind == kind)
            prior.resultId
        } else {
            val id = mutation()
            engine.project(dao.accounts(), dao.entries())
            dao.record(Operation(key, kind, id))
            id
        }
    }

    override suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String,
        zone: ZoneId) = commit(action, "createAccount") {
        val name = engine.label(rawName, 60, true)
        val reference = engine.now(zone)
        dao.add(Account(kind = kind, name = name, nameKey = nameKey(name), opening = engine.amount(opening, true),
            reference = reference.epochMinute, zone = zone.id, offsetSeconds = reference.offsetSeconds))
    }

    suspend fun rename(action: UUID, id: Long, rawName: String) = commit(action, "rename") {
        val name = engine.label(rawName, 60, true)
        dao.update(dao.accounts().single { it.id == id }.copy(name = name, nameKey = nameKey(name)))
        id
    }

    suspend fun correctOpening(action: UUID, id: Long, raw: String) = commit(action, "correctOpening") {
        dao.update(dao.accounts().single { it.id == id }.copy(opening = engine.amount(raw, true)))
        id
    }

    suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String) =
        commit(action, if (id == null) "createCategory" else "editCategory") {
            val name = engine.label(rawName, 60, true)
            require(icon.isNotBlank())
            val category = Category(id ?: 0, direction, name, nameKey(name), icon)
            if (id == null) dao.add(category) else {
                require(dao.categories().single { it.id == id }.direction == direction)
                dao.update(category)
                id
            }
        }

    suspend fun deleteCategory(action: UUID, id: Long) = commit(action, "deleteCategory") {
        dao.delete(dao.categories().single { it.id == id })
        id
    }

    override suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput) =
        commit(action, if (id == null) "createEntry" else "editEntry") {
            val old = id?.let { key -> dao.entries().single { it.id == key } }
            val account = dao.accounts().single { it.id == input.accountId }
            val category = dao.categories().single { it.id == input.categoryId }
            require(category.direction == input.direction)
            val time = engine.time(input.local, old?.time?.zone?.let(ZoneId::of) ?: input.zone,
                old?.time?.offsetSeconds?.let(ZoneOffset::ofTotalSeconds))
            val sameCategory = old?.takeIf { it.categoryId == category.id }
            val row = Entry(id ?: 0, account.id, category.id, input.direction, engine.amount(input.amount),
                engine.label(input.note, 250, false).ifEmpty { null }, engine.inclusion(time, account.reference, input.inclusion),
                time, old?.takeIf { it.accountId == account.id }?.accountName ?: account.name,
                sameCategory?.categoryName ?: category.name, sameCategory?.categoryIcon ?: category.icon)
            if (id == null) dao.add(row) else {
                dao.update(row)
                id
            }
        }

    override suspend fun deleteEntry(action: UUID, id: Long) = commit(action, "deleteEntry") {
        dao.delete(dao.entries().single { it.id == id })
        id
    }
}
