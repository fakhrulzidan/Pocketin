package com.pocketin.app.navigation

import com.pocketin.app.core.ui.component.SheetStatus
import com.pocketin.app.core.ui.state.resolve

import com.pocketin.app.core.designsystem.icon.CloseCrossIcon


import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import com.pocketin.app.feature.transactions.TransactionDetail
import com.pocketin.app.feature.transactions.TransactionForm
import com.pocketin.app.core.domain.model.Entry
import java.time.LocalDateTime
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.feature.accounts.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SheetHost(
    state: SheetUiState,
    ledger: LedgerSnapshot,
    money: (Long) -> String,
    hidden: Boolean,
    onViewAccountEntries: (Long) -> Unit,
    onOpenAccountEditor: (AccountDraft) -> Unit,
    onClose: () -> Unit,
    onChange: (Panel) -> Unit,
    onEdit: (Entry) -> Unit,
    onSave: () -> Unit,
    requiresInclusion: (Panel.Editor) -> Boolean,
    onTimeChange: (Panel.Editor, LocalDateTime) -> Unit,
) {
    val panel = state.panel ?: return
    val status = SheetStatus(state.dirty, state.busy, state.uncertain, state.error)
    when (panel) {
        is Panel.AccountForm -> return AccountFormSheet(
            panel.draft, ledger.accounts.firstOrNull { it.id == panel.draft.accountId },
            ledger.projection.balances[panel.draft.accountId], status, hidden,
            onChange = { onChange(Panel.AccountForm(it)) }, onClose = onClose, onSave = onSave,
        )
        is Panel.AccountDetail -> return AccountDetailSheet(
            ledger.accounts.firstOrNull { it.id == panel.id }, ledger.projection.balances[panel.id],
            money, status, onClose, onViewAccountEntries, onOpenAccountEditor,
        )
        else -> Unit
    }
    val focus = LocalFocusManager.current
    var discard by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }

    fun dismiss() {
        if (!state.busy && !state.uncertain) {
            if (state.dirty) discard = true else onClose()
        }
    }

    val isDirty by rememberUpdatedState(state.dirty)
    val isBusy by rememberUpdatedState(state.busy)
    val isUncertain by rememberUpdatedState(state.uncertain)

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
                    is Panel.AccountForm, is Panel.AccountDetail -> return@ModalBottomSheet
                    is Panel.Editor -> if (panel.draft.id == null) stringResource(R.string.record_entry) else stringResource(R.string.edit_entry)
                    is Panel.Detail -> ledger.entries.firstOrNull { it.id == panel.id }
                        ?.let { it.note ?: it.categoryName } ?: stringResource(R.string.entry_detail)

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
                        enabled = !state.busy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        CloseCrossIcon(
                            color = contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                when (panel) {
                    is Panel.AccountForm, is Panel.AccountDetail -> Unit
                    is Panel.Editor -> TransactionForm(
                        ledger,
                        panel.draft,
                        requiresInclusion(panel),
                        onChange = { onChange(Panel.Editor(it)) },
                        onTimeChange = { onTimeChange(panel, it) },
                        money = money
                    )

                    is Panel.Detail -> ledger.entries.firstOrNull { it.id == panel.id }
                        ?.let { row ->
                            TransactionDetail(
                                row,
                                money,
                                !state.busy,
                                { onEdit(row) },
                                { delete = true }
                            )
                        }
                }

                state.error?.let {
                    Text(it.resolve(), color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }

                if (panel is Panel.Editor || state.uncertain) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { focus.clearFocus(); onSave() },
                            enabled = !state.busy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                contentColor = onPrimaryColor
                            ),
                            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (state.busy) stringResource(R.string.saving)
                                else if (state.uncertain) stringResource(R.string.check_save)
                                else stringResource(R.string.save),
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

    SheetDialogs(discard, delete, { discard = false }, onClose, { delete = false }, onSave)
}
