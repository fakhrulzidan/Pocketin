package com.pocketin.app.feature.history.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.component.EmptyStateAction
import com.pocketin.app.core.designsystem.component.MascotEmptyState
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.ui.format.label
import com.pocketin.app.feature.history.HistoryUiState
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun HistoryEmptyState(
    state: HistoryUiState,
    noMatches: Boolean,
    accountName: String?,
    onRecord: (Direction?) -> Unit,
    onReset: () -> Unit,
    onCurrentMonth: () -> Unit,
) {
    val locale = Locale.forLanguageTag("id-ID")
    val month = state.month.month.getDisplayName(TextStyle.FULL, locale)
    val period = "$month ${state.month.year}"
    val modifier = Modifier.padding(top = 14.dp)
    if (noMatches) {
        val recordLabel = when (state.direction) {
            Direction.EXPENSE -> R.string.record_expense
            Direction.INCOME -> R.string.record_income
            null -> R.string.record_entry_shortcut
        }
        MascotEmptyState(
            title = stringResource(R.string.empty_filter_title),
            subtitle = filterSubtitle(
                state.query.trim(),
                state.direction?.label()?.lowercase(locale),
                accountName,
                period
            ),
            modifier = modifier,
            mascot = R.drawable.empty_state_filter,
            primary = EmptyStateAction(stringResource(R.string.history_reset), onReset),
            secondary = EmptyStateAction(stringResource(recordLabel)) { onRecord(state.direction) },
        )
    } else if (state.month == YearMonth.now()) {
        MascotEmptyState(
            title = stringResource(R.string.empty_wallet_title),
            subtitle = stringResource(R.string.history_current_empty, period),
            modifier = modifier,
            primary = EmptyStateAction(stringResource(R.string.record_entry)) { onRecord(null) },
        )
    } else {
        MascotEmptyState(
            title = stringResource(R.string.history_past_empty_title, month),
            subtitle = stringResource(R.string.history_past_empty, period),
            modifier = modifier,
            secondary = EmptyStateAction(
                stringResource(R.string.return_current_month),
                onCurrentMonth
            ),
        )
    }
}

@Composable
private fun filterSubtitle(
    query: String,
    direction: String?,
    account: String?,
    period: String
): String {
    if (query.isEmpty()) return when {
        direction != null && account != null -> stringResource(
            R.string.filter_empty_type_account,
            direction,
            account,
            period
        )

        direction != null -> stringResource(R.string.filter_empty_type, direction, period)
        account != null -> stringResource(R.string.filter_empty_account, account, period)
        else -> stringResource(R.string.filter_empty_period, period)
    }

    return when {
        direction != null && account != null -> stringResource(
            R.string.search_empty_type_account,
            query,
            direction,
            account,
            period
        )

        direction != null -> stringResource(R.string.search_empty_type, query, direction, period)
        account != null -> stringResource(R.string.search_empty_account, query, account, period)
        else -> stringResource(R.string.search_empty_period, query, period)
    }
}
