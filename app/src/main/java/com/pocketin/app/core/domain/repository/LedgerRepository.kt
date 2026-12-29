package com.pocketin.app.core.domain.repository

import java.time.ZoneId
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface LedgerRepository : AccountRepository, CategoryRepository, TransactionRepository {
    suspend fun snapshot(): LedgerSnapshot
    suspend fun result(action: UUID): Operation?
}
