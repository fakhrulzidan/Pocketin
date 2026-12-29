package com.pocketin.app.ledger

import java.time.ZoneId
import java.util.UUID

interface CoreFinanceLedger {
    suspend fun snapshot(): LedgerSnapshot
    suspend fun result(action: UUID): Operation?
    suspend fun createAccount(action: UUID, kind: AccountKind, rawName: String, opening: String, zone: ZoneId): Long
    suspend fun saveEntry(action: UUID, id: Long?, input: EntryInput): Long
    suspend fun deleteEntry(action: UUID, id: Long): Long
}
