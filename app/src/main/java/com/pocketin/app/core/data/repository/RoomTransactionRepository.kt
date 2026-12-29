package com.pocketin.app.core.data.repository

import com.pocketin.app.core.domain.ledger.TransactionEngine

import androidx.room.withTransaction
import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.*
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.local.mapper.*
import com.pocketin.app.core.domain.ledger.nameKey
import java.time.*
import java.util.UUID

import com.pocketin.app.core.domain.repository.TransactionRepository

internal class RoomTransactionRepository(db: LedgerDatabase, private val engine: TransactionEngine,
    private val commit: IdempotentCommit) : TransactionRepository {
    private val dao = db.ledger()

    private suspend fun lookupEntry(id: Long) =
        dao.entry(id) ?: throw NoSuchElementException("Transaction $id does not exist")

    override suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput) =
        commit.run(action, if (id == null) "createEntry" else "editEntry") {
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

    override suspend fun deleteEntry(action: UUID, id: Long) = commit.run(action, "deleteEntry") {
        dao.delete(lookupEntry(id))
        id
    }
}
