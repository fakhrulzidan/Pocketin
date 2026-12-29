package com.pocketin.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pocketin.app.R

@Composable
internal fun destinationLabel(route: String): String = when (route) {
    "Beranda" -> stringResource(R.string.home)
    "Rekening" -> stringResource(R.string.account)
    "Riwayat" -> stringResource(R.string.history)
    "Pengaturan" -> stringResource(R.string.settings_title)
    "Kategori" -> stringResource(R.string.category)
    else -> route
}
