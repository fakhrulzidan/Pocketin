package com.pocketin.app.feature.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.io.Serializable
import java.time.YearMonth

internal data class HistoryUiState(val month: YearMonth) : Serializable

internal class HistoryViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    val uiState = savedState.getStateFlow("period", HistoryUiState(YearMonth.now()))

    fun selectMonth(month: YearMonth) {
        savedState["period"] = HistoryUiState(month)
    }
}
