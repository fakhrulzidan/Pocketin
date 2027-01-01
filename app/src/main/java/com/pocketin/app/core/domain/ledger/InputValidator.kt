package com.pocketin.app.core.domain.ledger

object InputValidator {
    fun amount(raw: String, opening: Boolean = false): Long {
        if (raw.isEmpty() || raw.any { it !in '0'..'9' }) {
            throw InputValidationException(InputValidationReason.AMOUNT_FORMAT)
        }
        val digits = raw.trimStart('0')
        if (digits.length > 12 || (!opening && digits.isEmpty())) {
            throw InputValidationException(InputValidationReason.AMOUNT_RANGE)
        }
        return digits.ifEmpty { "0" }.toLong()
    }

    fun label(raw: String, limit: Int, required: Boolean): String = raw.trim().also {
        require((!required || it.isNotEmpty()) && it.codePointCount(0, it.length) <= limit)
    }
}
