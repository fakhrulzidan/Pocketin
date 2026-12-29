package com.pocketin.app.feature.home.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun HeroBalanceAndAccounts(
    ledger: LedgerSnapshot,
    dark: Boolean,
    hidden: Boolean,
    money: (Long) -> String,
    onAccounts: () -> Unit,
    onCreateAccount: () -> Unit,
    onAccount: (Long) -> Unit,
    onToggleHidden: (() -> Unit)?
) {
    val cardInk = Color(0xFF2E2844)
    val accountsBg = if (dark) Color(0xFF342E56) else Color(0xFFEEEBFA)
    val accountsBorder =
        if (dark) Color.White.copy(alpha = 0.08f) else Color(0xFF292B76).copy(alpha = 0.08f)
    val accountsInk = if (dark) Color.White else Color(0xFF292B76)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        // Kartu peach miring di belakang sudut kanan atas kartu saldo
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = 8.dp)
                .padding(top = 6.dp)
                .fillMaxWidth(0.74f)
                .height(48.dp)
                .rotate(-3.5f)
                .background(Color(0xFFE58E81), RoundedCornerShape(18.dp))
        )

        // Layout kustom agar kartu Rekening menimpa bagian bawah kartu saldo tanpa menyisakan ruang kosong
        OverlappingCardsLayout(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            overlap = 18.dp,
            topHorizontalInset = 4.dp,
            topCard = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFBE5A1),
                    contentColor = cardInk
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total saldo terkini",
                                style = MaterialTheme.typography.bodySmall,
                                color = cardInk.copy(alpha = 0.78f)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = money(ledger.projection.total),
                                modifier = Modifier.testTag("total"),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = cardInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(cardInk.copy(alpha = 0.08f))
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
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(cardInk.copy(alpha = 0.08f))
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
                                CompositionLocalProvider(LocalContentColor provides cardInk) {
                                    Box(
                                        modifier = Modifier.size(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Glyph(
                                            if (hidden) R.drawable.saku_eye_off
                                            else R.drawable.saku_eye
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            bottomCard = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = accountsBg,
                    contentColor = accountsInk,
                    border = BorderStroke(1.dp, accountsBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Rekening",
                                modifier = Modifier.weight(1f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = accountsInk
                            )
                            if (ledger.accounts.size > 3) {
                                Text(
                                    text = "Lihat semua",
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(role = Role.Button, onClick = onAccounts)
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = accountsInk.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        if (ledger.accounts.isEmpty()) {
                            Text(
                                text = "Belum ada rekening",
                                fontWeight = FontWeight.Bold,
                                color = accountsInk
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Buat rekening pertama untuk mulai mencatat.",
                                fontSize = 13.sp,
                                color = accountsInk.copy(alpha = 0.8f)
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = onCreateAccount) { Text("Buat rekening") }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ledger.accounts.take(3).forEach { account ->
                                    val badgeColor = when (account.kind) {
                                        AccountKind.BANK -> Color(0xFFFBE5A1)
                                        AccountKind.CASH -> Color(0xFFBFEAD8)
                                        else -> Color(0xFFF6C7D4)
                                    }
                                    val iconRes = when (account.kind) {
                                        AccountKind.BANK -> R.drawable.saku_landmark
                                        AccountKind.CASH -> R.drawable.saku_banknote
                                        else -> R.drawable.saku_wallet
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onAccount(account.id) }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .background(
                                                        badgeColor,
                                                        RoundedCornerShape(7.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CompositionLocalProvider(LocalContentColor provides cardInk) {
                                                    Box(
                                                        Modifier.size(16.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Glyph(iconRes)
                                                    }
                                                }
                                            }
                                            Text(
                                                text = account.name,
                                                fontSize = 12.sp,
                                                color = accountsInk.copy(alpha = 0.88f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = money(ledger.projection.balances.getValue(account.id)),
                                            fontSize = 12.sp,
                                            letterSpacing = (-0.2).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accountsInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun OverlappingCardsLayout(
    modifier: Modifier = Modifier,
    overlap: androidx.compose.ui.unit.Dp,
    topHorizontalInset: androidx.compose.ui.unit.Dp,
    topCard: @Composable () -> Unit,
    bottomCard: @Composable () -> Unit
) {
    Layout(
        modifier = modifier,
        content = {
            topCard()
            bottomCard()
        }
    ) { measurables, constraints ->
        val insetPx = topHorizontalInset.roundToPx()
        val overlapPx = overlap.roundToPx()

        val topWidth = (constraints.maxWidth - insetPx * 2).coerceAtLeast(0)
        val topPlaceable = measurables[0].measure(
            constraints.copy(minWidth = topWidth, maxWidth = topWidth, minHeight = 0)
        )
        val bottomPlaceable = measurables[1].measure(
            constraints.copy(minHeight = 0)
        )

        val bottomY = (topPlaceable.height - overlapPx).coerceAtLeast(0)
        val totalWidth = maxOf(bottomPlaceable.width, topPlaceable.width + insetPx * 2)
        val totalHeight = maxOf(topPlaceable.height, bottomY + bottomPlaceable.height)

        layout(totalWidth, totalHeight) {
            topPlaceable.placeRelative(insetPx, 0)
            bottomPlaceable.placeRelative(0, bottomY)
        }
    }
}
