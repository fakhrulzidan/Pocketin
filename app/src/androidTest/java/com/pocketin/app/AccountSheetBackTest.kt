package com.pocketin.app

import androidx.activity.ComponentActivity
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso
import com.pocketin.app.core.designsystem.theme.PocketinTheme
import com.pocketin.app.core.domain.model.Account
import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.ui.component.SheetStatus
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountEdit
import com.pocketin.app.feature.accounts.AccountFormSheet
import org.junit.Rule
import org.junit.Test

class AccountSheetBackTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun backKeepsTheChangedAccountSheetVisibleUntilDiscardIsConfirmed() {
        val account = Account(1, AccountKind.CASH, "Tunai", "tunai", 100, 0, "UTC", 0)
        val original = AccountDraft(false, name = account.name, accountId = account.id, edit = AccountEdit.RENAME)
        var draft by mutableStateOf<AccountDraft?>(original)
        var clearFocus: () -> Unit = {}
        ui.setContent {
            val focus = LocalFocusManager.current
            SideEffect { clearFocus = { focus.clearFocus() } }
            PocketinTheme(false) {
                draft?.let {
                    AccountFormSheet(
                        it, account, 100, SheetStatus(it != original, false, false, null), false,
                        onChange = { changed -> draft = changed }, onClose = { draft = null }, onSave = {},
                    )
                }
            }
        }
        ui.onNode(hasSetTextAction()).performTextReplacement("Tunai harian")
        ui.runOnIdle { clearFocus() }
        Espresso.pressBack()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_title)).assertExists()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_dismiss)).performClick()
        ui.onNode(hasSetTextAction()).assertTextEquals("Tunai harian")

        Espresso.pressBack()
        ui.onNodeWithText(ui.activity.getString(R.string.discard_confirm)).performClick()
        ui.onNode(hasSetTextAction()).assertDoesNotExist()
    }
}
