package com.pocketin.app.core.domain.repository

import kotlinx.coroutines.flow.Flow
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface LedgerRepository : AccountRepository, CategoryRepository, TransactionRepository {
    fun observeSnapshot(): Flow<LedgerSnapshot>
    suspend fun snapshot(): LedgerSnapshot
    suspend fun result(action: UUID): Operation?
}
