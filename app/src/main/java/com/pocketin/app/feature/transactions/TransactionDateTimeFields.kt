package com.pocketin.app.feature.transactions

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.ui.format.label
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
internal fun TransactionDateTimeFields(
    time: LocalDateTime, textColor: Color, dividerColor: Color, iconColor: Color,
    onTimeChange: (LocalDateTime) -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val dateText = time.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    val timeText = time.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        UnderlinePickerField(
            label = stringResource(R.string.date),
            value = dateText,
            trailingIconRes = R.drawable.saku_calendar,
            textColor = textColor,
            dividerColor = dividerColor,
            iconColor = iconColor,
            modifier = Modifier.weight(1f),
            onClick = { showDatePicker = true }
        )

        UnderlinePickerField(
            label = stringResource(R.string.time),
            value = timeText,
            trailingIconRes = R.drawable.saku_clock,
            textColor = textColor,
            dividerColor = dividerColor,
            iconColor = iconColor,
            modifier = Modifier.weight(1f),
            onClick = { showTimePicker = true }
        )
    }

    if (showDatePicker) {
        DatePickerBottomSheet(
            selectedDate = time.toLocalDate(),
            maxDate = LocalDate.now(),
            onDismiss = { showDatePicker = false },
            onConfirm = { pickedDate ->
                onTimeChange(LocalDateTime.of(pickedDate, time.toLocalTime()))
                showDatePicker = false
            }
        )
    }

    if (showTimePicker) {
        TimePickerBottomSheet(
            selectedTime = time.toLocalTime(),
            onDismiss = { showTimePicker = false },
            onConfirm = { pickedTime ->
                onTimeChange(LocalDateTime.of(time.toLocalDate(), pickedTime))
                showTimePicker = false
            }
        )
    }
}
