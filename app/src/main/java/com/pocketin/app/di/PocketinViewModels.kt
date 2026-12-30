package com.pocketin.app.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pocketin.app.feature.accounts.AccountFormViewModel
import com.pocketin.app.feature.categories.CategoryViewModel
import com.pocketin.app.feature.history.HistoryViewModel
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.settings.SettingsViewModel
import com.pocketin.app.feature.transactions.TransactionFormViewModel
import com.pocketin.app.feature.transactions.detail.TransactionDetailViewModel
import com.pocketin.app.navigation.SheetViewModel
import com.pocketin.app.presentation.LedgerViewModel

internal class PocketinViewModels(owner: ViewModelStoreOwner, app: AppContainer) {
    private val factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { LedgerViewModel(app.ledger, app.preferences.state) }
        initializer { AccountFormViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger) }
        initializer { TransactionFormViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger, app.engine) }
        initializer { TransactionDetailViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger) }
        initializer {
            SheetViewModel(
                provider[AccountFormViewModel::class.java],
                provider[TransactionFormViewModel::class.java],
                provider[TransactionDetailViewModel::class.java],
                onCommitted = ledger::publishCommitted,
            )
        }
        initializer { HomeViewModel(createSavedStateHandle()) }
        initializer { HistoryViewModel(createSavedStateHandle()) }
        initializer { SettingsViewModel(app.preferences) }
        initializer { CategoryViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger) }
    }

    private val provider: ViewModelProvider by lazy { ViewModelProvider(owner, factory) }

    val ledger get() = provider[LedgerViewModel::class.java]
    val sheets get() = provider[SheetViewModel::class.java]
    val home get() = provider[HomeViewModel::class.java]
    val history get() = provider[HistoryViewModel::class.java]
    val settings get() = provider[SettingsViewModel::class.java]
    val categories get() = provider[CategoryViewModel::class.java]
}
