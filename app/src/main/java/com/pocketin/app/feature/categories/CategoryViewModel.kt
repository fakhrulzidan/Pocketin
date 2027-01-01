package com.pocketin.app.feature.categories

import androidx.lifecycle.SavedStateHandle
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Category
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.repository.CategoryInUseException
import com.pocketin.app.core.domain.repository.CategoryRepository
import com.pocketin.app.core.domain.repository.LedgerConstraintException
import com.pocketin.app.core.domain.repository.LedgerReader
import com.pocketin.app.core.domain.repository.OperationLookup
import com.pocketin.app.core.ui.state.FormSubmitViewModel
import com.pocketin.app.core.ui.state.UiText
import java.io.Serializable
import java.util.UUID
import kotlinx.coroutines.CoroutineScope

data class CategoryDraft(
    val id: Long? = null,
    val direction: Direction,
    val name: String = "",
    val icon: String = "tag",
    val deleting: Boolean = false,
) : Serializable

class CategoryViewModel(
    handle: SavedStateHandle,
    private val categories: CategoryRepository,
    reader: LedgerReader,
    lookup: OperationLookup,
    scope: CoroutineScope? = null,
) : FormSubmitViewModel<CategoryDraft>(handle, reader, lookup, scope) {
    fun edit(category: Category) = open(
        CategoryDraft(
            category.id, category.direction, category.name, category.icon,
        )
    )

    override fun fitsSavedState(draft: CategoryDraft) = fitsSavedText(draft.name, draft.icon)

    override suspend fun write(action: UUID, draft: CategoryDraft): Long =
        if (draft.deleting) categories.deleteCategory(action, requireNotNull(draft.id))
        else categories.saveCategory(action, draft.id, draft.direction, draft.name, draft.icon)

    override fun failureMessage(error: Exception): UiText? = when (error) {
        is CategoryInUseException -> UiText.Resource(R.string.category_in_use)
        is LedgerConstraintException -> UiText.Resource(R.string.error_duplicate_category)
        else -> super.failureMessage(error)
    }
}
