package com.pocketin.app.core.designsystem.component

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.ui.res.stringResource

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun <T, K> CustomDropdownField(
    label: String,
    selectedKey: K?,
    selectedText: String,
    items: List<T>,
    keyOf: (T) -> K,
    onSelect: (T) -> Unit,
    textColor: Color,
    dividerColor: Color,
    accentColor: Color,
    iconColor: Color,
    leadingBadge: (@Composable () -> Unit)? = null,
    outlined: Boolean = false,
    outlinedBackground: Color = Color.Transparent,
    itemContent: @Composable (item: T, isSelected: Boolean) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var triggerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "dropdownChevron"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val popupBg = if (isDark) SakuColors.PickerSurface else MaterialTheme.colorScheme.surface
    val popupBorder = if (isDark) SakuColors.PickerBorder else dividerColor
    val selectedRowBg = if (isDark) SakuColors.PickerSelected else accentColor.copy(alpha = 0.12f)

    Column(modifier = Modifier.fillMaxWidth()) {
        FormFieldLabel(label)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingBadge != null) {
                leadingBadge()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { coords ->
                        triggerWidthPx = coords.size.width
                        triggerHeightPx = coords.size.height
                    }
            ) {
                val boxed = outlined || expanded
                val shape = RoundedCornerShape(12.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (boxed) {
                                Modifier
                                    .clip(shape)
                                    .background(if (outlined) outlinedBackground else Color.Transparent)
                                    .border(1.dp, if (expanded) accentColor else dividerColor, shape)
                            } else Modifier
                        )
                        .clickable { expanded = !expanded }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (boxed) 12.dp else 0.dp,
                                vertical = if (outlined) 14.dp else 10.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedText,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        CompositionLocalProvider(LocalContentColor provides iconColor) {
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
                    if (!boxed) {
                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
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
                            modifier = Modifier
                                .width(with(density) { triggerWidthPx.toDp() })
                                .heightIn(max = 260.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = popupBg,
                            border = BorderStroke(1.dp, popupBorder),
                            shadowElevation = 14.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (items.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.no_options),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        fontSize = 14.sp,
                                        color = textColor.copy(alpha = 0.6f)
                                    )
                                } else {
                                    items.forEach { item ->
                                        val isSelected = keyOf(item) == selectedKey
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (isSelected) selectedRowBg else Color.Transparent
                                                )
                                                .clickable {
                                                    expanded = false
                                                    onSelect(item)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            itemContent(item, isSelected)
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
}
