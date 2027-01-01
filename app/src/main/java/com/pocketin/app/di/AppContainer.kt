package com.pocketin.app.di

import android.content.Context
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.data.preferences.DataStorePreferencesRepository
import com.pocketin.app.core.data.repository.RoomLedgerRepository
import com.pocketin.app.core.domain.ledger.TransactionEngine
import java.time.Clock

internal class AppContainer(
    context: Context,
    openDatabase: (Context) -> LedgerDatabase = { LedgerDatabase.open(it) },
) {
    private val appContext = context.applicationContext
    val engine = TransactionEngine(Clock.systemUTC())
    val preferences by lazy { DataStorePreferencesRepository(appContext) }
    val ledger by lazy { RoomLedgerRepository(openDatabase(appContext), engine) }
}
