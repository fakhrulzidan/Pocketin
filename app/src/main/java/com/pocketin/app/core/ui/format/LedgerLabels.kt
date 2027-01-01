package com.pocketin.app.core.ui.format

import com.pocketin.app.core.domain.model.AccountKind
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.domain.model.Entry
import com.pocketin.app.core.domain.model.Inclusion

import com.pocketin.app.ledger.*
import java.time.LocalTime

internal fun Direction.label() = if (this == Direction.INCOME) "Pemasukan" else "Pengeluaran"
internal fun AccountKind.label() = when (this) {
    AccountKind.BANK -> "Rekening bank"
    AccountKind.WALLET -> "Dompet digital"
    AccountKind.CASH -> "Uang tunai"
}
internal fun Entry.localLabel() = time.localDate + " · " + LocalTime.of(time.localMinute / 60, time.localMinute % 60)

internal fun Inclusion.label() = if (this == Inclusion.INCLUDED) "Sudah termasuk saldo awal" else "Belum termasuk"
