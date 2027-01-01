package com.pocketin.app.core.designsystem.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val light = lightColorScheme(
    primary = Color(0xff292b76), onPrimary = Color(0xfffff9ed),
    background = Color(0xfffff4e8), onBackground = Color(0xff26284a),
    surface = Color(0xfffffaf4), onSurface = Color(0xff26284a),
    surfaceVariant = Color(0xfff8e7d5), onSurfaceVariant = Color(0xff62586d),
    outline = Color(0xff88728a), outlineVariant = Color(0xffe0cbb8),
    secondary = Color(0xff393c9e), error = Color(0xff9a3150),
)
private val dark = darkColorScheme(
    primary = Color(0xfffbe5a1), onPrimary = Color(0xff2e2844),
    background = Color(0xff222036), surface = Color(0xff2e2b44),
)

@Composable
internal fun PocketinTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) dark else light, typography = SakuTypography, content = content)
}
