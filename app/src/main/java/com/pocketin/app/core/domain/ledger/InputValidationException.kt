package com.pocketin.app.core.domain.ledger

enum class InputValidationReason {
    ACCOUNT_KIND_REQUIRED,
    ACCOUNT_NAME_REQUIRED,
    ACCOUNT_REQUIRED,
    CATEGORY_REQUIRED,
    AMOUNT_FORMAT,
    AMOUNT_RANGE,
    INVALID_TIME,
    FUTURE_TIME,
    INCLUSION_REQUIRED,
}

class InputValidationException(val reason: InputValidationReason) : IllegalArgumentException()
