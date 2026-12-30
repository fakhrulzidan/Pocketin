package com.pocketin.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pocketin.app.R

internal data class EmptyStateAction(val label: String, val run: () -> Unit)

@Composable
internal fun MascotEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    @DrawableRes mascot: Int = R.drawable.empty_state,
    primary: EmptyStateAction? = null,
    secondary: EmptyStateAction? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(mascot), null, Modifier.size(width = 144.dp, height = 124.dp))
        Spacer(Modifier.height(16.dp))
        Text(
            title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        primary?.let {
            Spacer(Modifier.height(16.dp))
            EmptyStateButton(it, Modifier.widthIn(min = 196.dp))
        }
        secondary?.let {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = it.run) { Text(it.label, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
internal fun InlineMascotEmptyState(title: String, subtitle: String, action: EmptyStateAction) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(painterResource(R.drawable.empty_state), null, Modifier.size(82.dp, 72.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    subtitle, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                EmptyStateButton(action)
            }
        }
    }
}

@Composable
private fun EmptyStateButton(action: EmptyStateAction, modifier: Modifier = Modifier) {
    Button(onClick = action.run, modifier = modifier.heightIn(min = 48.dp), shape = CircleShape) {
        Text(action.label, fontWeight = FontWeight.Bold)
    }
}
