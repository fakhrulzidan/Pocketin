package com.pocketin.app.core.ui.state

import com.pocketin.app.R
import com.pocketin.app.core.domain.repository.LedgerConstraintException

internal fun submitError(error: Exception): UiText? = when (error) {
    is LedgerConstraintException -> UiText.Resource(R.string.error_duplicate_account)
    is IllegalArgumentException -> inputError(error.message)
    is ArithmeticException -> UiText.Resource(R.string.error_projection_overflow)
    else -> null
}
internal fun inputError(message: String?): UiText = when (message) {
    "Pilih jenis rekening" -> UiText.Resource(R.string.pick_account_type)
    "Isi nama rekening" -> UiText.Resource(R.string.error_account_name)
    "Pilih rekening" -> UiText.Resource(R.string.pick_account)
    "Pilih kategori" -> UiText.Resource(R.string.pick_category)
    "Masukkan rupiah utuh" -> UiText.Resource(R.string.error_amount_format)
    "Nominal di luar batas" -> UiText.Resource(R.string.error_amount_range)
    "Jam tidak tersedia di zona ini" -> UiText.Resource(R.string.error_invalid_time)
    "Waktu di masa depan" -> UiText.Resource(R.string.error_future_time)
    "Pilih inklusi saldo awal" -> UiText.Resource(R.string.error_inclusion_required)
    null -> UiText.Resource(R.string.error_check_input)
    else -> if (message.startsWith("Failed requirement")) UiText.Resource(R.string.error_check_input)
        else UiText.Literal(message)
}
