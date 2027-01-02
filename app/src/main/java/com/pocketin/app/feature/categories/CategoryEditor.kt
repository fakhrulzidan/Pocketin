package com.pocketin.app.feature.categories

import com.pocketin.app.core.designsystem.component.BottomSheetBase
import com.pocketin.app.core.designsystem.component.DeleteConfirmation
import com.pocketin.app.core.designsystem.component.DiscardConfirmation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.component.TransactionDirectionSelector
import com.pocketin.app.core.ui.format.categoryIcons
import com.pocketin.app.core.ui.format.label
import com.pocketin.app.core.ui.state.FormSubmitState
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.core.ui.state.resolve

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryEditor(
    state: FormSubmitState<CategoryDraft>,
    used: Boolean,
    storedName: String?,
    isSystem: Boolean,
    onChange: (CategoryDraft) -> Unit,
    onClose: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val draft = state.draft ?: return
    var discard by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }
    val latest by rememberUpdatedState(state)
    val showingDelete by rememberUpdatedState(delete && storedName != null && !used && !isSystem)
    fun dismiss() {
        if (latest.busy || latest.uncertain || discard) return
        if (showingDelete) delete = false
        else if (latest.dirty) discard = true
        else onClose()
    }

    val sheet = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            when {
                target != SheetValue.Hidden -> true
                latest.busy || latest.uncertain || discard || showingDelete -> false
                latest.dirty -> {
                    discard = true
                    false
                }
                else -> true
            }
        },
    )
    val colors = MaterialTheme.colorScheme
    val nameError = state.error == UiText.Resource(R.string.error_duplicate_category)
    BottomSheetBase(
        onDismissRequest = ::dismiss,
        sheetState = sheet,
        cornerRadius = 24.dp,
        containerColor = colors.background,
        contentColor = colors.onBackground,
    ) {
        val title =
            stringResource(if (draft.id == null) R.string.add_category else R.string.edit_category)
        if (discard) {
            DiscardConfirmation(title, onContinue = { discard = false }, onDiscard = {
                discard = false
                onClose()
            })
            return@BottomSheetBase
        }
        if (showingDelete && storedName != null) {
            DeleteConfirmation(
                title = stringResource(R.string.delete_category_confirm),
                message = stringResource(R.string.delete_category_hint, storedName),
                actionLabel = stringResource(R.string.delete_category),
                onCancel = { delete = false },
                onConfirm = { delete = false; onDelete() },
            )
            return@BottomSheetBase
        }
        val editable = !state.busy && !state.uncertain && !draft.deleting
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(if (draft.id == null) R.string.add_category else R.string.edit_category),
                    Modifier.weight(1f), style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = ::dismiss, enabled = !state.busy && !state.uncertain) {
                    Glyph(R.drawable.saku_x, stringResource(android.R.string.cancel))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.category_name),
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { onChange(draft.copy(name = it)) },
                    enabled = editable && !isSystem,
                    singleLine = true,
                    isError = nameError,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        errorContainerColor = colors.surface,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (nameError) Text(
                    stringResource(R.string.error_duplicate_category),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }
            if (draft.id == null) {
                TransactionDirectionSelector(
                    draft.direction,
                    stringResource(R.string.type),
                    editable
                ) {
                    onChange(draft.copy(direction = it))
                }
            } else {
                Text(
                    stringResource(R.string.category_type_value, draft.direction.label()),
                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant
                )
            }
            Text(
                stringResource(R.string.category_icons),
                style = MaterialTheme.typography.labelLarge
            )
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                categoryIcons.chunked(4).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { icon ->
                            val selected = draft.icon == icon.key
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .selectable(selected, editable, Role.RadioButton) {
                                        onChange(draft.copy(icon = icon.key))
                                    },
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) colors.primary else colors.surface,
                                contentColor = if (selected) colors.onPrimary else colors.onSurface,
                                border = if (selected) null else BorderStroke(1.dp, colors.outline),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Glyph(icon.drawable, stringResource(icon.label))
                                }
                            }
                        }
                    }
                }
            }
            if (!nameError) state.error?.let { Text(it.resolve(), color = colors.error) }
            Button(
                onClick = onSave,
                enabled = !state.busy && (state.uncertain || !draft.deleting || !used),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    stringResource(
                        when {
                            state.busy -> R.string.saving
                            state.uncertain -> R.string.check_save
                            draft.deleting -> R.string.retry
                            else -> R.string.save_category
                        }
                    ), fontWeight = FontWeight.Bold
                )
            }
            if (isSystem || (draft.id != null && used)) {
                Text(
                    stringResource(if (isSystem) R.string.category_system else R.string.category_in_use),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            } else if (storedName != null && editable) {
                OutlinedButton(
                    onClick = { if (latest.dirty) discard = true else delete = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                ) { Text(stringResource(R.string.delete_category)) }
            }
        }
    }
}
