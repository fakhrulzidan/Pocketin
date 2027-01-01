package com.pocketin.app.core.designsystem.component

import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.testTag

@Composable internal fun Field(label: String, value: String, numeric: Boolean = false, set: (String) -> Unit) {
    TextField(value, set, Modifier.fillMaxWidth().testTag(label), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text))
}

@Composable internal fun <T> Picker(label: String, selected: String?, options: Map<T,String>, set: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().testTag(label)) {
            Text(label + " · " + (selected ?: stringResource(R.string.select)))
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, name) -> DropdownMenuItem(text = { Text(name) },
                onClick = { expanded = false; set(value) }) }
        }
    }
}
