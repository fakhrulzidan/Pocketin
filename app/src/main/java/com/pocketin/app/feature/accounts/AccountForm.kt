package com.pocketin.app.feature.accounts

import com.pocketin.app.core.designsystem.icon.CheckMarkIcon
import com.pocketin.app.core.designsystem.component.CustomDropdownField


import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.ui.res.stringResource

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.label

@Composable
internal fun AccountForm(
    panel: AccountDraft,
    onChange: (AccountDraft) -> Unit
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val mutedColor = contentColor.copy(alpha = 0.72f)
    val fieldBg = contentColor.copy(alpha = 0.06f)
    val fieldBorder = contentColor.copy(alpha = 0.35f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Jenis rekening (Outlined custom dropdown)
        CustomDropdownField(
            label = stringResource(R.string.account_type),
            selectedKey = panel.kind,
            selectedText = panel.kind?.label() ?: stringResource(R.string.pick_account_type),
            items = AccountKind.entries,
            keyOf = { it },
            onSelect = { onChange(panel.copy(kind = it)) },
            textColor = contentColor,
            dividerColor = fieldBorder,
            accentColor = primaryColor,
            iconColor = mutedColor,
            outlined = true,
            outlinedBackground = fieldBg,
        ) { kind, isSelected ->
            val badgeBg = when (kind) {
                AccountKind.BANK -> SakuColors.WalletPaper
                AccountKind.CASH -> SakuColors.CashBadge
                else -> SakuColors.WalletBadge
            }
            val iconRes = when (kind) {
                AccountKind.BANK -> R.drawable.saku_landmark
                AccountKind.CASH -> R.drawable.saku_banknote
                else -> R.drawable.saku_wallet
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(badgeBg, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides SakuColors.WalletInk
                    ) {
                        Box(
                            Modifier.size(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph(iconRes)
                        }
                    }
                }

                Text(
                    text = kind.label(),
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isSelected) {
                    CheckMarkIcon(
                        color = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 2. Nama rekening
        AccountOutlinedField(
            label = stringResource(R.string.account_name),
            value = panel.name,
            onValueChange = { onChange(panel.copy(name = it)) },
            numeric = false,
            textColor = contentColor,
            fieldBg = fieldBg,
            fieldBorder = fieldBorder,
            cursorColor = primaryColor
        )

        // 3. Saldo awal (Rp) + Helper text
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AccountOutlinedField(
                label = stringResource(R.string.opening_idr),
                value = panel.opening,
                onValueChange = { onChange(panel.copy(opening = it)) },
                numeric = true,
                textColor = contentColor,
                fieldBg = fieldBg,
                fieldBorder = fieldBorder,
                cursorColor = primaryColor
            )
            Text(
                text = stringResource(R.string.opening_hint),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = mutedColor
            )
        }
    }
}

@Composable
internal fun AccountOutlinedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    numeric: Boolean,
    textColor: Color,
    fieldBg: Color,
    fieldBorder: Color,
    cursorColor: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(fieldBg)
                .border(1.dp, fieldBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                keyboardOptions = if (numeric) {
                    KeyboardOptions(keyboardType = KeyboardType.Number)
                } else {
                    KeyboardOptions.Default
                },
                cursorBrush = SolidColor(cursorColor),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
