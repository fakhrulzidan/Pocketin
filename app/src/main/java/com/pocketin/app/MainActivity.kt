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
import com.pocketin.app.navigation.PocketinApp
import com.pocketin.app.presentation.FinanceViewModel

class MainActivity : ComponentActivity() {
    private val model by viewModels<FinanceViewModel> {
        val app = application as PocketinApplication
        viewModelFactory {
            initializer { FinanceViewModel(app.ledger, app.engine, app.preferences.state) }
        }
    }

    private val settings by viewModels<SettingsViewModel> {
        val app = application as PocketinApplication
        viewModelFactory { initializer { SettingsViewModel(app.preferences) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { key(model.session) { PocketinApp(model, settings) } }
    }
}
