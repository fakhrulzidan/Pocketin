package com.pocketin.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.UserPreferences
import com.pocketin.app.core.domain.repository.LedgerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class LedgerUiState(val snapshot: LedgerSnapshot? = null, val readError: Boolean = false)

class LedgerViewModel(
    private val repository: LedgerRepository,
    val preferences: Flow<UserPreferences>,
    scope: CoroutineScope? = null,
) : ViewModel() {
    private val state = MutableStateFlow(LedgerUiState())
    val uiState = state.asStateFlow()
    val session = UUID.randomUUID()

    private val workScope = scope ?: viewModelScope
    private var observer: Job? = null

    init { refresh() }

    internal fun publishCommitted(snapshot: LedgerSnapshot) {
        observer?.cancel()
        observer = null
        state.value = LedgerUiState(snapshot)
        refresh()
    }

    fun refresh() {
        if (observer?.isActive == true) return
        state.value = state.value.copy(readError = false)
        observer = workScope.launch {
            repository.observeSnapshot()
                .catch { failure ->
                    if (failure !is Exception) throw failure
                    state.value = state.value.copy(readError = true)
                }
                .collect { state.value = LedgerUiState(snapshot = it) }
        }
    }
}
