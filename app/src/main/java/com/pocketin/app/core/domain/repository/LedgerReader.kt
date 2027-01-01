package com.pocketin.app.core.domain.repository

import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.Operation
import java.util.UUID

interface LedgerReader {
    suspend fun snapshot(): LedgerSnapshot
}

interface OperationLookup {
    suspend fun result(action: UUID): Operation?
}
