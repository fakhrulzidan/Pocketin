package com.pocketin.app.feature.home.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Month
import java.time.YearMonth

private val shortMonthsId = listOf(
    "Jan", "Feb", "Mar",
    "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep",
    "Okt", "Nov", "Des"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonthPickerBottomSheet(
    selectedMonth: YearMonth,
    maxMonth: YearMonth,
    onDismiss: () -> Unit,
    onSelect: (YearMonth) -> Unit
) {
    var displayYear by remember(selectedMonth) { mutableIntStateOf(selectedMonth.year) }
    val canGoNextYear = displayYear < maxMonth.year
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val containerColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val cellBorderColor = contentColor.copy(alpha = 0.35f)
    val cellBgColor = contentColor.copy(alpha = 0.04f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = containerColor,
        contentColor = contentColor,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilih bulan",
                    modifier = Modifier.weight(1f),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    PickerCloseIcon(
                        color = contentColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Navigasi tahun
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { displayYear -= 1 },
                    modifier = Modifier.size(36.dp)
                ) {
                    SwitcherChevronIcon(
                        isLeft = true,
                        color = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Text(
                    text = displayYear.toString(),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )

                IconButton(
                    onClick = { if (canGoNextYear) displayYear += 1 },
                    enabled = canGoNextYear,
                    modifier = Modifier.size(36.dp)
                ) {
                    SwitcherChevronIcon(
                        isLeft = false,
                        color = contentColor.copy(alpha = if (canGoNextYear) 1f else 0.3f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Grid 3x4 Bulan
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0 until 3) {
                            val index = row * 3 + col
                            val monthNumber = index + 1
                            val targetMonth = YearMonth.of(displayYear, Month.of(monthNumber))
                            val isSelected = targetMonth == selectedMonth
                            val isDisabled = targetMonth.isAfter(maxMonth)

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(
                                        enabled = !isDisabled,
                                        role = Role.Button
                                    ) { onSelect(targetMonth) },
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    isSelected -> primaryColor
                                    isDisabled -> cellBgColor.copy(alpha = 0.02f)
                                    else -> cellBgColor
                                },
                                contentColor = when {
                                    isSelected -> onPrimaryColor
                                    isDisabled -> contentColor.copy(alpha = 0.3f)
                                    else -> contentColor
                                },
                                border = if (isSelected) {
                                    null
                                } else {
                                    BorderStroke(
                                        1.dp,
                                        cellBorderColor.copy(alpha = if (isDisabled) 0.14f else 0.35f)
                                    )
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = shortMonthsId[index],
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = when {
                                            isSelected -> onPrimaryColor
                                            isDisabled -> contentColor.copy(alpha = 0.3f)
                                            else -> contentColor
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PickerCloseIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val strokeWidth = size.width * 0.12f
        val pad = size.width * 0.1f
        drawLine(
            color = color,
            start = Offset(pad, pad),
            end = Offset(size.width - pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width - pad, pad),
            end = Offset(pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}
