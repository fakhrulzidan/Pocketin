package com.pocketin.app.core.data.repository

import com.pocketin.app.core.domain.ledger.TransactionEngine

import androidx.room.withTransaction
import androidx.room.invalidationTrackerFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.pocketin.app.core.domain.model.*
import com.pocketin.app.core.domain.repository.*
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.local.mapper.*
import com.pocketin.app.core.domain.ledger.nameKey
import java.time.*
import java.util.UUID

class RoomLedgerRepository private constructor(
    private val db: LedgerDatabase,
    private val engine: TransactionEngine,
    commit: IdempotentCommit,
) : LedgerRepository,
    AccountRepository by RoomAccountRepository(db, engine, commit),
    CategoryRepository by RoomCategoryRepository(db, engine, commit),
    TransactionRepository by RoomTransactionRepository(db, engine, commit) {

    constructor(db: LedgerDatabase, engine: TransactionEngine) : this(db, engine, IdempotentCommit(db, engine))

    private val dao = db.ledger()

    override fun observeSnapshot() = db.invalidationTrackerFlow("Account", "Category", "Entry")
        .map { snapshot() }
        .distinctUntilChanged()

    override suspend fun snapshot(): LedgerSnapshot = db.withTransaction {
        val accounts = dao.accounts().map { it.toDomain() }
        val entries = dao.entries().map { it.toDomain() }
        LedgerSnapshot(accounts, dao.categories().map { it.toDomain() }, entries, engine.project(accounts, entries))
    }

    override suspend fun result(action: UUID) = db.withTransaction { dao.result(action.toString())?.toDomain() }

}
