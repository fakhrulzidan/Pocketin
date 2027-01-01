package com.pocketin.app.core.data.repository

import androidx.room.withTransaction
import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.LedgerRepository
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.local.mapper.*
import com.pocketin.app.ledger.*
import java.time.*
import java.util.UUID

class RoomLedgerRepository(private val db: LedgerDatabase, private val engine: TransactionEngine) : LedgerRepository {
    private val dao = db.ledger()
    private suspend fun lookupEntry(id: Long) =
        dao.entry(id) ?: throw NoSuchElementException("Transaction $id does not exist")

    override suspend fun snapshot(): LedgerSnapshot = db.withTransaction {
        val accounts = dao.accounts().map { it.toDomain() }
        val entries = dao.entries().map { it.toDomain() }
        LedgerSnapshot(accounts, dao.categories().map { it.toDomain() }, entries, engine.project(accounts, entries))
    }

    override suspend fun result(action: UUID) = db.withTransaction { dao.result(action.toString())?.toDomain() }

    private suspend fun commit(action: UUID, kind: String, mutation: suspend () -> Long): Long = db.withTransaction {
        val key = action.toString()
        val prior = dao.result(key)
        if (prior != null) {
            require(prior.kind == kind)
            prior.resultId
        } else {
            val id = mutation()
            engine.project(dao.accounts().map { it.toDomain() }, dao.entries().map { it.toDomain() })
            dao.record(Operation(key, kind, id).toEntity())
            id
        }
    }

    override suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String,
        zone: ZoneId) = commit(action, "createAccount") {
        val name = engine.label(rawName, 60, true)
        val reference = engine.now(zone)
        dao.add(Account(kind = kind, name = name, nameKey = nameKey(name), opening = engine.amount(opening, true),
            reference = reference.epochMinute, zone = zone.id, offsetSeconds = reference.offsetSeconds).toEntity())
    }

    suspend fun rename(action: UUID, id: Long, rawName: String) = commit(action, "rename") {
        val name = engine.label(rawName, 60, true)
        dao.update(dao.accounts().map { it.toDomain() }.single { it.id == id }.copy(name = name, nameKey = nameKey(name)).toEntity())
        id
    }

    suspend fun correctOpening(action: UUID, id: Long, raw: String) = commit(action, "correctOpening") {
        dao.update(dao.accounts().map { it.toDomain() }.single { it.id == id }.copy(opening = engine.amount(raw, true)).toEntity())
        id
    }

    suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String) =
        commit(action, if (id == null) "createCategory" else "editCategory") {
            val name = engine.label(rawName, 60, true)
            require(icon.isNotBlank())
            val category = Category(id ?: 0, direction, name, nameKey(name), icon)
            if (id == null) dao.add(category.toEntity()) else {
                require(dao.categories().map { it.toDomain() }.single { it.id == id }.direction == direction)
                dao.update(category.toEntity())
                id
            }
        }

    suspend fun deleteCategory(action: UUID, id: Long) = commit(action, "deleteCategory") {
        dao.delete(dao.categories().map { it.toDomain() }.single { it.id == id }.toEntity())
        id
    }

    override suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput) =
        commit(action, if (id == null) "createEntry" else "editEntry") {
            val old = id?.let { key -> lookupEntry(key).toDomain() }
            val account = dao.accounts().map { it.toDomain() }.single { it.id == input.accountId }
            val category = dao.categories().map { it.toDomain() }.single { it.id == input.categoryId }
            require(category.direction == input.direction)
            val time = engine.time(input.local, old?.time?.zone?.let(ZoneId::of) ?: input.zone,
                old?.time?.offsetSeconds?.let(ZoneOffset::ofTotalSeconds))
            val sameCategory = old?.takeIf { it.categoryId == category.id }
            val row = Entry(id ?: 0, account.id, category.id, input.direction, engine.amount(input.amount),
                engine.label(input.note, 250, false).ifEmpty { null }, engine.inclusion(time, account.reference, input.inclusion),
                time, old?.takeIf { it.accountId == account.id }?.accountName ?: account.name,
                sameCategory?.categoryName ?: category.name, sameCategory?.categoryIcon ?: category.icon)
            if (id == null) dao.add(row.toEntity()) else {
                dao.update(row.toEntity())
                id
            }
        }

    override suspend fun deleteEntry(action: UUID, id: Long) = commit(action, "deleteEntry") {
        dao.delete(lookupEntry(id))
        id
    }
}
