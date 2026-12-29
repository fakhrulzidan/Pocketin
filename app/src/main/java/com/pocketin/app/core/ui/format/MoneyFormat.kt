package com.pocketin.app.core.ui.format

fun formatRupiah(value: Long): String {
    val digits = value.toBigInteger().abs().toString().reversed().chunked(3).joinToString(".").reversed()
    return if (value < 0) "−Rp$digits" else "Rp$digits"
}
