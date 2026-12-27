package com.pocketin.app.ledger

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import java.time.Clock
import kotlinx.coroutines.flow.map

private val Context.settings by preferencesDataStore(name = "settings")
enum class Theme { SYSTEM, LIGHT, DARK }
data class PreferencesState(val theme: Theme, val hidden: Boolean)

class FinancePreferences(context: Context) {
    private val store = context.applicationContext.settings
    private val theme = stringPreferencesKey("theme")
    private val hidden = booleanPreferencesKey("hidden")
    val state = store.data.map { PreferencesState(it[theme]?.let(Theme::valueOf) ?: Theme.SYSTEM, it[hidden] ?: false) }
    suspend fun setTheme(value: Theme) { store.edit { it[theme] = value.name } }
    suspend fun setHidden(value: Boolean) { store.edit { it[hidden] = value } }
}

class FinanceApplication : Application() {
    val preferences by lazy { FinancePreferences(this) }
    val ledger by lazy { LedgerRepository(LedgerDatabase.open(this), TransactionEngine(Clock.systemUTC())) }
}
