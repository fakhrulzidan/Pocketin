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

import android.database.sqlite.SQLiteConstraintException
import com.pocketin.app.core.domain.repository.LedgerConstraintException

internal class IdempotentCommit(private val db: LedgerDatabase, private val engine: TransactionEngine) {
    private val dao = db.ledger()

    suspend fun run(action: UUID, kind: String, mutation: suspend () -> Long): Long = try {
        db.withTransaction {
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
    } catch (e: SQLiteConstraintException) {
        throw LedgerConstraintException(e)
    }
}
