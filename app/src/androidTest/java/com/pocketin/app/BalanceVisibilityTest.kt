package com.pocketin.app

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketin.app.core.designsystem.theme.PocketinTheme
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.Projection
import com.pocketin.app.feature.home.component.HeroBalanceAndAccounts
import org.junit.Rule
import org.junit.Test

class BalanceVisibilityTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun balanceVisibilityHasOneActionWithTheCurrentLabel() {
        val ledger = LedgerSnapshot(emptyList(), emptyList(), emptyList(), Projection(emptyMap(), 0, emptyMap()))
        var hidden by mutableStateOf(false)
        ui.setContent {
            PocketinTheme(false) {
                HeroBalanceAndAccounts(ledger, false, hidden, Long::toString,
                    onAccounts = {}, onCreateAccount = {}, onAccount = {}, onToggleHidden = { hidden = !hidden })
            }
        }
        val control = hasTestTag("balance_visibility")
        val dismiss = hasContentDescription(ui.activity.getString(R.string.hide_amount)) and hasClickAction()
        ui.onAllNodes(control and dismiss, useUnmergedTree = true).assertCountEquals(1)
        ui.onAllNodes(hasAnyAncestor(control) and hasClickAction(), useUnmergedTree = true).assertCountEquals(0)
        ui.onNode(control and dismiss).performClick()
        val show = hasContentDescription(ui.activity.getString(R.string.show_amount)) and hasClickAction()
        ui.onAllNodes(control and show, useUnmergedTree = true).assertCountEquals(1)
    }
}
