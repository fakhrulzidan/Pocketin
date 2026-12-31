package com.pocketin.app.feature.transactions

import com.pocketin.app.core.designsystem.component.CustomDropdownField
import com.pocketin.app.core.ui.component.TransactionDirectionSelector

import com.pocketin.app.core.designsystem.icon.CheckMarkIcon

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.categoryIconResource
import com.pocketin.app.core.ui.format.label
import java.time.LocalDateTime

@Composable
internal fun TransactionForm(
    data: LedgerSnapshot,
    draft: TransactionDraft,
    requiresInclusion: Boolean,
    onChange: (TransactionDraft) -> Unit,
    onTimeChange: (LocalDateTime) -> Unit,
    money: (Long) -> String

) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val dividerColor = contentColor.copy(alpha = 0.28f)
    val mutedIconColor = contentColor.copy(alpha = 0.72f)

    TransactionDirectionSelector(draft.direction) { direction ->
        onChange(draft.copy(direction = direction, category = null))
    }

    UnderlineInputField(
        label = stringResource(R.string.amount_idr),
        value = draft.amount,
        onValueChange = { onChange(draft.copy(amount = it)) },
        numeric = true,
        textColor = contentColor,
        dividerColor = dividerColor,
        cursorColor = primaryColor
    )

    val selectedAccount = data.accounts.firstOrNull { it.id == draft.account }
    CustomDropdownField(
        label = stringResource(R.string.account),
        selectedKey = draft.account,
        selectedText = selectedAccount?.name ?: stringResource(R.string.pick_account),
        items = data.accounts,
        keyOf = { it.id },
        onSelect = { account ->
            if (account.id != draft.account) {
                onChange(draft.copy(account = account.id, inclusion = null))
            }
        },
        textColor = contentColor,
        dividerColor = dividerColor,
        accentColor = primaryColor,
        iconColor = mutedIconColor,
        itemContent = { account, isSelected ->
            AccountOption(account, isSelected, contentColor, data.projection.balances[account.id] ?: 0L, money)
        }
    )

    val categories = data.categories.filter { it.direction == draft.direction }
    val old = data.entries.find { it.id == draft.id && it.categoryId == draft.category }
    val currentCategory = categories.firstOrNull { it.id == draft.category }
    val selectedCategoryName = old?.categoryName
        ?: currentCategory?.name
        ?: stringResource(R.string.pick_category)

    CustomDropdownField(
        label = stringResource(R.string.category),
        selectedKey = draft.category,
        selectedText = selectedCategoryName,
        items = categories,
        keyOf = { it.id },
        onSelect = { category -> onChange(draft.copy(category = category.id)) },
        textColor = contentColor,
        dividerColor = dividerColor,
        accentColor = primaryColor,
        iconColor = mutedIconColor,
        leadingBadge = {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(contentColor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = 0.9f)) {
                    Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                        Glyph(categoryIconResource(old?.categoryIcon ?: currentCategory?.icon))
                    }
                }
            }
        },
        itemContent = { category, isSelected ->
            CategoryOption(category, isSelected, contentColor)
        }
    )

    UnderlineInputField(
        label = stringResource(R.string.optional_note),
        value = draft.note,
        onValueChange = { onChange(draft.copy(note = it)) },
        numeric = false,
        textColor = contentColor,
        dividerColor = dividerColor,
        cursorColor = primaryColor
    )

    TransactionDateTimeFields(draft.local, contentColor, dividerColor, mutedIconColor, onTimeChange)

    if (requiresInclusion) {
        val inclusionOptions = listOf(Inclusion.INCLUDED, Inclusion.NOT_INCLUDED)
        CustomDropdownField(
            label = stringResource(R.string.opening_question),
            selectedKey = draft.inclusion,
            selectedText = draft.inclusion?.label() ?: stringResource(R.string.pick_inclusion),
            items = inclusionOptions,
            keyOf = { it },
            onSelect = { onChange(draft.copy(inclusion = it)) },
            textColor = contentColor,
            dividerColor = dividerColor,
            accentColor = primaryColor,
            iconColor = mutedIconColor,
            itemContent = { inclusion, isSelected ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = inclusion.label(),
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor
                    )
                    if (isSelected) {
                        CheckMarkIcon(color = contentColor, modifier = Modifier.size(16.dp))
                    }
                }
            }
        )
    }
}
