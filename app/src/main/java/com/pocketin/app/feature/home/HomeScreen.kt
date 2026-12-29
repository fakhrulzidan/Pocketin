package com.pocketin.app.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.feature.home.component.*
import com.pocketin.app.core.domain.model.CashFlow
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.component.Entries
import java.time.YearMonth
import kotlin.math.abs

@Composable
internal fun HomeScreen(
    ledger: LedgerSnapshot, month: YearMonth, dark: Boolean, hidden: Boolean,
    money: (Long) -> String, onMonthChange: (YearMonth) -> Unit,
    onAccounts: () -> Unit, onHistory: () -> Unit, onCreateAccount: () -> Unit,
    onAccount: (Long) -> Unit, onEntry: (Long) -> Unit,
    onToggleHidden: (() -> Unit)? = null,
) {
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeroBalanceAndAccounts(
            ledger = ledger,
            dark = dark,
            hidden = hidden,
            money = money,
            onAccounts = onAccounts,
            onCreateAccount = onCreateAccount,
            onAccount = onAccount,
            onToggleHidden = onToggleHidden
        )

        if (ledger.accounts.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaksi terakhir",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onHistory)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Lihat semua",
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onHistory)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                }
            }

            Entries(ledger.history(month, null, null, "").take(5), money, hidden, onEntry)

            Spacer(Modifier.height(2.dp))

            MonthSwitcherRow(title = "Arus kas", month = month, onMonthChange = onMonthChange)

            val flow = ledger.projection.months[month] ?: CashFlow(0, 0)
            val incomeText = formatSignedAmount(
                amount = abs(flow.income),
                sign = if (flow.income > 0L) "+" else "",
                hidden = hidden,
                money = money
            )
            val expenseText = formatSignedAmount(
                amount = abs(flow.expense),
                sign = if (flow.expense != 0L) "-" else "",
                hidden = hidden,
                money = money
            )
            val netText = formatSignedAmount(
                amount = abs(flow.net),
                sign = when {
                    flow.net > 0L -> "+"
                    flow.net < 0L -> "-"
                    else -> ""
                },
                hidden = hidden,
                money = money
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CashFlowTile(
                        label = "Pemasukan",
                        value = incomeText,
                        isIncome = true,
                        modifier = Modifier.weight(1f),
                        backgroundColor = if (dark) Color(0xFF1E4940) else Color(0xFFD3F0DC),
                        borderColor = if (dark) Color.White.copy(alpha = 0.06f) else Color.Transparent,
                        labelColor = if (dark) Color(0xFF8BE0BE) else Color(0xFF1F6649),
                        valueColor = if (dark) Color(0xFF8DF2C8) else Color(0xFF124A33)
                    )
                    CashFlowTile(
                        label = "Pengeluaran",
                        value = expenseText,
                        isIncome = false,
                        modifier = Modifier.weight(1f),
                        backgroundColor = if (dark) Color(0xFF473760) else Color(0xFFECE3FD),
                        borderColor = if (dark) Color.White.copy(alpha = 0.06f) else Color.Transparent,
                        labelColor = if (dark) Color(0xFFD8B8CF) else Color(0xFF6B3E70),
                        valueColor = if (dark) Color(0xFFF5B2BF) else Color(0xFF4E2354)
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        topStart = 8.dp,
                        topEnd = 8.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    ),
                    color = if (dark) Color(0xFF2B4B9F) else Color(0xFF254EAF),
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Arus kas bersih",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = netText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
