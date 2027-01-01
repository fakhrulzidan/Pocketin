package com.pocketin.app.navigation

import com.pocketin.app.core.ui.state.resolve

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.ui.res.stringResource

import com.pocketin.app.core.ui.format.formatRupiah

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import com.pocketin.app.R
import com.pocketin.app.feature.accounts.AccountDraft
import com.pocketin.app.feature.accounts.AccountsScreen
import com.pocketin.app.feature.categories.CategoriesRoute
import com.pocketin.app.feature.categories.CategoryViewModel
import com.pocketin.app.feature.history.HistoryScreen
import com.pocketin.app.feature.home.HomeScreen
import com.pocketin.app.feature.settings.SettingsScreen
import com.pocketin.app.core.domain.model.Theme
import com.pocketin.app.presentation.LedgerViewModel
import com.pocketin.app.feature.home.HomeViewModel
import com.pocketin.app.feature.history.HistoryViewModel
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.feature.settings.SettingsViewModel
import com.pocketin.app.core.designsystem.theme.PocketinTheme
import kotlinx.coroutines.delay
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
    val homeState by home.uiState.collectAsStateWithLifecycle()
    val historyState by history.uiState.collectAsStateWithLifecycle()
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

    var showToast by remember { mutableStateOf(false) }

    LaunchedEffect(sheetState.message, sheetState.savedEntry) {
        if (sheetState.message != null) {
            showToast = true
            delay(3000L)
            showToast = false
        } else {
            showToast = false
        }
    }

    PocketinTheme(dark) {
        val ledger = ledgerState.snapshot
        if (ledger == null || prefs == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!ledgerState.readError) CircularProgressIndicator() else TextButton(onClick = { model.refresh() }) {
                    Text(stringResource(R.string.retry))
                }
            }
            return@PocketinTheme
        }

        val money: (Long) -> String =
            { if (prefs!!.hidden) "••••" else formatRupiah(it) }
        val nav = rememberNavController()
        val tab = nav.currentBackStackEntryAsState().value?.destination?.route ?: "Beranda"
        LaunchedEffect(tab, ledger.categories, sheetState.panel, sheetState.busy, sheetState.uncertain) {
            if (tab != "Kategori") sheets.revalidateCategory(ledger)
        }
        val isSubPage = tab == "Pengaturan" || tab == "Kategori"

        fun select(route: String) {
            nav.navigate(route) { popUpTo("Beranda"); launchSingleTop = true }
        }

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

                    if (ledgerState.readError) {
                        TextButton(onClick = model::refresh) { Text(stringResource(R.string.retry)) }
                    }
                    NavHost(nav, startDestination = "Beranda") {
                        composable("Beranda") {
                            HomeScreen(
                                ledger,
                                homeState.month,
                                dark,
                                prefs!!.hidden,
                                money,
                                onMonthChange = { home.selectMonth(it) },
                                onAccounts = { select("Rekening") },
                                onHistory = { select("Riwayat") },
                                onCreateAccount = { sheets.open(Panel.AccountForm(AccountDraft(resumeEntry = false))) },
                                onAccount = { sheets.open(Panel.AccountDetail(it)) },
                                onEntry = { sheets.open(Panel.Detail(it)) },
                                onRecord = { sheets.editor(ledger) },
                            )
                        }
                        composable("Rekening") {
                            AccountsScreen(
                                ledger,
                                money,
                                onCreateAccount = { sheets.open(Panel.AccountForm(AccountDraft(resumeEntry = false))) },
                                onAccount = { sheets.open(Panel.AccountDetail(it)) }
                            )
                        }
                        composable("Riwayat") {
                            HistoryScreen(
                                ledger,
                                historyState,
                                prefs!!.hidden,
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
                                theme = prefs!!.theme,
                                onSelectTheme = settings::selectTheme,
                                saveError = saveError,
                                onBack = { nav.popBackStack() },
                                onOpenCategories = { nav.navigate("Kategori") { launchSingleTop = true } }
                            )
                        }
                        composable("Kategori") {
                            CategoriesRoute(ledger, categories, (sheetState.panel as? Panel.Editor)?.draft?.direction, onBack = { nav.popBackStack() })
                        }
                    }
                }

                // Floating Toast/Banner notifikasi di atas
                if (showToast && sheetState.message != null) {
                    val message = sheetState.message!!.resolve()
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (dark) SakuColors.ToastDarkSurface else SakuColors.Primary,
                        contentColor = Color.White,
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 8.dp,
                                top = 6.dp,
                                bottom = 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                            sheetState.savedEntry?.let { id ->
                                TextButton(
                                    onClick = {
                                        showToast = false
                                        sheets.open(Panel.Detail(id))
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.view_detail),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (dark) SakuColors.WalletPaper else SakuColors.CatatFill
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Navbar overlay hanya tampil di tab utama
                if (!isSubPage) {
                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        BottomNavBar(
                            selectedTab = tab,
                            dark = dark,
                            onSelectTab = ::select,
                            onCatatClick = { sheets.editor(ledger) }
                        )
                    }
                }
            }
        }
        if (tab != "Kategori") key(sheetState.panel?.javaClass, (sheetState.panel as? Panel.AccountForm)?.draft?.edit) { SheetHost(sheetState, ledger, money, prefs!!.hidden,
            { id -> sheets.close(); history.showAccount(id); select("Riwayat") },
            { sheets.open(Panel.AccountForm(it)) }, { nav.navigate("Kategori") { launchSingleTop = true } }, sheets::close, sheets::change, { sheets.editor(ledger, it) },
            sheets::save, { sheets.requiresInclusion(ledger, it) }, { draft, time -> sheets.changeTime(ledger, draft, time) }) }
    }
}
