package com.pocketin.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.UserPreferences
import com.pocketin.app.core.domain.repository.LedgerRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class LedgerUiState(val snapshot: LedgerSnapshot? = null, val readError: Boolean = false)

class LedgerViewModel(
    private val repository: LedgerRepository,
    val preferences: Flow<UserPreferences>,
) : ViewModel() {
    private val state = MutableStateFlow(LedgerUiState())
    val uiState = state.asStateFlow()
    val session = UUID.randomUUID()

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        try {
            reload()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            state.value = state.value.copy(readError = true)
        }
    }

    suspend fun reload(): LedgerSnapshot = repository.snapshot().also {
        state.value = LedgerUiState(snapshot = it)
    }
}
