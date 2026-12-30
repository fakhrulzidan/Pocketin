package com.pocketin.app.core.designsystem.component


import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.designsystem.icon.Glyph
import java.time.Month
import java.time.YearMonth

private val shortMonthsId = intArrayOf(
    R.string.month_jan,
    R.string.month_feb,
    R.string.month_mar,
    R.string.month_apr,
    R.string.month_may,
    R.string.month_jun,
    R.string.month_jul,
    R.string.month_aug,
    R.string.month_sep,
    R.string.month_oct,
    R.string.month_nov,
    R.string.month_dec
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

    BottomSheetBase(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = containerColor,
        contentColor = contentColor,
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
                    text = stringResource(R.string.pick_month),
                    modifier = Modifier.weight(1f),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {

                    CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = 0.85f)) {
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_x)
                        }
                    }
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
                    CompositionLocalProvider(
                        LocalContentColor provides contentColor
                    ) {
                        Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_chevron_left)
                        }
                    }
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
                    CompositionLocalProvider(
                        LocalContentColor provides contentColor.copy(alpha = if (canGoNextYear) 1f else 0.3f)
                    ) {
                        Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_chevron_right)
                        }
                    }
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
                                        text = stringResource(shortMonthsId[index]),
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
