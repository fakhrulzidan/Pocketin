package com.pocketin.app.core.data.preferences

import android.content.Context
import com.pocketin.app.core.domain.model.Theme
import com.pocketin.app.core.domain.model.UserPreferences
import com.pocketin.app.core.domain.repository.PreferencesRepository
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.settings by preferencesDataStore(name = "settings")
class DataStorePreferencesRepository(context: Context) : PreferencesRepository {
    private val store = context.applicationContext.settings
    private val theme = stringPreferencesKey("theme")
    private val hidden = booleanPreferencesKey("hidden")
    override val state = store.data.map { UserPreferences(it[theme]?.let(Theme::valueOf) ?: Theme.SYSTEM, it[hidden] ?: false) }
    override suspend fun setTheme(value: Theme) { store.edit { it[theme] = value.name } }
    override suspend fun setHidden(value: Boolean) { store.edit { it[hidden] = value } }
}
