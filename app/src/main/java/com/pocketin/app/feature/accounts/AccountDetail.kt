package com.pocketin.app.feature.accounts

import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.ui.format.label
import java.time.Instant
import java.time.ZoneOffset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun AccountDetail(
    a: Account,
    balance: Long,
    money: (Long) -> String,
    onViewTransactions: (() -> Unit)? = null,
    onRename: (() -> Unit)? = null,
    onAdjustOpening: (() -> Unit)? = null
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val labelColor = contentColor.copy(alpha = 0.72f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val outlineBorder = contentColor.copy(alpha = 0.35f)

    val reference = Instant.ofEpochSecond(a.reference * 60)
        .atOffset(ZoneOffset.ofTotalSeconds(a.offsetSeconds))
    val idLocale = Locale("id", "ID")
    val formattedDate = reference.format(DateTimeFormatter.ofPattern("d MMM yyyy", idLocale))
        .replace(".", "")
    val formattedTime = reference.format(DateTimeFormatter.ofPattern("HH.mm", idLocale))

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Jenis rekening
        Text(
            text = a.kind.label(),
            fontSize = 14.sp,
            color = labelColor
        )

        // Saldo tercatat (besar)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.recorded_balance),
                fontSize = 13.sp,
                color = labelColor
            )
            Text(
                text = money(balance),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }

        // Baris detail rata kiri-kanan
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AccountDetailInfoRow(
                label = stringResource(R.string.opening_balance),
                value = money(a.opening),
                labelColor = labelColor,
                valueColor = contentColor
            )
            AccountDetailInfoRow(
                label = stringResource(R.string.reference_time),
                value = "$formattedDate · $formattedTime",
                labelColor = labelColor,
                valueColor = contentColor
            )
        }

        // Tombol aksi bertumpuk penuh
        if (onViewTransactions != null || onRename != null || onAdjustOpening != null) {
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                onViewTransactions?.let { onClick ->
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = onPrimaryColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.account_entries),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                onRename?.let { onClick ->
                    OutlinedButton(
                        onClick = onClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, outlineBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = contentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.rename_account),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                onAdjustOpening?.let { onClick ->
                    OutlinedButton(
                        onClick = onClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, outlineBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = contentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.correct_opening),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountDetailInfoRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = labelColor
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
