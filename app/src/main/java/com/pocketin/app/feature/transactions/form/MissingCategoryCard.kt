package com.pocketin.app.feature.transactions.form

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Direction

@Composable
internal fun MissingCategoryCard(direction: Direction, enabled: Boolean, onManage: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(
                    if (direction == Direction.EXPENSE) R.string.expense_category_empty
                    else R.string.income_category_empty
                ), style = MaterialTheme.typography.titleSmall
            )
            Text(
                stringResource(R.string.category_recovery_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onManage,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(stringResource(R.string.manage_categories))
            }
        }
    }
}
