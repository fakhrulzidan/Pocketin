package com.pocketin.app

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.history.HistoryViewModel
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodViewModelTest {
    @Test fun historyBoundsAndRestoresAnOversizedQueryWithoutSplittingCharacters() {
        val handle = SavedStateHandle()
        val model = HistoryViewModel(handle)
        val character = "\uD83D\uDE00"
        model.search(character.repeat(500_000))

        assertEquals(character.repeat(250), model.uiState.value.query)
        assertEquals(character.repeat(250), HistoryViewModel(handle).uiState.value.query)
    }

    @Test fun historyFiltersRestoreTogetherAndResetKeepsMonth() {
        val handle = SavedStateHandle()
        val month = YearMonth.of(2025, 12)
        val history = HistoryViewModel(handle)
        history.selectMonth(month)
        history.search("Makan")
        history.selectAccount(42)
        history.selectDirection(Direction.EXPENSE)

        val restored = HistoryViewModel(handle)
        assertEquals("Makan", restored.uiState.value.query)
        assertEquals(42L, restored.uiState.value.accountId)
        assertEquals(Direction.EXPENSE, restored.uiState.value.direction)
        restored.resetFilters()
        assertEquals(month, restored.uiState.value.month)
        assertEquals(false, restored.uiState.value.hasFilters)
    }

    @Test fun openingHistoryFromAccountStartsWithOnlyThatFilter() {
        val history = HistoryViewModel(SavedStateHandle())
        history.search("Makan")
        history.selectDirection(Direction.EXPENSE)
        history.showAccount(42)

        assertEquals(YearMonth.now(), history.uiState.value.month)
        assertEquals(42L, history.uiState.value.accountId)
        assertEquals("", history.uiState.value.query)
        assertEquals(null, history.uiState.value.direction)
    }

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
