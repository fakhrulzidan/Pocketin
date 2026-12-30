package com.pocketin.app.feature.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.pocketin.app.core.domain.model.Direction
import java.io.Serializable
import java.time.YearMonth

internal data class HistoryUiState(
    val month: YearMonth,
    val accountId: Long? = null,
    val direction: Direction? = null,
    val query: String = "",
) : Serializable {
    val hasFilters get() = accountId != null || direction != null || query.isNotBlank()
}

internal class HistoryViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    val uiState = savedState.getStateFlow("period", HistoryUiState(YearMonth.now()))

    fun showAccount(id: Long) {
        savedState["period"] = HistoryUiState(YearMonth.now(), id)
    }

    fun selectAccount(id: Long?) {
        savedState["period"] = uiState.value.copy(accountId = id)
    }

    fun selectDirection(direction: Direction?) {
        savedState["period"] = uiState.value.copy(direction = direction)
    }

    fun search(query: String) {
        savedState["period"] = uiState.value.copy(query = query)
    }

    fun resetFilters() {
        savedState["period"] = HistoryUiState(uiState.value.month)
    }

    fun selectMonth(month: YearMonth) {
        savedState["period"] = uiState.value.copy(month = month)
    }
}
