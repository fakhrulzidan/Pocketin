package com.pocketin.app.core.domain.repository

import java.time.ZoneId
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface LedgerRepository {
    suspend fun snapshot(): LedgerSnapshot
    suspend fun result(action: UUID): Operation?
    suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long
    suspend fun rename(action: UUID, id: Long, rawName: String): Long
    suspend fun correctOpening(action: UUID, id: Long, raw: String): Long
    suspend fun saveCategory(action: UUID, id: Long?, direction: Direction, rawName: String, icon: String): Long
    suspend fun deleteCategory(action: UUID, id: Long): Long
    suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput): Long
    suspend fun deleteEntry(action: UUID, id: Long): Long
}
