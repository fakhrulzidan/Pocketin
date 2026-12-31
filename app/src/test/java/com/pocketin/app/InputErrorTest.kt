package com.pocketin.app

import com.pocketin.app.core.domain.ledger.InputValidator
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.core.ui.state.inputError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class InputErrorTest {
    @Test fun invalidAmountsMapToTheMatchingResource() {
        val format = assertThrows(IllegalArgumentException::class.java) { InputValidator.amount("3.5") }
        val range = assertThrows(IllegalArgumentException::class.java) { InputValidator.amount("1234567890123") }

        assertEquals(UiText.Resource(R.string.error_amount_format), inputError(format))
        assertEquals(UiText.Resource(R.string.error_amount_range), inputError(range))
    }

    @Test fun anUnknownValidationErrorUsesTheGenericResource() {
        assertEquals(
            UiText.Resource(R.string.error_check_input),
            inputError(IllegalArgumentException("Untranslated validation details")),
        )
    }
}
