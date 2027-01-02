package com.pocketin.app.feature.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.domain.model.Category
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.ui.format.categoryIconResource
import com.pocketin.app.core.ui.format.label
import kotlinx.coroutines.launch

@Composable
internal fun CategoriesRoute(
    ledger: LedgerSnapshot,
    model: CategoryViewModel,
    recoveryDirection: Direction?,
    onBack: () -> Unit,
) {
    val state by model.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.category_saved)
    val deletedMessage = stringResource(R.string.category_deleted)
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Glyph(R.drawable.saku_chevron_left, stringResource(R.string.navigate_back))
                }
                Text(
                    stringResource(R.string.category),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            if (recoveryDirection != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(Modifier
                        .fillMaxWidth()
                        .padding(12.dp)) {
                        Text(stringResource(R.string.category_recovery_hint))
                        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.resume_entry)) }
                    }
                }
            }
            Button(
                onClick = {
                    model.open(
                        CategoryDraft(
                            direction = recoveryDirection ?: Direction.EXPENSE
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(11.dp),
            ) {
                Glyph(R.drawable.saku_plus)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.add_category), fontWeight = FontWeight.Bold)
            }
            for (direction in listOf(Direction.EXPENSE, Direction.INCOME)) {
                CategoryGroup(
                    direction,
                    ledger.categories.filter { it.direction == direction },
                    model::edit
                )
            }
        }
        SnackbarHost(snackbar)
    }
    fun save() {
        model.save { draft, _, _ ->
            scope.launch { snackbar.showSnackbar(if (draft.deleting) deletedMessage else savedMessage) }
        }
    }
    val storedCategory = ledger.categories.firstOrNull { it.id == state.draft?.id }
    CategoryEditor(
        state = state,
        used = ledger.entries.any { it.categoryId == state.draft?.id },
        storedName = storedCategory?.name,
        isSystem = storedCategory?.isSystem == true,
        onChange = model::change,
        onClose = model::close,
        onSave = ::save,
        onDelete = {
            state.draft?.let { model.change(it.copy(deleting = true)) }
            save()
        },
    )
}

@Composable
private fun CategoryGroup(
    direction: Direction,
    categories: List<Category>,
    onEdit: (Category) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
            Text(
                direction.label(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Spacer(Modifier.height(6.dp))
            if (categories.isEmpty()) {
                Text(stringResource(R.string.category_empty), Modifier.padding(vertical = 10.dp))
            }
            categories.forEach { category ->
                HorizontalDivider(color = colors.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onEdit(category) }
                        .padding(end = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(colors.surfaceVariant, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(categoryIconResource(category.icon)),
                            null,
                            Modifier.size(15.dp),
                            tint = colors.secondary
                        )
                    }
                    Text(
                        category.name,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(painterResource(R.drawable.saku_chevron_right), null, Modifier.size(15.dp))
                }
            }
        }
    }
}
