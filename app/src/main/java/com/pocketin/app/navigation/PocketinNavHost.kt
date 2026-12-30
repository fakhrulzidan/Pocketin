package com.pocketin.app.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.LedgerSnapshot
import com.pocketin.app.core.domain.model.UserPreferences
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountsScreen
import com.pocketin.app.feature.categories.CategoriesRoute
import com.pocketin.app.feature.categories.CategoryViewModel
import com.pocketin.app.feature.history.HistoryScreen
import com.pocketin.app.feature.history.HistoryViewModel
import com.pocketin.app.feature.home.HomeScreen
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.settings.SettingsScreen
import com.pocketin.app.feature.settings.SettingsViewModel

internal fun NavHostController.selectMainTab(route: String) {
    navigate(route) { popUpTo("Beranda"); launchSingleTop = true }
}

internal fun NavHostController.openCategories() {
    navigate("Kategori") { launchSingleTop = true }
}

@Composable
internal fun PocketinNavHost(
    nav: NavHostController,
    ledger: LedgerSnapshot,
    preferences: UserPreferences,
    dark: Boolean,
    money: (Long) -> String,
    sheets: SheetViewModel,
    home: HomeViewModel,
    history: HistoryViewModel,
    settings: SettingsViewModel,
    categories: CategoryViewModel,
    recoveryDirection: Direction?,
) {
    val homeState by home.uiState.collectAsStateWithLifecycle()
    val historyState by history.uiState.collectAsStateWithLifecycle()
    NavHost(nav, startDestination = "Beranda") {
        composable("Beranda") {
            HomeScreen(
                ledger,
                homeState.month,
                dark,
                preferences.hidden,
                money,
                onMonthChange = { home.selectMonth(it) },
                onAccounts = { nav.selectMainTab("Rekening") },
                onHistory = { nav.selectMainTab("Riwayat") },
                onCreateAccount = { sheets.open(Panel.AccountForm(AccountDraft(resumeEntry = false))) },
                onAccount = { sheets.open(Panel.AccountDetail(it)) },
                onEntry = { sheets.open(Panel.Detail(it)) },
                onRecord = { sheets.editor(ledger) },
                onToggleHidden = { settings.setHidden(!preferences.hidden) }
            )
        }
        composable("Rekening") {
            AccountsScreen(
                ledger,
                money,
                onCreateAccount = { sheets.open(Panel.AccountForm(AccountDraft(resumeEntry = false))) },
                onAccount = { sheets.open(Panel.AccountDetail(it)) },
                hidden = preferences.hidden,
                onToggleHidden = { settings.setHidden(!preferences.hidden) },
            )
        }
        composable("Riwayat") {
            HistoryScreen(
                ledger,
                historyState,
                preferences.hidden,
                money,
                onMonthChange = { history.selectMonth(it) },
                onEntry = { sheets.open(Panel.Detail(it)) },
                onAccountChange = history::selectAccount,
                onTypeChange = history::selectDirection,
                onQueryChange = history::search,
                onReset = history::resetFilters,
                onCreateAccount = { sheets.open(Panel.AccountForm(AccountDraft(resumeEntry = false))) },
                onRecord = { direction -> sheets.editor(ledger, initialDirection = direction) },

            )
        }
        composable("Pengaturan") {
            val saveError by settings.themeSaveError.collectAsStateWithLifecycle()
            SettingsScreen(
                theme = preferences.theme,
                onSelectTheme = settings::selectTheme,
                saveError = saveError,
                onBack = { nav.popBackStack() },
                onOpenCategories = { nav.openCategories() }
            )
        }
        composable("Kategori") {
            CategoriesRoute(
                ledger = ledger,
                model = categories,
                recoveryDirection = recoveryDirection,
                onBack = { nav.popBackStack() },
            )
        }
    }
}
