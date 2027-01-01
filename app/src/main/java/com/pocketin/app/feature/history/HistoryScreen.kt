package com.pocketin.app.feature.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.component.MonthSwitcherRow
import com.pocketin.app.core.designsystem.component.MascotEmptyState
import com.pocketin.app.core.designsystem.component.EmptyStateAction
import com.pocketin.app.core.designsystem.component.SearchBar
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.matchingHistoryFilters
import com.pocketin.app.core.ui.component.Entries
import com.pocketin.app.feature.history.component.HistoryEmptyState
import com.pocketin.app.feature.history.component.HistoryFilter
import java.time.YearMonth

@Composable
internal fun HistoryScreen(
    ledger: LedgerSnapshot,
    state: HistoryUiState,
    hidden: Boolean,
    money: (Long) -> String,
    onMonthChange: (YearMonth) -> Unit,
    onEntry: (Long) -> Unit,
    onAccountChange: (Long?) -> Unit,
    onTypeChange: (Direction?) -> Unit,
    onQueryChange: (String) -> Unit,
    onReset: () -> Unit,
    onCreateAccount: () -> Unit,
    onRecord: (Direction?) -> Unit,
) {
    if (ledger.accounts.isEmpty()) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 112.dp, bottom = 112.dp)
        ) {
            MascotEmptyState(
                title = stringResource(R.string.history_no_accounts),
                subtitle = stringResource(R.string.history_no_accounts_hint),
                primary = EmptyStateAction(
                    stringResource(R.string.create_account),
                    onCreateAccount
                ),
            )
        }
        return
    }

    val monthRows = remember(ledger, state.month) { ledger.entriesForMonth(state.month) }
    val rows = remember(monthRows, state.accountId, state.direction, state.query) {
        monthRows.matchingHistoryFilters(state.accountId, state.direction, state.query)
    }
    val noMatches = rows.isEmpty() && state.hasFilters && monthRows.isNotEmpty()

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MonthSwitcherRow(month = state.month, onMonthChange = onMonthChange)
        SearchBar(query = state.query, onQueryChange = onQueryChange)
        HistoryFilter(
            type = state.direction,
            onTypeChange = onTypeChange,
            accounts = ledger.accounts.map { it.id to it.name },
            accountId = state.accountId,
            onAccountChange = onAccountChange,
        )
        if (rows.isEmpty()) {
            HistoryEmptyState(
                state = state,
                noMatches = noMatches,
                accountName = ledger.accounts.firstOrNull { it.id == state.accountId }?.name,
                onRecord = onRecord,
                onReset = onReset,
                onCurrentMonth = { onMonthChange(YearMonth.now()) },
            )
        } else {
            Entries(rows, money, hidden, onEntry)
        }
    }
}
