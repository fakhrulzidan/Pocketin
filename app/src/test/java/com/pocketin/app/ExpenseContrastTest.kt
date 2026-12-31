package com.pocketin.app

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.luminance
import com.pocketin.app.core.designsystem.theme.SakuColors
import com.pocketin.app.core.designsystem.theme.expenseRowInk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseContrastTest {
    @Test fun expenseTextHasAtLeastFourAndAHalfToOneContrastInDarkTheme() {
        val scheme = darkColorScheme(background = SakuColors.DarkBackground)
        val text = scheme.expenseRowInk.luminance()

        for (background in listOf(scheme.background, SakuColors.DarkSurface, SakuColors.ExpenseDarkTile)) {
            val contrast = (text + 0.05f) / (background.luminance() + 0.05f)
            assertTrue("Expected at least 4.5:1, got $contrast", contrast >= 4.5f)
        }
        assertEquals(SakuColors.ErrorInk, lightColorScheme(background = SakuColors.DayBackground).expenseRowInk)
    }
}
