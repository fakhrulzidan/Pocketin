package com.pocketin.app.navigation



import androidx.compose.ui.res.stringResource

import com.pocketin.app.core.ui.format.formatRupiah

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import com.pocketin.app.R
import com.pocketin.app.feature.categories.CategoryViewModel
import com.pocketin.app.core.domain.model.Theme
import com.pocketin.app.presentation.LedgerViewModel
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.history.HistoryViewModel
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.feature.settings.SettingsViewModel
import com.pocketin.app.core.designsystem.theme.PocketinTheme
import androidx.compose.ui.unit.LayoutDirection

@Composable
internal fun PocketinApp(
    model: LedgerViewModel,
    sheets: SheetViewModel,
    home: HomeViewModel,
    history: HistoryViewModel,
    settings: SettingsViewModel,
    categories: CategoryViewModel,
) {
    val ledgerState by model.uiState.collectAsStateWithLifecycle()
    val sheetState by sheets.uiState.collectAsStateWithLifecycle()
    val privacySaveError by settings.privacySaveError.collectAsStateWithLifecycle()
    val prefs by model.preferences.collectAsStateWithLifecycle(initialValue = null)
    val dark = when (prefs?.theme) {
        Theme.LIGHT -> false; Theme.DARK -> true; else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    PocketinTheme(dark) {
        val ledger = ledgerState.snapshot
        val preferences = prefs
        if (ledger == null || preferences == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!ledgerState.readError) {
                    CircularProgressIndicator()
                } else {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.ledger_update_error))
                        TextButton(onClick = model::refresh) { Text(stringResource(R.string.retry)) }
                    }
                }
            }
            return@PocketinTheme
        }

        val money: (Long) -> String =
            { if (preferences.hidden) "••••" else formatRupiah(it) }
        val nav = rememberNavController()
        val tab = nav.currentBackStackEntryAsState().value?.destination?.route ?: "Beranda"
        LaunchedEffect(tab, ledger.categories, sheetState.panel, sheetState.busy, sheetState.uncertain) {
            if (tab != "Kategori") sheets.revalidateCategory(ledger)
        }
        val isSubPage = tab == "Pengaturan" || tab == "Kategori"

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = padding.calculateTopPadding(),
                        start = padding.calculateStartPadding(LayoutDirection.Ltr),
                        end = padding.calculateEndPadding(LayoutDirection.Ltr)
                    )
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    if (!isSubPage) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = destinationLabel(tab),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.headlineLarge
                            )
                            if (tab == "Beranda") {
                                Surface(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) { nav.navigate("Pengaturan") },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Box(
                                            Modifier.size(18.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Glyph(R.drawable.saku_settings, stringResource(R.string.settings_title))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (privacySaveError) Text(stringResource(R.string.privacy_save_error), color = MaterialTheme.colorScheme.error)
                    if (ledgerState.readError) {
                        TextButton(onClick = model::refresh) { Text(stringResource(R.string.retry)) }
                    }
                    PocketinNavHost(
                        nav, ledger, preferences, dark, money, sheets, home, history, settings, categories,
                        recoveryDirection = (sheetState.panel as? Panel.Editor)?.draft?.direction,
                    )
                }

                SaveFeedbackBanner(
                    sheetState.message, sheetState.savedEntry, dark,
                    onOpenEntry = { sheets.open(Panel.Detail(it)) },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                // Floating Navbar overlay hanya tampil di tab utama
                if (!isSubPage) {
                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        BottomNavBar(
                            selectedTab = tab,
                            dark = dark,
                            onSelectTab = nav::selectMainTab,
                            onCatatClick = { sheets.editor(ledger) }
                        )
                    }
                }
            }
        }
        if (tab != "Kategori") key(sheetState.panel?.javaClass, (sheetState.panel as? Panel.AccountForm)?.draft?.edit) {
            SheetHost(
                state = sheetState,
                ledger = ledger,
                money = money,
                hidden = preferences.hidden,
                onViewAccountEntries = { id ->
                    sheets.close()
                    history.showAccount(id)
                    nav.selectMainTab("Riwayat")
                },
                onManageCategories = nav::openCategories,
                onOpenAccountEditor = { sheets.open(Panel.AccountForm(it)) },
                onClose = sheets::close,
                onChange = sheets::change,
                onEdit = { sheets.editor(ledger, it) },
                onSave = sheets::save,
                requiresInclusion = { sheets.requiresInclusion(ledger, it) },
                onTimeChange = { draft, time -> sheets.changeTime(ledger, draft, time) },
            )
        }
    }
}
