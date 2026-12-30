package com.pocketin.app.feature.accounts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.domain.ledger.InputValidator
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.ui.format.formatRupiah

internal fun openingPreview(balance: Long, currentOpening: Long, input: String): Long? {
    val newOpening = try {
        InputValidator.amount(input, opening = true)
    } catch (_: IllegalArgumentException) {
        return null
    }
    val result = balance.toBigInteger() - currentOpening.toBigInteger() + newOpening.toBigInteger()
    return result.takeIf { it.bitLength() <= 63 }?.toLong()
}

@Composable
internal fun AccountEditForm(
    draft: AccountDraft,
    account: Account,
    balance: Long,
    canSeeAmount: Boolean,
    onReveal: () -> Unit,
    onChange: (AccountDraft) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (draft.edit == AccountEdit.RENAME) {
        AccountOutlinedField(
            stringResource(R.string.account_name), draft.name, { onChange(draft.copy(name = it)) },
            false, colors.onSurface, colors.surface, colors.outline, colors.primary,
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            stringResource(R.string.opening_correction_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.current_opening), style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant)
            Text(if (canSeeAmount) formatRupiah(account.opening) else "••••",
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        if (canSeeAmount) {
            AccountOutlinedField(
                stringResource(R.string.new_opening_idr),
                draft.opening,
                { onChange(draft.copy(opening = it)) },
                true,
                colors.onSurface,
                colors.surface,
                colors.outline,
                colors.primary,
            )
        } else {
            OutlinedButton(onClick = onReveal) { Text(stringResource(R.string.show_amount)) }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = colors.background,
            border = BorderStroke(1.dp, colors.outline),
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.balance_preview), style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant)
                Text(
                    text = if (canSeeAmount) openingPreview(balance, account.opening, draft.opening)
                        ?.let(::formatRupiah) ?: "—" else "••••",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}
