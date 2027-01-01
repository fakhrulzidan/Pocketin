package com.pocketin.app.feature.home.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val indoLocale = Locale("id", "ID")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonthSwitcherRow(
    title: String,
    month: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    maxMonth: YearMonth = YearMonth.now()
) {
    var showPicker by remember { mutableStateOf(false) }
    val contentColor = MaterialTheme.colorScheme.onBackground
    val mutedColor = contentColor.copy(alpha = 0.72f)
    val canGoNext = month.isBefore(maxMonth)

    val monthName = month.month.getDisplayName(TextStyle.FULL, indoLocale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(indoLocale) else it.toString() }
    val subtitle = when {
        month == maxMonth -> "Bulan ini"
        month.isBefore(maxMonth) -> "Periode sebelumnya"
        else -> "Periode berikutnya"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { onMonthChange(month.minusMonths(1)) },
                modifier = Modifier.size(34.dp)
            ) {
                SwitcherChevronIcon(
                    isLeft = true,
                    color = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { showPicker = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = month.year.toString(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = mutedColor,
                        maxLines = 1
                    )
                }

                CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = 0.85f)) {
                    Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                        Glyph(R.drawable.saku_chevron_down)
                    }
                }
            }

            IconButton(
                onClick = { if (canGoNext) onMonthChange(month.plusMonths(1)) },
                enabled = canGoNext,
                modifier = Modifier.size(34.dp)
            ) {
                SwitcherChevronIcon(
                    isLeft = false,
                    color = contentColor.copy(alpha = if (canGoNext) 1f else 0.3f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }

    if (showPicker) {
        MonthPickerBottomSheet(
            selectedMonth = month,
            maxMonth = maxMonth,
            onDismiss = { showPicker = false },
            onSelect = { picked ->
                if (!picked.isAfter(maxMonth)) {
                    onMonthChange(picked)
                    showPicker = false
                }
            }
        )
    }
}

@Composable
internal fun SwitcherChevronIcon(
    isLeft: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = if (isLeft) {
            Path().apply {
                moveTo(w * 0.68f, h * 0.14f)
                lineTo(w * 0.28f, h * 0.50f)
                lineTo(w * 0.68f, h * 0.86f)
            }
        } else {
            Path().apply {
                moveTo(w * 0.32f, h * 0.14f)
                lineTo(w * 0.72f, h * 0.50f)
                lineTo(w * 0.32f, h * 0.86f)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
