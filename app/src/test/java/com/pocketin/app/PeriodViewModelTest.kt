package com.pocketin.app

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.history.HistoryViewModel
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodViewModelTest {
    @Test fun selectedPeriodsAreIndependentAndRestorable() {
        val homeState = SavedStateHandle()
        val historyState = SavedStateHandle()
        val homeMonth = YearMonth.of(2025, 12)
        val historyMonth = YearMonth.of(2026, 1)

        HomeViewModel(homeState).selectMonth(homeMonth)
        HistoryViewModel(historyState).selectMonth(historyMonth)

        assertEquals(homeMonth, HomeViewModel(homeState).uiState.value.month)
        assertEquals(historyMonth, HistoryViewModel(historyState).uiState.value.month)
    }
}
