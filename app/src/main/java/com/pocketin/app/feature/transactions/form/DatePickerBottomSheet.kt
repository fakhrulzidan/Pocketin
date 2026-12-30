package com.pocketin.app.feature.transactions.form

import com.pocketin.app.core.designsystem.component.BottomSheetBase


import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.designsystem.icon.Glyph
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

private val idLocale = Locale("id", "ID")
private val dayHeaders = intArrayOf(
    R.string.weekday_mon,
    R.string.weekday_tue,
    R.string.weekday_wed,
    R.string.weekday_thu,
    R.string.weekday_fri,
    R.string.weekday_sat,
    R.string.weekday_sun
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerBottomSheet(
    selectedDate: LocalDate,
    maxDate: LocalDate = LocalDate.now(),
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    var tempDate by remember(selectedDate) { mutableStateOf(selectedDate) }
    var displayMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val containerColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val mutedColor = contentColor.copy(alpha = 0.5f)
    val pillBg = contentColor.copy(alpha = 0.08f)

    val maxMonth = YearMonth.from(maxDate)
    val canGoNextMonth = displayMonth.isBefore(maxMonth)

    val monthLabel = displayMonth.month.getDisplayName(java.time.format.TextStyle.FULL, idLocale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(idLocale) else it.toString() }
    val shortMonthSelected =
        tempDate.month.getDisplayName(java.time.format.TextStyle.SHORT, idLocale)
            .replace(".", "")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(idLocale) else it.toString() }

    val shortcuts = listOf(
        stringResource(R.string.today) to maxDate,
        stringResource(R.string.yesterday) to maxDate.minusDays(1),
        stringResource(R.string.two_days_ago) to maxDate.minusDays(2)
    )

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.pick_date),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            // Pintasan tanggal
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shortcuts.forEach { (label, date) ->
                    val isSelected = tempDate == date
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(role = Role.Button) {
                                tempDate = date
                                displayMonth = YearMonth.from(date)
                            },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) primaryColor else pillBg,
                        contentColor = if (isSelected) onPrimaryColor else contentColor
                    ) {
                        Text(
                            text = label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Navigasi bulan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable { displayMonth = displayMonth.minusMonths(1) },
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalContentColor provides contentColor.copy(1f)) {
                        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_chevron_left)
                        }
                    }
                }

                Text(
                    text = "$monthLabel ${displayMonth.year}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(pillBg.copy(alpha = if (canGoNextMonth) 0.08f else 0.03f))
                        .clickable(enabled = canGoNextMonth) {
                            displayMonth = displayMonth.plusMonths(1)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = if (canGoNextMonth) 1f else 0.25f)) {
                        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_chevron_right)
                        }
                    }
                }
            }

            // Header hari
            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeaders.forEach { day ->
                    Text(
                        text = stringResource(day),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = mutedColor
                    )
                }
            }

            // Grid tanggal
            val firstDayOfMonth = displayMonth.atDay(1)
            val startOffset = firstDayOfMonth.dayOfWeek.value - 1 // Senin = 0 .. Minggu = 6
            val daysInMonth = displayMonth.lengthOfMonth()
            val totalCells = startOffset + daysInMonth
            val rows = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNumber = cellIndex - startOffset + 1
                            if (dayNumber in 1..daysInMonth) {
                                val cellDate = displayMonth.atDay(dayNumber)
                                val isSelected = cellDate == tempDate
                                val isDisabled = cellDate.isAfter(maxDate)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) primaryColor else Color.Transparent)
                                            .clickable(
                                                enabled = !isDisabled,
                                                role = Role.Button
                                            ) { tempDate = cellDate },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = when {
                                                isSelected -> onPrimaryColor
                                                isDisabled -> contentColor.copy(alpha = 0.28f)
                                                else -> contentColor
                                            }
                                        )
                                    }
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Tombol konfirmasi
            Button(
                onClick = { onConfirm(tempDate) },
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
                    text = stringResource(
                        R.string.confirm_date,
                        tempDate.dayOfMonth.toString(),
                        shortMonthSelected
                    ),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
