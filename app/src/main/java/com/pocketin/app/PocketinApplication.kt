package com.pocketin.app

import com.pocketin.app.core.domain.ledger.TransactionEngine

import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.repository.RoomLedgerRepository

import com.pocketin.app.core.data.preferences.DataStorePreferencesRepository
import android.app.Application
import java.time.Clock

class PocketinApplication : Application() {
    val engine = TransactionEngine(Clock.systemUTC())
    val preferences by lazy { DataStorePreferencesRepository(this) }
    val ledger by lazy { RoomLedgerRepository(LedgerDatabase.open(this), engine) }
}
