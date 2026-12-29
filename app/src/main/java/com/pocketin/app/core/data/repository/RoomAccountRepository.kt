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

import com.pocketin.app.core.domain.repository.AccountRepository

internal class RoomAccountRepository(db: LedgerDatabase, private val engine: TransactionEngine,
    private val commit: IdempotentCommit) : AccountRepository {
    private val dao = db.ledger()

    override suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String,
        zone: ZoneId) = commit.run(action, "createAccount") {
        val name = engine.label(rawName, 60, true)
        val reference = engine.now(zone)
        dao.add(Account(kind = kind, name = name, nameKey = nameKey(name), opening = engine.amount(opening, true),
            reference = reference.epochMinute, zone = zone.id, offsetSeconds = reference.offsetSeconds).toEntity())
    }

    override suspend fun rename(action: UUID, id: Long, rawName: String) = commit.run(action, "rename") {
        val name = engine.label(rawName, 60, true)
        dao.update(dao.accounts().map { it.toDomain() }.single { it.id == id }.copy(name = name, nameKey = nameKey(name)).toEntity())
        id
    }

    override suspend fun correctOpening(action: UUID, id: Long, raw: String) = commit.run(action, "correctOpening") {
        dao.update(dao.accounts().map { it.toDomain() }.single { it.id == id }.copy(opening = engine.amount(raw, true)).toEntity())
        id
    }

}
