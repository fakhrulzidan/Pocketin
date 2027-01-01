package com.pocketin.app.feature.transactions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.label

@Composable
internal fun FormFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
internal fun UnderlineInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    numeric: Boolean,
    textColor: Color,
    dividerColor: Color,
    cursorColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        FormFieldLabel(label)
        Spacer(Modifier.height(10.dp))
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        HorizontalDivider(thickness = 1.dp, color = dividerColor)
    }
}

@Composable
internal fun UnderlinePickerField(
    label: String,
    value: String,
    trailingIconRes: Int,
    textColor: Color,
    dividerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick)
    ) {
        FormFieldLabel(label)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                modifier = Modifier.weight(1f),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1
            )
            CompositionLocalProvider(LocalContentColor provides iconColor) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    Glyph(trailingIconRes)
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = dividerColor)
    }
}

@Composable
internal fun CheckMarkIcon(color: Color, modifier: Modifier = Modifier) {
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
