package com.pocketin.app.navigation

import com.pocketin.app.feature.transactions.TransactionDetail
import com.pocketin.app.feature.transactions.TransactionForm
import com.pocketin.app.presentation.FinanceViewModel
import com.pocketin.app.presentation.Panel
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.feature.accounts.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SheetHost(
    model: FinanceViewModel,
    ledger: LedgerSnapshot,
    money: (Long) -> String
) {
    val panel = model.panel ?: return
    val focus = LocalFocusManager.current
    var discard by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }

    fun dismiss() {
        if (!model.busy && !model.uncertain) {
            if (model.dirty) discard = true else model.close()
        }
    }

    val isDirty by rememberUpdatedState(model.dirty)
    val isBusy by rememberUpdatedState(model.busy)
    val isUncertain by rememberUpdatedState(model.uncertain)

    val sheet = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            if (target == SheetValue.Hidden && (isDirty || isBusy || isUncertain)) {
                if (!isBusy && !isUncertain) discard = true
                false
            } else true
        }
    )

    val containerColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

    ModalBottomSheet(
        onDismissRequest = { dismiss() },
        sheetState = sheet,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = containerColor,
        contentColor = contentColor,
        dragHandle = null
    ) {
        key(panel::class) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val title = when (panel) {
                    is Panel.AccountForm -> "Buat rekening"
                    is Panel.Editor -> if (panel.id == null) "Catat transaksi" else "Edit transaksi"
                    is Panel.Detail -> ledger.entries.firstOrNull { it.id == panel.id }
                        ?.let { it.note ?: it.categoryName } ?: "Detail transaksi"

                    is Panel.AccountDetail -> ledger.accounts.firstOrNull { it.id == panel.id }?.name
                        ?: "Detail rekening"
                }

                // Header judul + tombol tutup ikon X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    IconButton(
                        onClick = { dismiss() },
                        enabled = !model.busy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        CloseCrossIcon(
                            color = contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                when (panel) {
                    is Panel.AccountForm -> AccountForm(panel, model::change)
                    is Panel.Editor -> TransactionForm(
                        ledger,
                        panel,
                        model.requiresInclusion(panel),
                        onChange = model::change,
                        onTimeChange = { model.changeTime(panel, it) },
                        money = money
                    )

                    is Panel.AccountDetail -> ledger.accounts.firstOrNull { it.id == panel.id }
                        ?.let { account ->
                            AccountDetail(
                                account,
                                ledger.projection.balances.getValue(account.id),
                                money
                            )
                        }

                    is Panel.Detail -> ledger.entries.firstOrNull { it.id == panel.id }
                        ?.let { row ->
                            TransactionDetail(
                                row,
                                money,
                                !model.busy,
                                { model.editor(row) },
                                { delete = true }
                            )
                        }
                }

                model.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }

                if (panel is Panel.AccountForm || panel is Panel.Editor || model.uncertain) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { focus.clearFocus(); model.save() },
                            enabled = !model.busy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                contentColor = onPrimaryColor
                            ),
                            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (model.busy) "Menyimpan…"
                                else if (model.uncertain) "Periksa status simpan"
                                else "Simpan",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (discard) AlertDialog(
        onDismissRequest = { discard = false },
        title = { Text("Buang perubahan?") },
        confirmButton = {
            TextButton(onClick = { discard = false; model.close() }) {
                Text("Buang perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = { discard = false }) {
                Text("Lanjut mengisi")
            }
        }
    )

    if (delete) AlertDialog(
        onDismissRequest = { delete = false },
        title = { Text("Hapus transaksi ini?") },
        text = { Text("Saldo dan arus kas akan dihitung kembali.") },
        confirmButton = {
            TextButton(onClick = { delete = false; model.save() }) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = { delete = false }) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun CloseCrossIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val strokeWidth = size.width * 0.12f
        val pad = size.width * 0.1f
        drawLine(
            color = color,
            start = Offset(pad, pad),
            end = Offset(size.width - pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width - pad, pad),
            end = Offset(pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}