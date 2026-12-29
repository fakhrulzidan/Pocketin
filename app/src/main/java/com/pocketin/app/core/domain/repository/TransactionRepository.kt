package com.pocketin.app.core.domain.repository

import java.time.ZoneId
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface TransactionRepository {
    suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput): Long
    suspend fun deleteEntry(action: UUID, id: Long): Long
}
