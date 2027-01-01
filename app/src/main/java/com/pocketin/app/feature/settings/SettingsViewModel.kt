package com.pocketin.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketin.app.core.domain.repository.PreferencesRepository
import com.pocketin.app.core.domain.model.Theme
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val preferences: PreferencesRepository) : ViewModel() {
    private val saveError = MutableStateFlow(false)
    val themeSaveError = saveError.asStateFlow()

    fun selectTheme(theme: Theme) {
        viewModelScope.launch {
            try {
                preferences.setTheme(theme)
                saveError.value = false
            } catch (e: IOException) {
                saveError.value = true
            }
        }
    }
}
