package com.pocketin.app.feature.accounts

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.format.label
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun AccountsScreen(
    ledger: LedgerSnapshot,
    money: (Long) -> String,
    onCreateAccount: () -> Unit,
    onAccount: (Long) -> Unit,
    hidden: Boolean = false,
    onToggleHidden: (() -> Unit)? = null
) {
    val contentColor = MaterialTheme.colorScheme.onBackground
    val mutedColor = contentColor.copy(alpha = 0.68f)
    val cardBg = MaterialTheme.colorScheme.surface
    val cardBorder = contentColor.copy(alpha = 0.08f)
    val iconBadgeBg = contentColor.copy(alpha = 0.12f)

    val heroBg = SakuColors.AccountsHero
    val heroInk = SakuColors.WalletInk
    val heroPillBg = heroInk.copy(alpha = 0.10f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(top = 6.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Hero Card Total Saldo Terkini
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 148.dp),
            shape = RoundedCornerShape(24.dp),
            color = heroBg,
            contentColor = heroInk
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Dekorasi lingkaran lembut di sisi kanan kartu
                Canvas(modifier = Modifier.matchParentSize()) {
                    val centerX = size.width * 0.88f
                    val centerY = size.height * 0.82f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.16f),
                        radius = size.height * 1.15f,
                        center = Offset(centerX, centerY)
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.04f),
                        radius = size.height * 0.90f,
                        center = Offset(centerX + 16f, centerY + 10f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f),
                        radius = size.height * 0.65f,
                        center = Offset(centerX + 36f, centerY + 28f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.total_balance),
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            color = heroInk.copy(alpha = 0.78f)
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .then(
                                    if (onToggleHidden != null) {
                                        Modifier.clickable(
                                            role = Role.Button,
                                            onClick = onToggleHidden
                                        )
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CompositionLocalProvider(LocalContentColor provides heroInk) {
                                Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                    Glyph(
                                        if (hidden) R.drawable.saku_eye_off
                                        else R.drawable.saku_eye
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = money(ledger.projection.total),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = heroInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = heroPillBg,
                            contentColor = heroInk
                        ) {
                            Text(
                                text = pluralStringResource(R.plurals.active_accounts, ledger.accounts.size, ledger.accounts.size),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = heroInk
                            )
                        }

                        Text(
                            text = stringResource(R.string.currency_idr),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = heroInk.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // 2. Section Header: Semua rekening + Tambah rekening
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.all_accounts),
                    modifier = Modifier.weight(1f),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onCreateAccount)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                        Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_plus)
                        }
                    }
                    Text(
                        text = stringResource(R.string.add_account),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor
                    )
                }
            }

            // 3. Daftar Kartu Rekening
            if (ledger.accounts.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder)
                ) {
                    Text(
                        text = stringResource(R.string.accounts_empty),
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp,
                        color = mutedColor
                    )
                }
            } else {
                ledger.accounts.forEach { account ->
                    val iconRes = when (account.kind) {
                        AccountKind.BANK -> R.drawable.saku_landmark
                        AccountKind.CASH -> R.drawable.saku_banknote
                        else -> R.drawable.saku_wallet
                    }
                    val balance = ledger.projection.balances.getValue(account.id)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) { onAccount(account.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(iconBadgeBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CompositionLocalProvider(
                                    LocalContentColor provides contentColor.copy(alpha = 0.9f)
                                ) {
                                    Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                                        Glyph(iconRes)
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = account.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = account.kind.label(),
                                    fontSize = 12.sp,
                                    color = mutedColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = money(balance),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
