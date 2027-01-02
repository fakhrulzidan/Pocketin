package com.pocketin.app

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso
import com.pocketin.app.core.designsystem.theme.PocketinTheme
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.ui.state.FormSubmitState
import com.pocketin.app.feature.categories.CategoryDraft
import com.pocketin.app.feature.categories.CategoryEditor
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CategoryEditorBackTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun dirtyCategoryCanOnlyBeDeletedAfterDiscardingTheEdit() {
        val original = CategoryDraft(7, Direction.EXPENSE, "Transportasi", "bus")
        var state by mutableStateOf(FormSubmitState(original))
        var deleted = 0
        ui.setContent {
            PocketinTheme(false) {
                CategoryEditor(
                    state, used = false, storedName = original.name, isSystem = false,
                    onChange = { state = FormSubmitState(it, dirty = it != original) },
                    onClose = { state = FormSubmitState() }, onSave = {}, onDelete = { deleted++ },
                )
            }
        }
        ui.runOnIdle { state = FormSubmitState(original.copy(name = "Nama draf"), dirty = true) }
        Espresso.pressBack()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_title)).assertExists()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_dismiss)).performClick()
        ui.onNodeWithText(ui.activity.getString(R.string.delete_category)).performScrollTo().performClick()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_confirm)).performClick()

        ui.runOnIdle {
            assertEquals(0, deleted)
            state = FormSubmitState(original)
        }
        ui.onNodeWithText(ui.activity.getString(R.string.delete_category)).performScrollTo().performClick()
        ui.onNodeWithText(ui.activity.getString(R.string.delete_category_hint, original.name)).assertExists()
        ui.onNodeWithText(ui.activity.getString(R.string.delete_category)).performClick()
        ui.runOnIdle { assertEquals(1, deleted) }
    }
}
