package com.pocketin.app.core.ui.state

import com.pocketin.app.R
import com.pocketin.app.core.domain.repository.LedgerConstraintException

internal fun submitError(error: Exception): UiText? = when (error) {
    is LedgerConstraintException -> UiText.Resource(R.string.error_duplicate_account)
    is IllegalArgumentException -> inputError(error)
    is ArithmeticException -> UiText.Resource(R.string.error_projection_overflow)
    else -> null
}
