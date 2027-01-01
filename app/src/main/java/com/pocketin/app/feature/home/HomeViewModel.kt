package com.pocketin.app.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.io.Serializable
import java.time.YearMonth

internal data class HomeUiState(val month: YearMonth) : Serializable

internal class HomeViewModel(private val savedState: SavedStateHandle) : ViewModel() {
    val uiState = savedState.getStateFlow("period", HomeUiState(YearMonth.now()))

    fun selectMonth(month: YearMonth) {
        savedState["period"] = HomeUiState(month)
    }
}
