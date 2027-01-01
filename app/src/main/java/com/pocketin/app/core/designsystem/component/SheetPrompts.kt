package com.pocketin.app.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun SheetPromptHeader(title: String, onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onClose) { Glyph(R.drawable.saku_x, stringResource(R.string.cancel)) }
    }
}

@Composable
internal fun DeleteConfirmation(
    title: String,
    message: String,
    actionLabel: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SheetPromptHeader(title, onCancel)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onCancel, modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, colors.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onBackground),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) { Text(stringResource(R.string.cancel)) }
            Button(
                onClick = onConfirm, modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) { Text(actionLabel, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
internal fun DiscardConfirmation(title: String, onContinue: () -> Unit, onDiscard: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SheetPromptHeader(title, onContinue)
        Text(stringResource(R.string.discard_title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.discard_hint), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onContinue, modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(stringResource(R.string.discard_dismiss), fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onDiscard, modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(stringResource(R.string.discard_confirm))
        }
    }
}
