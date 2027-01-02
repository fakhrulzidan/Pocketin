package com.pocketin.app

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.key
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketin.app.core.data.local.LedgerDatabase
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Inclusion
import com.pocketin.app.di.AppContainer
import com.pocketin.app.di.PocketinViewModels
import com.pocketin.app.navigation.Panel
import com.pocketin.app.navigation.PocketinApp
import com.pocketin.app.navigation.SheetViewModel
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class CategoryRecoveryTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun addingCategoryFromEmptyEditorRetainsDraftAndRequiresSelection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java)
            .addCallback(LedgerDatabase.defaults).build()
        val app = AppContainer(context) { db }
        try {
            val snapshot = runBlocking {
                val repo = app.ledger
                repo.createAccount(UUID.randomUUID(), AccountKind.CASH, "Tunai Uji", "100000", ZoneId.systemDefault())
                repo.snapshot().categories.filter { it.direction == Direction.INCOME }.forEach {
                    repo.deleteCategory(UUID.randomUUID(), it.id)
                }
                repo.snapshot()
            }
            val sheets = render(app)
            ui.runOnIdle { sheets.editor(snapshot, initialDirection = Direction.INCOME) }
            ui.waitUntil(15000) { sheets.uiState.value.panel is Panel.Editor }
            ui.runOnIdle {
                val panel = sheets.uiState.value.panel as Panel.Editor
                sheets.change(Panel.Editor(panel.draft.copy(
                    amount = "15000", note = "Makan uji", inclusion = Inclusion.NOT_INCLUDED,
                )))
            }
            waitForDraftFields()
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
            waitForDraftFields()
            assertEquals(before, (sheets.uiState.value.panel as Panel.Editor).draft)

            ui.activityRule.scenario.recreate()
            val restoredSheets = render(app)
            waitForDraftFields()
            val restored = (restoredSheets.uiState.value.panel as Panel.Editor).draft
            assertEquals(before, restored)
            assertNull(restored.category)
        } finally {
            ui.activityRule.scenario.close()
            db.close()
        }
    }

    private fun render(app: AppContainer): SheetViewModel {
        lateinit var sheets: SheetViewModel
        ui.activityRule.scenario.onActivity { activity ->
            val models = PocketinViewModels(activity, app)
            sheets = models.sheets
            activity.setContent {
                key(models.ledger.session) {
                    PocketinApp(models.ledger, models.sheets, models.home, models.history, models.settings, models.categories)
                }
            }
        }
        return sheets
    }

    private fun waitForDraftFields() {
        val amountField = hasSetTextAction() and hasText("15000")
        val noteField = hasSetTextAction() and hasText("Makan uji")
        ui.waitUntil(15000) {
            ui.onAllNodes(amountField).fetchSemanticsNodes().size == 1 &&
                ui.onAllNodes(noteField).fetchSemanticsNodes().size == 1
        }
    }
}
