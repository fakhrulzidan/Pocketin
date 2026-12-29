package com.pocketin.app.core.domain.repository

import java.time.ZoneId
import java.util.UUID

import com.pocketin.app.core.domain.model.*

interface AccountRepository {
    suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long
    suspend fun rename(action: UUID, id: Long, rawName: String): Long
    suspend fun correctOpening(action: UUID, id: Long, raw: String): Long
}
