package com.pocketin.app

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import com.pocketin.app.core.designsystem.theme.PocketinTheme
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Category
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.Projection
import com.pocketin.app.core.ui.component.SheetStatus
import com.pocketin.app.feature.transactions.TransactionDraft
import com.pocketin.app.feature.transactions.form.TransactionFormSheet
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TransactionSheetTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private val initial = TransactionDraft(null, 1, null, Direction.EXPENSE, "", "",
        LocalDateTime.of(2026, 1, 15, 10, 0), ZoneOffset.UTC, null)
    private var draft by mutableStateOf<TransactionDraft?>(initial)

    private fun render() {
        val ledger = LedgerSnapshot(
            listOf(Account(1, AccountKind.CASH, "Tunai", "tunai", 100, 0, "UTC", 0)),
            listOf(Category(2, Direction.INCOME, "Gaji", "gaji", "briefcase")),
            emptyList(), Projection(mapOf(1L to 100L), 100, emptyMap()),
        )
        ui.setContent {
            PocketinTheme(false) {
                draft?.let {
                    TransactionFormSheet(
                        ledger, it, SheetStatus(it != initial, false, false, null),
                        hidden = false, money = Long::toString, requiresInclusion = false,
                        onChange = { edited -> draft = edited }, onTimeChange = {},
                        onManageCategories = {}, onClose = { draft = null }, onSave = {},
                    )
                }
            }
        }
    }

    @Test fun anEmptyExpenseCategoryListStillLetsTheUserSelectAnIncomeCategory() {
        render()
        ui.onNodeWithText(ui.activity.getString(R.string.expense_category_empty)).assertExists()
        ui.onNodeWithText(ui.activity.getString(R.string.income)).performClick()
        ui.onNodeWithText(ui.activity.getString(R.string.pick_category)).performScrollTo().performClick()
        ui.onNode(hasText("Gaji") and hasClickAction() and hasAnyAncestor(isPopup())).performClick()
        ui.runOnIdle {
            assertEquals(Direction.INCOME, draft?.direction)
            assertEquals(2L, draft?.category)
        }
        ui.onNodeWithText("Gaji").assertExists()
    }

    @Test fun backPreservesTheEditedTransactionUntilTheUserDiscardsIt() {
        render()
        ui.runOnIdle { draft = initial.copy(amount = "7500", note = "Makan") }
        Espresso.pressBack()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_title)).assertExists()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_dismiss)).performClick()
        ui.onNode(hasSetTextAction() and hasText("7500")).assertExists()
        ui.onNode(hasSetTextAction() and hasText("Makan")).assertExists()

        Espresso.pressBack()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_confirm)).performClick()
        ui.onNode(hasSetTextAction()).assertDoesNotExist()
    }
}
