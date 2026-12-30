package com.pocketin.app

import android.os.Bundle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.key
import com.pocketin.app.feature.settings.SettingsViewModel
import com.pocketin.app.feature.accounts.AccountFormViewModel
import com.pocketin.app.feature.categories.CategoryViewModel
import com.pocketin.app.navigation.PocketinApp
import com.pocketin.app.presentation.LedgerViewModel
import com.pocketin.app.navigation.SheetViewModel
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.history.HistoryViewModel
import androidx.lifecycle.createSavedStateHandle
import com.pocketin.app.feature.transactions.TransactionFormViewModel
import com.pocketin.app.feature.transactions.detail.TransactionDetailViewModel

class MainActivity : ComponentActivity() {
    private val ledger by viewModels<LedgerViewModel> {
        val app = application as PocketinApplication
        viewModelFactory {
            initializer { LedgerViewModel(app.ledger, app.preferences.state) }
        }
    }

    private val accountForm by viewModels<AccountFormViewModel> {
        val app = application as PocketinApplication
        viewModelFactory { initializer { AccountFormViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger) } }
    }

    private val transactionForm by viewModels<TransactionFormViewModel> {
        val app = application as PocketinApplication
        viewModelFactory {
            initializer { TransactionFormViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger, app.engine) }
        }
    }

    private val transactionDetail by viewModels<TransactionDetailViewModel> {
        val app = application as PocketinApplication
        viewModelFactory {
            initializer { TransactionDetailViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger) }
        }
    }

    private val sheets by viewModels<SheetViewModel> {
        viewModelFactory { initializer { SheetViewModel(accountForm, transactionForm, transactionDetail, onCommitted = ledger::publishCommitted) } }
    }

    private val home by viewModels<HomeViewModel> {
        viewModelFactory { initializer { HomeViewModel(createSavedStateHandle()) } }
    }

    private val history by viewModels<HistoryViewModel> {
        viewModelFactory { initializer { HistoryViewModel(createSavedStateHandle()) } }
    }

    private val settings by viewModels<SettingsViewModel> {
        val app = application as PocketinApplication
        viewModelFactory { initializer { SettingsViewModel(app.preferences) } }
    }

    private val categories by viewModels<CategoryViewModel> {
        val app = application as PocketinApplication
        viewModelFactory {
            initializer { CategoryViewModel(createSavedStateHandle(), app.ledger, app.ledger, app.ledger) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { key(ledger.session) { PocketinApp(ledger, sheets, home, history, settings, categories) } }
    }
}
