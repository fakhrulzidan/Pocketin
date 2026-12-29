package com.pocketin.app.ledger

import android.app.Application
import java.time.Clock

class FinanceApplication : Application() {
    val engine = TransactionEngine(Clock.systemUTC())
    val preferences by lazy { FinancePreferences(this) }
    val ledger by lazy { LedgerRepository(LedgerDatabase.open(this), engine) }
}
