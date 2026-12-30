package com.pocketin.app.feature.transactions.form

import com.pocketin.app.core.designsystem.component.FormFieldLabel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun UnderlineInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    numeric: Boolean,
    textColor: Color,
    dividerColor: Color,
    cursorColor: Color,
    error: Int? = null,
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
        HorizontalDivider(thickness = 1.dp, color = if (error != null) MaterialTheme.colorScheme.error else dividerColor)
        TransactionFieldError(error)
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
internal fun TransactionFieldError(error: Int?) {
    if (error != null) Text(
        stringResource(error),
        modifier = Modifier.padding(top = 4.dp),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
    )
}
