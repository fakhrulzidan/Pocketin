package com.pocketin.app.core.domain.repository

import com.pocketin.app.core.domain.model.Theme
import com.pocketin.app.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val state: Flow<UserPreferences>
    suspend fun setTheme(value: Theme)
    suspend fun setHidden(value: Boolean)
}
