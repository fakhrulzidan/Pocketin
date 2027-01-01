package com.pocketin.app.feature.transactions

import com.pocketin.app.core.designsystem.theme.expenseRowInk

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.label
import com.pocketin.app.core.ui.format.localLabel

@Composable
internal fun TransactionDetail(
    row: Entry,
    money: (Long) -> String,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val labelColor = contentColor.copy(alpha = 0.72f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val deleteTextColor = MaterialTheme.colorScheme.expenseRowInk
    val deleteBorderColor = contentColor.copy(alpha = 0.35f)

    val isIncome = row.direction == Direction.INCOME
    val sign = if (isIncome) "+" else "−"

    val categoryIcon = when (row.categoryIcon) {
        "utensils" -> R.drawable.saku_utensils
        "bus" -> R.drawable.saku_bus
        "shopping_bag" -> R.drawable.saku_shopping_bag
        "briefcase" -> R.drawable.saku_briefcase
        "gift" -> R.drawable.saku_gift
        "banknote" -> R.drawable.saku_banknote
        else -> R.drawable.saku_tag
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Nominal besar
        Text(
            text = "$sign${money(row.amount)}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )

        // Baris detail 2 kolom
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailRow(
                label = stringResource(R.string.type),
                value = row.direction.label(),
                labelColor = labelColor,
                valueColor = contentColor
            )
            DetailRow(
                label = stringResource(R.string.account),
                value = row.accountName,
                labelColor = labelColor,
                valueColor = contentColor
            )

            // Baris Kategori dengan ikon di atas teks
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = stringResource(R.string.category),
                    modifier = Modifier.weight(0.42f),
                    fontSize = 14.sp,
                    color = labelColor
                )
                Column(
                    modifier = Modifier.weight(0.58f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                        Box(
                            modifier = Modifier.size(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph(categoryIcon)
                        }
                    }
                    Text(
                        text = row.categoryName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }

            DetailRow(
                label = stringResource(R.string.date_time),
                value = row.localLabel(),
                labelColor = labelColor,
                valueColor = contentColor
            )

            row.note?.let { noteText ->
                DetailRow(
                    label = stringResource(R.string.note),
                    value = noteText,
                    labelColor = labelColor,
                    valueColor = contentColor
                )
            }

            if (row.inclusion != Inclusion.AFTER_REFERENCE) {
                DetailRow(
                    label = stringResource(R.string.inclusion),
                    value = row.inclusion.label(),
                    labelColor = labelColor,
                    valueColor = contentColor
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Tombol aksi bertumpuk penuh
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onEdit,
                enabled = enabled,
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
                    text = stringResource(R.string.edit_entry),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onDelete,
                enabled = enabled,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, deleteBorderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = deleteTextColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(R.string.delete_entry),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = deleteTextColor
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.42f),
            fontSize = 14.sp,
            color = labelColor
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.58f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
