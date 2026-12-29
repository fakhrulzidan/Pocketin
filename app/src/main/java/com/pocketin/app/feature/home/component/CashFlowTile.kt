package com.pocketin.app.feature.home.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun CashFlowTile(
    label: String,
    value: String,
    isIncome: Boolean,
    modifier: Modifier,
    backgroundColor: Color,
    borderColor: Color,
    labelColor: Color,
    valueColor: Color
) {
    val tileShape = if (isIncome) {
        RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 8.dp,
            bottomEnd = 20.dp,
            bottomStart = 8.dp
        )
    } else {
        RoundedCornerShape(
            topStart = 8.dp,
            topEnd = 20.dp,
            bottomEnd = 8.dp,
            bottomStart = 20.dp
        )
    }

    Surface(
        modifier = modifier,
        shape = tileShape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides labelColor) {
                    Box(
                        modifier = Modifier.size(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Glyph(
                            if (isIncome) R.drawable.saku_arrow_up_right
                            else R.drawable.saku_arrow_down_right
                        )
                    }
                }
                Text(
                    text = label,
                    fontSize = 13.sp,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun formatSignedAmount(
    amount: Long,
    sign: String,
    hidden: Boolean,
    money: (Long) -> String
): String {
    if (hidden) return money(amount)
    val base = money(amount).removePrefix("+").removePrefix("-")
    return "$sign$base"
}
