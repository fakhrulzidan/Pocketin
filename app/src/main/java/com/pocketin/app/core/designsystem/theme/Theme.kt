package com.pocketin.app.core.designsystem.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val light = lightColorScheme(
    primary = SakuColors.Primary, onPrimary = SakuColors.PrimaryInk,
    background = SakuColors.DayBackground, onBackground = SakuColors.Ink,
    surface = SakuColors.DaySurface, onSurface = SakuColors.Ink,
    surfaceVariant = SakuColors.DayTile, onSurfaceVariant = SakuColors.SecondaryInk,
    outline = SakuColors.ControlOutline, outlineVariant = SakuColors.Divider,
    secondary = SakuColors.Link, error = SakuColors.ErrorInk,
)
private val dark = darkColorScheme(
    primary = SakuColors.WalletPaper, onPrimary = SakuColors.WalletInk,
    background = SakuColors.DarkBackground, surface = SakuColors.DarkSurface,
)

@Composable
internal fun PocketinTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) dark else light, typography = SakuTypography, content = content)
}
