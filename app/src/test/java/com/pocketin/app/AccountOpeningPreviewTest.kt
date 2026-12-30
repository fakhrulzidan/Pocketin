package com.pocketin.app

import com.pocketin.app.feature.accounts.openingPreview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountOpeningPreviewTest {
    @Test fun replacesOnlyOpeningAndAllowsNegativeBalance() {
        assertEquals(450000L, openingPreview(4950000, 5000000, "500000"))
        assertEquals(-50000L, openingPreview(4950000, 5000000, "0"))
    }

    @Test fun invalidInputAndOutOfRangeResultHaveNoPreview() {
        assertNull(openingPreview(100, 100, ""))
        assertNull(openingPreview(100, 100, "-1"))
        assertNull(openingPreview(100, 100, "1000000000000"))
        assertNull(openingPreview(Long.MAX_VALUE, 0, "1"))
    }
}
