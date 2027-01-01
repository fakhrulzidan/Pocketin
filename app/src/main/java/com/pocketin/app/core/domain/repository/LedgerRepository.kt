package com.pocketin.app.core.domain.repository

import java.time.ZoneId
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface LedgerRepository {
    suspend fun snapshot(): LedgerSnapshot
    suspend fun result(action: UUID): Operation?
    suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long
    suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput): Long
    suspend fun deleteEntry(action: UUID, id: Long): Long
}
