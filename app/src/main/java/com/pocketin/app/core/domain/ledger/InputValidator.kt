package com.pocketin.app.core.domain.ledger

object InputValidator {
    fun amount(raw: String, opening: Boolean = false): Long {
        require(raw.isNotEmpty() && raw.all { it in '0'..'9' }) { "Masukkan rupiah utuh" }
        val digits = raw.trimStart('0')
        require(digits.length <= 12 && (opening || digits.isNotEmpty())) { "Nominal di luar batas" }
        return digits.ifEmpty { "0" }.toLong()
    }

    fun label(raw: String, limit: Int, required: Boolean): String = raw.trim().also {
        require((!required || it.isNotEmpty()) && it.codePointCount(0, it.length) <= limit)
    }
}
