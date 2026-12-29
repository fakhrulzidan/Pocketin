package com.pocketin.app.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.pocketin.app.core.domain.model.LedgerSnapshot
import java.time.YearMonth
import com.pocketin.app.core.ui.component.Entries
import com.pocketin.app.core.designsystem.component.Period

@Composable
internal fun HistoryScreen(
    ledger: LedgerSnapshot, month: YearMonth, hidden: Boolean,
    money: (Long) -> String, onMonthChange: (YearMonth) -> Unit, onEntry: (Long) -> Unit
) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Period("Periode", month, onMonthChange)
        Entries(ledger.history(month, null, null, ""), money, hidden, onEntry)
    }
}
