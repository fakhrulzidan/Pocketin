package com.pocketin.app.feature.accounts

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.presentation.Panel
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.label

@Composable
internal fun AccountForm(
    panel: Panel.AccountForm,
    onChange: (Panel.AccountForm) -> Unit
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
        AccountKindDropdown(
            label = "Jenis rekening",
            selectedKind = panel.kind,
            onSelect = { onChange(panel.copy(kind = it)) },
            textColor = contentColor,
            fieldBg = fieldBg,
            fieldBorder = fieldBorder,
            accentColor = primaryColor
        )

        // 2. Nama rekening
        AccountOutlinedField(
            label = "Nama rekening",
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
                label = "Saldo awal (Rp)",
                value = panel.opening,
                onValueChange = { onChange(panel.copy(opening = it)) },
                numeric = true,
                textColor = contentColor,
                fieldBg = fieldBg,
                fieldBorder = fieldBorder,
                cursorColor = primaryColor
            )
            Text(
                text = "Saldo saat mulai mencatat. Rp0 boleh diisi. Saldo awal tidak dihitung sebagai pemasukan.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = mutedColor
            )
        }
    }
}

@Composable
private fun AccountOutlinedField(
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

@Composable
private fun AccountKindDropdown(
    label: String,
    selectedKind: AccountKind?,
    onSelect: (AccountKind) -> Unit,
    textColor: Color,
    fieldBg: Color,
    fieldBorder: Color,
    accentColor: Color
) {
    var expanded by remember { mutableStateOf(false) }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var triggerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "accountKindChevron"
    )

    val popupBg = Color(0xFF2C2847)
    val popupBorder = Color(0xFF4C559A)
    val selectedRowBg = Color(0xFF403B63)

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
                .onGloballyPositioned { coords ->
                    triggerWidthPx = coords.size.width
                    triggerHeightPx = coords.size.height
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fieldBg)
                    .border(
                        width = 1.dp,
                        color = if (expanded) accentColor else fieldBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedKind?.label() ?: "Pilih jenis rekening",
                    modifier = Modifier.weight(1f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                CompositionLocalProvider(LocalContentColor provides textColor.copy(alpha = 0.78f)) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(chevronRotation),
                        contentAlignment = Alignment.Center
                    ) {
                        Glyph(R.drawable.saku_chevron_down)
                    }
                }
            }

            if (expanded) {
                val gapPx = with(density) { 8.dp.roundToPx() }
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, triggerHeightPx + gapPx),
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(focusable = true)
                ) {
                    Surface(
                        modifier = Modifier.width(with(density) { triggerWidthPx.toDp() }),
                        shape = RoundedCornerShape(16.dp),
                        color = popupBg,
                        border = BorderStroke(1.dp, popupBorder),
                        shadowElevation = 14.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AccountKind.entries.forEach { kind ->
                                val isSelected = kind == selectedKind
                                val badgeBg = when (kind) {
                                    AccountKind.BANK -> Color(0xFFFBE5A1)
                                    AccountKind.CASH -> Color(0xFFBFEAD8)
                                    else -> Color(0xFFF6C7D4)
                                }
                                val iconRes = when (kind) {
                                    AccountKind.BANK -> R.drawable.saku_landmark
                                    AccountKind.CASH -> R.drawable.saku_banknote
                                    else -> R.drawable.saku_wallet
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) selectedRowBg else Color.Transparent)
                                        .clickable {
                                            expanded = false
                                            onSelect(kind)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(badgeBg, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CompositionLocalProvider(
                                            LocalContentColor provides Color(0xFF2E2844)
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
                                        color = textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (isSelected) {
                                        AccountCheckIcon(
                                            color = textColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountCheckIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.52f)
            lineTo(w * 0.40f, h * 0.76f)
            lineTo(w * 0.84f, h * 0.24f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
