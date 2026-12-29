package com.pocketin.app.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pocketin.app.R

private val figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_bold, FontWeight.Bold),
    Font(R.font.figtree_extrabold, FontWeight.ExtraBold),
)

private fun type(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = figtree, fontSize = size.sp, lineHeight = height.sp, fontWeight = weight)

internal val SakuTypography = Typography(
    displayLarge = type(32, 40, FontWeight.Bold),
    displayMedium = type(28, 35, FontWeight.Bold),
    displaySmall = type(26, 32, FontWeight.Bold),
    headlineLarge = type(23, 29, FontWeight.ExtraBold),
    headlineMedium = type(20, 26, FontWeight.Bold),
    headlineSmall = type(18, 24, FontWeight.Bold),
    titleLarge = type(17, 23, FontWeight.Bold),
    titleMedium = type(15, 21, FontWeight.Bold),
    titleSmall = type(13, 18, FontWeight.SemiBold),
    bodyLarge = type(16, 22),
    bodyMedium = type(14, 20),
    bodySmall = type(12, 17),
    labelLarge = type(13, 18, FontWeight.SemiBold),
    labelMedium = type(12, 16, FontWeight.Medium),
    labelSmall = type(11, 15, FontWeight.Medium),
)
