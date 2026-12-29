package com.pocketin.app.core.domain.repository

import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.Operation
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.flow.Flow

interface LedgerRepository : TransactionRepository {
    fun observeSnapshot(): Flow<LedgerSnapshot>
    suspend fun snapshot(): LedgerSnapshot
    suspend fun result(action: UUID): Operation?
    suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long
}
