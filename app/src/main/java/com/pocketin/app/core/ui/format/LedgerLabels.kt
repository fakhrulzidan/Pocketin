package com.pocketin.app.core.ui.format

import com.pocketin.app.R

import androidx.compose.ui.res.stringResource

import androidx.compose.runtime.Composable

import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.Inclusion

import java.time.LocalTime

@Composable
internal fun Direction.label() =
    if (this == Direction.INCOME) stringResource(R.string.income) else stringResource(R.string.expense)

@Composable
internal fun AccountKind.label() = when (this) {
    AccountKind.BANK -> stringResource(R.string.bank_account)
    AccountKind.WALLET -> stringResource(R.string.digital_wallet)
    AccountKind.CASH -> stringResource(R.string.cash)
}

internal fun Entry.localLabel() =
    time.localDate + " · " + LocalTime.of(time.localMinute / 60, time.localMinute % 60)

@Composable
internal fun Inclusion.label() =
    if (this == Inclusion.INCLUDED) stringResource(R.string.included_in_opening) else stringResource(
        R.string.not_included
    )
