package com.pocketin.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.navigation.Panel
import com.pocketin.app.navigation.SheetViewModel
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class CategoryRecoveryTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun addingCategoryFromEmptyEditorRetainsDraftAndRequiresSelection() {
        // This scenario intentionally removes seeded categories in an empty test install.
        assumeTrue(InstrumentationRegistry.getArguments().getString("categoryRecovery") == "true")
        val repo = (ui.activity.application as PocketinApplication).ledger
        val snapshot = runBlocking {
            val initial = repo.snapshot()
            assumeTrue(initial.accounts.isEmpty() && initial.entries.isEmpty() && initial.categories.size == 7)
            repo.createAccount(UUID.randomUUID(), AccountKind.CASH, "Tunai Uji", "100000", ZoneId.systemDefault())
            initial.categories.filter { it.direction == Direction.EXPENSE }.forEach {
                repo.deleteCategory(UUID.randomUUID(), it.id)
            }
            repo.snapshot()
        }
        val sheets = ViewModelProvider(ui.activity)[SheetViewModel::class.java]
        ui.runOnIdle { sheets.editor(snapshot) }
        ui.waitUntil(15000) { sheets.uiState.value.panel is Panel.Editor }
        ui.runOnIdle {
            val panel = sheets.uiState.value.panel as Panel.Editor
            sheets.change(Panel.Editor(panel.draft.copy(
                amount = "15000", note = "Makan uji", inclusion = Inclusion.NOT_INCLUDED,
            )))
        }
        val before = (sheets.uiState.value.panel as Panel.Editor).draft
        ui.onNodeWithText("Kelola kategori").performScrollTo().performClick()
        ui.onNodeWithText("Tambah kategori").performClick()
        ui.onNode(hasSetTextAction()).performTextInput("Makan baru")
        ui.onNodeWithText("Simpan kategori").performScrollTo().performClick()
        ui.waitUntil(15000) {
            ui.onAllNodesWithText("Simpan kategori").fetchSemanticsNodes().isEmpty() &&
                ui.onAllNodesWithText("Makan baru").fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithText("Kembali ke transaksi").performClick()
        ui.waitUntil(15000) { ui.onAllNodesWithText("Catat transaksi").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(before, (sheets.uiState.value.panel as Panel.Editor).draft)
        ui.activityRule.scenario.recreate()
        ui.waitUntil(15000) { ui.onAllNodesWithText("Catat transaksi").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(before, (sheets.uiState.value.panel as Panel.Editor).draft)
        assertNull((sheets.uiState.value.panel as Panel.Editor).draft.category)
    }
}
