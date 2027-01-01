package com.pocketin.app.feature.transactions

import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimePickerBottomSheet(
    selectedTime: LocalTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit
) {
    var pickedHour by remember(selectedTime) { mutableIntStateOf(selectedTime.hour) }
    var pickedMinute by remember(selectedTime) { mutableIntStateOf(selectedTime.minute) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val containerColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val highlightBg = contentColor.copy(alpha = 0.12f)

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
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.pick_time),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            // Preview angka besar jam : menit
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeDisplayBox(
                    value = pickedHour.toString().padStart(2, '0'),
                    bgColor = highlightBg,
                    textColor = primaryColor
                )
                Text(
                    text = ":",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                TimeDisplayBox(
                    value = pickedMinute.toString().padStart(2, '0'),
                    bgColor = highlightBg,
                    textColor = primaryColor
                )
            }

            // Roda putar (Wheel picker)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                // Bar highlight di tengah
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(highlightBg, RoundedCornerShape(14.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WheelColumn(
                        range = 0..23,
                        initialValue = pickedHour,
                        onValueChange = { pickedHour = it },
                        activeColor = primaryColor,
                        inactiveColor = contentColor.copy(alpha = 0.4f),
                        modifier = Modifier.width(88.dp)
                    )
                    Spacer(Modifier.width(24.dp))
                    WheelColumn(
                        range = 0..59,
                        initialValue = pickedMinute,
                        onValueChange = { pickedMinute = it },
                        activeColor = primaryColor,
                        inactiveColor = contentColor.copy(alpha = 0.4f),
                        modifier = Modifier.width(88.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Tombol simpan jam
            Button(
                onClick = { onConfirm(LocalTime.of(pickedHour, pickedMinute)) },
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
                    text = stringResource(R.string.save_time),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TimeDisplayBox(value: String, bgColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .width(86.dp)
            .height(64.dp)
            .background(bgColor, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WheelColumn(
    range: IntRange,
    initialValue: Int,
    onValueChange: (Int) -> Unit,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    val items = remember(range) { range.toList() }
    val itemHeight = 44.dp
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (initialValue - range.first).coerceIn(0, items.lastIndex)
    )
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val currentIndex by remember {
        derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, items.lastIndex) }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { it.coerceIn(0, items.lastIndex) }
            .distinctUntilChanged()
            .collect { idx -> onValueChange(items[idx]) }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = itemHeight * 2), // 2 item padding atas & bawah (total 5 terlihat)
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.height(itemHeight * 5)
    ) {
        items(items.size) { index ->
            val distance = kotlin.math.abs(index - currentIndex)
            val isSelected = distance == 0
            val textColor = when (distance) {
                0 -> activeColor
                1 -> inactiveColor.copy(alpha = 0.85f)
                else -> inactiveColor.copy(alpha = 0.45f)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = items[index].toString().padStart(2, '0'),
                    fontSize = if (isSelected) 20.sp else 17.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor
                )
            }
        }
    }
}
