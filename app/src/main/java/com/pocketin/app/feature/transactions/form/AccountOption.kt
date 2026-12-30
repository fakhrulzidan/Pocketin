package com.pocketin.app.feature.transactions.form

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun AccountOption(
    account: Account,
    isSelected: Boolean,
    contentColor: Color,
    balance: Long,
    money: (Long) -> String
) {
    val badgeBg = when (account.kind) {
        AccountKind.BANK -> SakuColors.WalletPaper
        AccountKind.CASH -> SakuColors.CashBadge
        else -> SakuColors.WalletBadge
    }
    val iconRes = when (account.kind) {
        AccountKind.BANK -> R.drawable.saku_landmark
        AccountKind.CASH -> R.drawable.saku_banknote
        else -> R.drawable.saku_wallet
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(badgeBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides SakuColors.WalletInk) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    Glyph(iconRes)
                }
            }
        }
        Text(
            text = account.name,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = money(balance),
            fontSize = 13.sp,
            color = contentColor.copy(alpha = 0.78f),
            maxLines = 1
        )
    }
}
