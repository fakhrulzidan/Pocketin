package com.pocketin.app.core.ui.state

import com.pocketin.app.R
import com.pocketin.app.core.domain.ledger.InputValidationException
import com.pocketin.app.core.domain.ledger.InputValidationReason

internal fun inputError(error: IllegalArgumentException): UiText = UiText.Resource(
    when ((error as? InputValidationException)?.reason) {
        InputValidationReason.ACCOUNT_KIND_REQUIRED -> R.string.pick_account_type
        InputValidationReason.ACCOUNT_NAME_REQUIRED -> R.string.error_account_name
        InputValidationReason.ACCOUNT_REQUIRED -> R.string.pick_account
        InputValidationReason.CATEGORY_REQUIRED -> R.string.pick_category
        InputValidationReason.AMOUNT_FORMAT -> R.string.error_amount_format
        InputValidationReason.AMOUNT_RANGE -> R.string.error_amount_range
        InputValidationReason.INVALID_TIME -> R.string.error_invalid_time
        InputValidationReason.FUTURE_TIME -> R.string.error_future_time
        InputValidationReason.INCLUSION_REQUIRED -> R.string.error_inclusion_required
        null -> R.string.error_check_input
    }
)
