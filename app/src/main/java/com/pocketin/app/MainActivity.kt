package com.pocketin.app

import android.os.Bundle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pocketin.app.ledger.FinanceApplication
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.key
import com.pocketin.app.feature.settings.SettingsViewModel
import com.pocketin.app.navigation.FinanceApp
import com.pocketin.app.presentation.FinanceViewModel

class MainActivity : ComponentActivity() {
    private val model by viewModels<FinanceViewModel> {
        val app = application as FinanceApplication
        viewModelFactory {
            initializer { FinanceViewModel(app.ledger, app.engine, app.preferences.state) }
        }
    }

    private val settings by viewModels<SettingsViewModel> {
        val app = application as FinanceApplication
        viewModelFactory { initializer { SettingsViewModel(app.preferences) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { key(model.session) { FinanceApp(model, settings) } }
    }
}
