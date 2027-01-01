package com.pocketin.app.feature.history.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.theme.SakuColors
import com.pocketin.app.core.designsystem.component.CustomDropdownField
import com.pocketin.app.core.domain.model.Direction
import androidx.compose.ui.graphics.Color

@Composable
internal fun HistoryFilter(
    type: Direction?,
    onTypeChange: (Direction?) -> Unit,
    accounts: List<Pair<Long, String>>,
    accountId: Long?,
    onAccountChange: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val typeOptions: List<Pair<Direction?, String>> = listOf(
        null to stringResource(R.string.all_types),
        Direction.INCOME to stringResource(R.string.income),
        Direction.EXPENSE to stringResource(R.string.expense)
    )
    val accountOptions: List<Pair<Long?, String>> =
        listOf(null to stringResource(R.string.all_accounts)) + accounts

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(Modifier.weight(1f)) {
            FilterField(stringResource(R.string.type_label), typeOptions, type, onTypeChange)
        }
        Box(Modifier.weight(1f)) {
            FilterField(
                stringResource(R.string.account_label),
                accountOptions,
                accountId,
                onAccountChange
            )
        }
    }
}

@Composable
private fun <K> FilterField(
    label: String,
    options: List<Pair<K, String>>,
    selected: K,
    onSelect: (K) -> Unit
) {
    val textColor = MaterialTheme.colorScheme.onSurface


    CustomDropdownField(
        label = label,
        selectedKey = selected,
        selectedText = options.firstOrNull { it.first == selected }?.second.orEmpty(),
        items = options,
        keyOf = { it.first },
        onSelect = { onSelect(it.first) },
        textColor = textColor,
        dividerColor = MaterialTheme.colorScheme.outline,
        accentColor = MaterialTheme.colorScheme.primary,
        iconColor = textColor,
        outlined = true
    ) { item, isSelected ->
        Text(
            text = item.second,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
