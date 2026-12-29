package com.pocketin.app.core.domain.repository

import kotlinx.coroutines.flow.Flow

import com.pocketin.app.core.domain.model.*

interface LedgerRepository : AccountRepository, CategoryRepository, TransactionRepository, LedgerReader, OperationLookup {
    fun observeSnapshot(): Flow<LedgerSnapshot>
}
