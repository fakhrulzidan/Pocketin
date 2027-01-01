package com.pocketin.app.core.ui.component

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.ui.res.stringResource

import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.label
import com.pocketin.app.core.ui.format.localLabel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R

@Composable
internal fun Entries(
    rows: List<Entry>,
    money: (Long) -> String,
    hidden: Boolean,
    onEntry: (Long) -> Unit
) {
    val contentColor = MaterialTheme.colorScheme.onBackground
    val mutedColor = contentColor.copy(alpha = 0.68f)
    val badgeBg = contentColor.copy(alpha = 0.12f)
    val dividerColor = contentColor.copy(alpha = 0.12f)

    if (rows.isEmpty()) {
        Text(
            text = stringResource(R.string.period_empty),
            modifier = Modifier.padding(vertical = 12.dp),
            fontSize = 14.sp,
            color = mutedColor
        )
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        rows.forEachIndexed { index, row ->
            val icon = when (row.categoryIcon) {
                "utensils" -> R.drawable.saku_utensils
                "bus" -> R.drawable.saku_bus
                "shopping_bag" -> R.drawable.saku_shopping_bag
                "briefcase" -> R.drawable.saku_briefcase
                "gift" -> R.drawable.saku_gift
                "banknote" -> R.drawable.saku_banknote
                else -> R.drawable.saku_tag
            }

            val isIncome = row.direction == Direction.INCOME
            val amountColor = if (isIncome) SakuColors.IncomeRowInk else SakuColors.ExpenseRowInk
            val sign = when {
                hidden -> ""
                isIncome -> "+"
                else -> "−"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEntry(row.id) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Badge ikon bulat
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = 0.88f)) {
                        Box(
                            modifier = Modifier.size(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph(icon)
                        }
                    }
                }

                // Judul & subtitle
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = row.note ?: row.categoryName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.entry_metadata, row.localLabel(), row.accountName, row.direction.label()),
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedColor,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Nominal kanan
                Text(
                    text = "$sign${money(row.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1
                )
            }

            if (index < rows.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = dividerColor)
            }
        }
    }
}
