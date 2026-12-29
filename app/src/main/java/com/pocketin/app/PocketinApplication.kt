package com.pocketin.app

import com.pocketin.app.ledger.*
import android.app.Application
import java.time.Clock

class PocketinApplication : Application() {
    val engine = TransactionEngine(Clock.systemUTC())
    val preferences by lazy { FinancePreferences(this) }
    val ledger by lazy { LedgerRepository(LedgerDatabase.open(this), engine) }
}
