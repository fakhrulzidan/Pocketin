package com.pocketin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.key
import com.pocketin.app.di.PocketinViewModels
import com.pocketin.app.navigation.PocketinApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val models = PocketinViewModels(this, (application as PocketinApplication).container)
        val ledger = models.ledger
        val sheets = models.sheets
        val home = models.home
        val history = models.history
        val settings = models.settings
        val categories = models.categories
        setContent { key(ledger.session) { PocketinApp(ledger, sheets, home, history, settings, categories) } }
    }
}
