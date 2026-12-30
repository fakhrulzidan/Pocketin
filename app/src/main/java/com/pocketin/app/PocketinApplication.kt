package com.pocketin.app

import android.app.Application
import com.pocketin.app.di.AppContainer

class PocketinApplication : Application() {
    internal val container by lazy { AppContainer(this) }
    val ledger get() = container.ledger
    val preferences get() = container.preferences
}
